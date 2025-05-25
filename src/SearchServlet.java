import Models.Movie;
import Models.Star;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "SearchServlet", urlPatterns = "/api/search")
public class SearchServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;

    public static final String GENRE_QUERY =
            "SELECT G.name " +
            "FROM genres AS G " +
            "JOIN genres_in_movies AS GIM on G.id = GIM.genreId " +
            "WHERE GIM.movieId = ? " +
            "ORDER BY G.name ASC " +
            "LIMIT 3";

    public static final String STARS_QUERY =
            "SELECT S.name, S.id, COUNT(SIM2.movieId) AS movie_count " +
            "FROM stars AS S " +
            "JOIN stars_in_movies AS SIM ON S.id = SIM.starId " +
            "JOIN stars_in_movies AS SIM2 ON S.id = SIM2.starId " +
            "WHERE SIM.movieId = ? " +
            "GROUP BY S.id, S.name " +
            "ORDER BY movie_count DESC, S.name ASC "+
            "LIMIT 3";

    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb-read");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    private String[] searchQueryBuilder(HttpServletRequest request) {
        // subquery in order to avoid errors with null values for rating (because adding a movie doesn't require
        // adding a rating)
        String searchQuery =
                "SELECT id, title, year, director, rating " +
                        "FROM (SELECT DISTINCT M.id, M.title, M.year, M.director, IFNULL(R.rating, 'N/A') as rating " +
                        "FROM movies AS M " +
                        "LEFT JOIN ratings AS R ON M.id = R.movieId ";

        String countQuery =
                "SELECT COUNT(DISTINCT M.id) " +
                "FROM movies AS M ";

        String genre = request.getParameter("genre");
        String letter = request.getParameter("letter");

        if (genre != null) {
            searchQuery += "JOIN genres_in_movies AS GIM ON GIM.movieId = M.id ";
            searchQuery += "JOIN genres AS G ON G.id = GIM.genreId ";
            searchQuery += "WHERE G.name = ? ";

            countQuery += "JOIN genres_in_movies AS GIM ON GIM.movieId = M.id ";
            countQuery += "JOIN genres AS G ON G.id = GIM.genreId ";
            countQuery += "WHERE G.name = ? ";
        }
        else if (letter != null && letter.equals("*")) {
            searchQuery += "WHERE M.title REGEXP '^[^a-zA-Z0-9]' ";
            countQuery += "WHERE M.title REGEXP '^[^a-zA-Z0-9]' ";
        }
        else if (letter != null) {
            // if its alphanumeric
            searchQuery += "WHERE M.title LIKE CONCAT(?, '%') ";
            countQuery += "WHERE M.title LIKE CONCAT(?, '%') ";
        }
        else {
            searchQuery += "JOIN stars_in_movies AS SIM ON M.id = SIM.movieId ";
            searchQuery += "JOIN stars AS S ON S.id = SIM.starId ";
            searchQuery += "WHERE MATCH(M.title) AGAINST (? IN BOOLEAN MODE) ";
//            searchQuery += "WHERE M.title LIKE CONCAT('%', ?, '%') ";
            searchQuery += "AND M.director LIKE CONCAT('%', ?, '%') ";
            searchQuery += "AND S.name LIKE CONCAT('%', ?, '%') ";
//            searchQuery += "AND MATCH(M.title) AGAINST (? IN BOOLEAN MODE) ";

            countQuery += "JOIN stars_in_movies AS SIM ON M.id = SIM.movieId ";
            countQuery += "JOIN stars AS S ON S.id = SIM.starId ";
            countQuery += "WHERE MATCH(M.title) AGAINST (? IN BOOLEAN MODE) ";
//            countQuery += "WHERE M.title LIKE CONCAT('%', ?, '%') ";
            countQuery += "AND M.director LIKE CONCAT('%', ?, '%') ";
            countQuery += "AND S.name LIKE CONCAT('%', ?, '%') ";
//            countQuery += "AND MATCH(M.title) AGAINST (? IN BOOLEAN MODE) ";

            String year = request.getParameter("year");
            if (!year.isEmpty()) {
                searchQuery += "AND M.year = ?";
                countQuery += "AND M.year = ?";
            }
        }
        searchQuery += ") AS MovieResults ";

        String sort = request.getParameter("sort");

        if (sort != null) {
            switch (sort) {
                case "ratingAscTitleAsc":
                    searchQuery += "ORDER BY rating ASC, title ASC ";
                    break;
                case "ratingDescTitleDesc":
                    searchQuery += "ORDER BY rating DESC, title DESC ";
                    break;
                case "RatingAscTitleDesc":
                    searchQuery += "ORDER BY rating ASC, title DESC ";
                    break;
                case "RatingDescTitleAsc":
                    searchQuery += "ORDER BY rating DESC, title ASC ";
                    break;
                case "titleAscRatingAsc":
                    searchQuery += "ORDER BY title ASC, rating ASC ";
                    break;
                case "titleDescRatingDesc":
                    searchQuery += "ORDER BY title DESC, rating DESC ";
                    break;
                case "titleAscRatingDesc":
                    searchQuery += "ORDER BY title ASC, rating DESC ";
                    break;
                case "titleDescRatingAsc":
                    searchQuery += "ORDER BY title DESC, rating ASC ";
                    break;
            }
        }

        searchQuery += "LIMIT ? OFFSET ?";

        return new String[] { searchQuery, countQuery };
    }

    private PreparedStatement fillQueryParameters(HttpServletRequest request, Connection connection, String query, String queryType) throws SQLException {
        String genre = request.getParameter("genre");
        String letter = request.getParameter("letter");
        String title = request.getParameter("title");
        String year = request.getParameter("year");
        String director = request.getParameter("director");
        String star = request.getParameter("star");

        String[] titleTokens = title.split("\\s+");
        StringBuilder fullTextSearchBuilder = new StringBuilder();

        // AGAINST (? in BOOLEAN SEARCH)
        // Title column has to contain these tokens as prefix for some words
        for (String token : titleTokens) {
            fullTextSearchBuilder.append("+").append(token).append("* ");
        }

        String titleFullTextSearch = fullTextSearchBuilder.toString().trim();
//        System.out.println("Title tokens: " + titleFullTextSearch);

        int moviesPerPage = Integer.parseInt(request.getParameter("movieCount"));
        int currentPage = Integer.parseInt(request.getParameter("page"));
        int offset = (currentPage - 1) * moviesPerPage;

        PreparedStatement statement = connection.prepareStatement(query);
        int index = 1;

        if (genre != null) {
            statement.setString(index++, genre);
        }
        else if (letter != null) {
            if (!letter.equals("*")) {
                statement.setString(index++, letter);
            }
        }
        else {
            statement.setString(index++, titleFullTextSearch);
//            statement.setString(index++, title);
            statement.setString(index++, director);
            statement.setString(index++, star);
//            System.out.println("Search Query: " + query);
            if (!year.isEmpty()) {
                statement.setString(index++, year);
            }
        }

        if (queryType.equals("search")) {
            statement.setInt(index++, moviesPerPage);
            statement.setInt(index, offset);
        }

        return statement;
    }

    /**
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse
     * response)
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");

        try (Connection connection = dataSource.getConnection()) {
            String[] currentSearchQueries = searchQueryBuilder(request);
            String searchQuery = currentSearchQueries[0];
            String countQuery = currentSearchQueries[1];

            PreparedStatement statement = fillQueryParameters(request, connection, searchQuery, "search");
            ResultSet resultSet = statement.executeQuery();

            List<Movie> movies = Movie.getMoviesFromSql(resultSet);
            Movie.decorateMoviesWithGenres(movies, connection, GENRE_QUERY);
            Movie.decorateMoviesWithStars(movies, connection, STARS_QUERY);

            PreparedStatement countStatement = fillQueryParameters(request, connection, countQuery, "count");
            ResultSet countResultSet = countStatement.executeQuery();

            int totalMovies = 0;
            if (countResultSet.next()) {
                totalMovies = countResultSet.getInt(1);
            }

            JsonObject jsonResponse = new JsonObject();
            JsonArray jsonArray = new JsonArray();
            for (Movie movie : movies) {
                jsonArray.add(movie.toJsonObject());
            }
            jsonResponse.addProperty("totalMovies", totalMovies);
            jsonResponse.add("movies", jsonArray);

            response.getWriter().write(jsonResponse.toString());
            response.setStatus(HttpServletResponse.SC_OK);

        } catch (Exception e) {
            // Write error message JSON object to output
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            response.getWriter().write(jsonObject.toString());

            // Log error to localhost log
            request.getServletContext().log("Error:", e);
            // Set response status to 500 (Internal Server Error)
            response.setStatus(500);
        } finally {
            response.getWriter().close();
        }


    }
}