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
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "MovieListServlet", urlPatterns = "/api/movie-list")
public class MovieListServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;
    public static final String MOVIE_QUERY =
            "SELECT M.id, M.title, M.year, M.director, IFNULL(R.rating, 'N/A') as rating " +
                    "FROM movies AS M " +
                    "LEFT JOIN ratings AS R ON M.id = R.movieId " +
                    "ORDER BY R.rating DESC " +
                    "LIMIT 20";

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

    /**
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse
     * response)
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement statement = connection.prepareStatement(MOVIE_QUERY);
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