import Models.Movie;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

// Declaring a WebServlet called SingleMovieServlet, which maps to url "/api/single-movie"
@WebServlet(name = "SingleMovieServlet", urlPatterns = "/api/single-movie")
public class SingleMovieServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;

    public static final String MOVIE_QUERY =
            "SELECT M.id, M.title, M.year, M.director, R.rating " +
                    "FROM movies AS M " +
                    "JOIN ratings AS R ON M.id = R.movieId " +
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

    // Create a dataSource which registered in web.xml
    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb");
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
        try (Connection conn = dataSource.getConnection()) {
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
}
