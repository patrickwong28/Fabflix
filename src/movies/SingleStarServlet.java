package movies;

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
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// Declaring a WebServlet called movies.SingleStarServlet, which maps to url "/api/single-star"
@WebServlet(name = "movies.SingleStarServlet", urlPatterns = "/api/single-star")
public class SingleStarServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;

    private static final String INSERT_STAR_QUERY = "INSERT INTO stars (id, name, birthYear) VALUES (?, ?, ?)";
    private static final String MAX_STAR_ID_QUERY = "SELECT MAX(id) FROM stars";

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
            // Get a connection from dataSource

            // Construct a query with parameter represented by "?"
            String query =
                    "SELECT * " +
                    "FROM stars AS s " +
                    "JOIN stars_in_movies AS sim ON s.id = sim.starId " +
                    "JOIN movies AS m ON sim.movieId = m.id " +
                    "WHERE s.id = ? " +
                    "ORDER BY m.year DESC, m.title ASC";

            // Declare our statement
            PreparedStatement statement = conn.prepareStatement(query);

            // Set the parameter represented by "?" in the query to the id we get from url,
            // num 1 indicates the first "?" in the query
            statement.setString(1, id);

            // Perform the query
            ResultSet rs = statement.executeQuery();

            JsonArray jsonArray = new JsonArray();

            // Iterate through each row of rs
            while (rs.next()) {

                String starId = rs.getString("starId");
                String starName = rs.getString("name");
                String starDob = rs.getString("birthYear");

                String movieId = rs.getString("movieId");
                String movieTitle = rs.getString("title");
                String movieYear = rs.getString("year");
                String movieDirector = rs.getString("director");

                // Create a JsonObject based on the data we retrieve from rs

                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("star_id", starId);
                jsonObject.addProperty("star_name", starName);
                jsonObject.addProperty("star_dob", starDob);
                jsonObject.addProperty("movie_id", movieId);
                jsonObject.addProperty("movie_title", movieTitle);
                jsonObject.addProperty("movie_year", movieYear);
                jsonObject.addProperty("movie_director", movieDirector);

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

        // Always remember to close db connection after usage. Here it's done by try-with-resources

    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        try (Connection connection = dataSourceWrite.getConnection()) {
            BufferedReader reader = request.getReader();
            JsonObject jsonRequest = JsonParser.parseReader(reader).getAsJsonObject();

            String name = jsonRequest.get("starName").getAsString();
            int birthYear = jsonRequest.has("birthYear") ? jsonRequest.get("birthYear").getAsInt() : 0;
            String id = generateStarId(connection);

            PreparedStatement preparedStatement = connection.prepareStatement(INSERT_STAR_QUERY);
            preparedStatement.setString(1, id);
            preparedStatement.setString(2, name);

            if (birthYear != 0) {
                preparedStatement.setInt(3, birthYear);
            }
            else {
                preparedStatement.setNull(3, java.sql.Types.INTEGER);
            }

            System.out.println(name);
            System.out.println(birthYear);
            System.out.println(id);

            preparedStatement.executeUpdate();

            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("starId", id);
            jsonObject.addProperty("starName", name);

            response.getWriter().write(jsonObject.toString());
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

    public String generateStarId(Connection connection) throws SQLException {
        String newId = null;

        PreparedStatement statement = connection.prepareStatement(MAX_STAR_ID_QUERY);
        ResultSet resultSet = statement.executeQuery();

        if (resultSet.next()) {
            String maxId = resultSet.getString(1);

            if (maxId == null) {
                newId = "nm0000001";
            } else {
                String number = maxId.substring(2);
                int nextNumber = Integer.parseInt(number) + 1;
                newId = String.format("nm%07d", nextNumber);
            }
        }

        resultSet.close();
        statement.close();

        return newId;
    }

}
