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
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    private PreparedStatement searchQueryBuilder(HttpServletRequest request, Connection connection) throws SQLException  {
        String searchQuery =
                "SELECT DISTINCT M.id, M.title, M.year, M.director, R.rating " +
                "FROM movies AS M " +
                "JOIN ratings AS R ON M.id = R.movieId ";

        PreparedStatement statement;

        String genre = request.getParameter("genre");
        String letter = request.getParameter("letter");

        if (genre != null) {
            searchQuery += "JOIN genres_in_movies AS GIM ON GIM.movieId = M.id ";
            searchQuery += "JOIN genres AS G ON G.id = GIM.genreId ";
            searchQuery += "WHERE G.name = ? ";
            searchQuery += "LIMIT 20";

            statement = connection.prepareStatement(searchQuery);
            statement.setString(1, genre);
        }

        else if (letter != null) {
            if (letter.equals("*")) {
                searchQuery += "WHERE M.title REGEXP '^[^a-zA-Z0-9]' ";
                searchQuery += "LIMIT 20";
                statement = connection.prepareStatement(searchQuery);
            }
            else {
                searchQuery += "WHERE M.title LIKE CONCAT(?, '%') ";
                searchQuery += "LIMIT 20";

                statement = connection.prepareStatement(searchQuery);
                statement.setString(1, letter);
            }
        }
        else {
            String title = request.getParameter("title");
            String year = request.getParameter("year");
            String director = request.getParameter("director");
            String star = request.getParameter("star");

            searchQuery += "JOIN stars_in_movies AS SIM ON M.id = SIM.movieId ";
            searchQuery += "JOIN stars AS S ON S.id = SIM.starId ";
            searchQuery += "WHERE M.title LIKE CONCAT('%', ?, '%') ";
            searchQuery += "AND M.director LIKE CONCAT('%', ?, '%') ";
            searchQuery += "AND S.name LIKE CONCAT('%', ?, '%') ";
            if (!year.isEmpty()) {
                searchQuery += "AND M.year = ?";
            }
            searchQuery += "LIMIT 20";

            statement = connection.prepareStatement(searchQuery);

            statement.setString(1, title);
            statement.setString(2, director);
            statement.setString(3, star);
            if (!year.isEmpty()) {
                statement.setString(4, year);
            }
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
            PreparedStatement statement = searchQueryBuilder(request, connection);
            ResultSet resultSet = statement.executeQuery();

            List<Movie> movies = Movie.getMoviesFromSql(resultSet);
            Movie.decorateMoviesWithGenres(movies, connection, GENRE_QUERY);
            Movie.decorateMoviesWithStars(movies, connection, STARS_QUERY);

            JsonArray jsonArray = new JsonArray();
            for (Movie movie : movies) {
                jsonArray.add(movie.toJsonObject());
            }

            response.getWriter().write(jsonArray.toString());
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