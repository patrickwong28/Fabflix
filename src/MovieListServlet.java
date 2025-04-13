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

@WebServlet(name = "MovieListServlet", urlPatterns = "/api/movie-list")
public class MovieListServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;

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

        // Output stream to STDOUT
        PrintWriter out = response.getWriter();

        // Get a connection from dataSource and let resource manager close the connection after usage.
        try (Connection conn = dataSource.getConnection()) {
            String query =
                    "SELECT  m.id AS movieId, m.title, m.year, m.director, r.rating, " +
                    "    ( " +
                    "        SELECT GROUP_CONCAT(g.name ORDER BY g.name SEPARATOR ', ') " +
                    "        FROM genres_in_movies gm " +
                    "        JOIN genres g ON gm.genreId = g.id " +
                    "        WHERE gm.movieId = m.id " +
                    "        LIMIT 3 " +
                    "    ) AS genres, " +
                    "    ( " +
                    "        SELECT GROUP_CONCAT(s.name ORDER BY s.name SEPARATOR ', ') " +
                    "        FROM stars_in_movies sm " +
                    "        JOIN stars s ON sm.starId = s.id " +
                    "        WHERE sm.movieId = m.id " +
                    "        LIMIT 3 " +
                    "    ) AS stars, " +
                    "    ( " +
                    "        SELECT GROUP_CONCAT(s.id ORDER BY s.id SEPARATOR ', ') " +
                    "        FROM stars_in_movies sm " +
                    "        JOIN stars s ON sm.starId = s.id " +
                    "        WHERE sm.movieId = m.id " +
                    "        LIMIT 3 " +
                    "    ) AS starIds " +
                    "FROM movies m " +
                    "JOIN ratings r ON m.id = r.movieId " +
                    "ORDER BY r.rating DESC " +
                    "LIMIT 20;";


            PreparedStatement statement = conn.prepareStatement(query);
            ResultSet rs = statement.executeQuery();
            JsonArray jsonArray = new JsonArray();

            // Iterate through each row of rs
            while (rs.next()) {
                String title = rs.getString("title");
                String year = rs.getString("year");
                String director = rs.getString("director");
                String genres = rs.getString("genres");
                String stars = rs.getString("stars");
                double rating = rs.getDouble("rating");
                String movieId = rs.getString("movieId");
                String starId = rs.getString("starIds");

                // Create a JsonObject based on the data we retrieve from rs
                JsonObject jsonObject = new JsonObject();

                jsonObject.addProperty("movie_title", title);
                jsonObject.addProperty("movie_year", year);
                jsonObject.addProperty("movie_director", director);
                jsonObject.addProperty("movie_rating", rating);
                jsonObject.addProperty("movie_genres", genres);
                jsonObject.addProperty("movie_stars", stars);
                jsonObject.addProperty("movie_id", movieId);
                jsonObject.addProperty("star_ids", starId);

                jsonArray.add(jsonObject);
            }
            rs.close();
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



    }

}