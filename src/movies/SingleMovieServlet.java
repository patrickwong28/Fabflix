package movies;

import common.Models.Movie;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.naming.InitialContext;
import javax.naming.NamingException;

import com.google.gson.JsonParser;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

// Declaring a WebServlet called movies.SingleMovieServlet, which maps to url "/api/single-movie"
@WebServlet(name = "movies.SingleMovieServlet", urlPatterns = "/api/single-movie")
public class SingleMovieServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;

    public static final String MOVIE_QUERY =
            "SELECT M.id, M.title, M.year, M.director, IFNULL(R.rating, 'N/A') as rating " +
                    "FROM movies AS M " +
                    "LEFT JOIN ratings AS R ON M.id = R.movieId " +
                    "WHERE M.id = ? ";

    public static final String GENRE_QUERY =
            "SELECT G.name " +
                    "FROM genres AS G " +
                    "JOIN genres_in_movies AS GIM on G.id = GIM.genreId " +
                    "WHERE GIM.movieId = ? " +
                    "ORDER BY G.name ASC ";

    public static final String STARS_QUERY =
            "SELECT S.name, S.id, COUNT(SIM2.movieId) AS movie_count " +
                    "FROM stars AS S " +
                    "JOIN stars_in_movies AS SIM ON S.id = SIM.starId " +
                    "JOIN stars_in_movies AS SIM2 ON S.id = SIM2.starId " +
                    "WHERE SIM.movieId = ? " +
                    "GROUP BY S.id, S.name " +
                    "ORDER BY movie_count DESC, S.name ASC ";

    private static final String CHECK_DUPLICATE_MOVIE_QUERY =
            "SELECT id FROM movies WHERE title = ? AND year = ? AND director = ?";

    // Create a dataSource which registered in web.xml
    private DataSource dataSourceRead;
    private DataSource dataSourceWrite;

    public void init(ServletConfig config) {
        try {
            dataSourceRead = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb-read");
            dataSourceWrite = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb-write");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    /**
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse
     * response)
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {

        response.setContentType("application/json"); // Response mime type

        // Retrieve parameter id from url request.
        String id = request.getParameter("id");

        // The log message can be found in localhost log
        request.getServletContext().log("getting id: " + id);

        // Output stream to STDOUT
        PrintWriter out = response.getWriter();

        // Get a connection from dataSource and let resource manager close the connection after usage.
        try (Connection conn = dataSourceRead.getConnection()) {
            PreparedStatement statement = conn.prepareStatement(MOVIE_QUERY);
            statement.setString(1, id);
            ResultSet resultSet = statement.executeQuery();

            List<Movie> movies = Movie.getMoviesFromSql(resultSet);
            Movie.decorateMoviesWithGenres(movies, conn, GENRE_QUERY);
            Movie.decorateMoviesWithStars(movies, conn, STARS_QUERY);

            JsonArray jsonArray = new JsonArray();
            for (Movie movie : movies) {
                jsonArray.add(movie.toJsonObject());
            }

            resultSet.close();
            statement.close();

            // Write JSON string to output
            out.write(jsonArray.toString());
            // Set response status to 200 (OK)
            response.setStatus(200);

        } catch (Exception e) {
            // Write error message JSON object to output
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());

            // Log error to localhost log
            request.getServletContext().log("Error:", e);
            // Set response status to 500 (Internal Server Error)
            response.setStatus(500);
        } finally {
            out.close();
        }

        // Always remember to close db connection after usage. Here it's done by try-with-resources

    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        try (Connection connection = dataSourceWrite.getConnection()) {
            BufferedReader reader = request.getReader();
            JsonObject jsonRequest = JsonParser.parseReader(reader).getAsJsonObject();

            String movieTitle = jsonRequest.get("movieTitle").getAsString();
            String movieYear = jsonRequest.get("movieYear").getAsString();
            String movieDirector = jsonRequest.get("movieDirector").getAsString();
            String starName = jsonRequest.get("starName").getAsString();
            int starBirthYear = jsonRequest.has("starBirthYear") ? jsonRequest.get("starBirthYear").getAsInt() : 0;
            String genreName = jsonRequest.get("genreName").getAsString();

            // duplicate movie check
            PreparedStatement preparedStatement = connection.prepareStatement(CHECK_DUPLICATE_MOVIE_QUERY);
            preparedStatement.setString(1, movieTitle);
            preparedStatement.setString(2, movieYear);
            preparedStatement.setString(3, movieDirector);
            ResultSet duplicateMovieResultSet = preparedStatement.executeQuery();
            if (duplicateMovieResultSet.next()) {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("errorMessage", "Error adding movie: Duplicate movie!");
                response.getWriter().write(jsonObject.toString());
                response.setStatus(HttpServletResponse.SC_CONFLICT);
                return;
            }

            // adding movie to db
            String callProcedure = "{CALL add_movie(?, ?, ?, ?, ?, ?)}";
            CallableStatement callableStatement = connection.prepareCall(callProcedure);
            callableStatement.setString(1, movieTitle);
            callableStatement.setInt(2, Integer.parseInt(movieYear));
            callableStatement.setString(3, movieDirector);
            callableStatement.setString(4, starName);
            callableStatement.setInt(5, starBirthYear);
            callableStatement.setString(6, genreName);
            callableStatement.execute();

            JsonObject jsonResponse = new JsonObject();
            ResultSet procedureResultSet = callableStatement.getResultSet();
            if (procedureResultSet.next()) {
                String movieId = procedureResultSet.getString("movieId");
                String starId = procedureResultSet.getString("starId");
                String genreId = procedureResultSet.getString("genreId");

                System.out.println(movieId);
                System.out.println(starId);
                System.out.println(genreId);

                jsonResponse.addProperty("movieId", movieId);
                jsonResponse.addProperty("starId", starId);
                jsonResponse.addProperty("genreId", genreId);
            }

            procedureResultSet.close();
            callableStatement.close();

            response.getWriter().write(jsonResponse.toString());
            response.setStatus(HttpServletResponse.SC_OK);

        } catch (Exception e) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            response.getWriter().write(jsonObject.toString());

            request.getServletContext().log("Error", e);
            response.setStatus(500);
        } finally {
            response.getWriter().close();
        }
    }
}
