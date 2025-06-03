package movies;

import common.Models.Item;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.jsonwebtoken.Claims;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.IOException;
import java.sql.*;
import java.util.HashMap;

@WebServlet(name = "movies.PlaceOrderServlet", urlPatterns = "/api/order")
public class PlaceOrderServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;
    private static final String CREDIT_CARD_VERIFICATION_QUERY =
        "SELECT * " +
        "FROM creditcards as C " +
        "WHERE C.id = ? " +
        "AND C.firstName = ? " +
        "AND C.lastName = ? " +
        "AND expiration = ?";

    private static final String INSERT_ITEM_QUERY =
            "INSERT INTO sales (customerId, movieId, saleDate) VALUES (?, ?, ?)";

    private static final String LAST_SALE_ID_QUERY =
            "SELECT id FROM sales ORDER BY id DESC LIMIT 1";

    private DataSource dataSourceWrite;

    public void init(ServletConfig config) {
        try {
            dataSourceWrite = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb-write");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        try (Connection connection = dataSourceWrite.getConnection()) {

            String inputLastName = request.getParameter("lastName");
            String inputFirstName = request.getParameter("firstName");
            String creditCardNumber = request.getParameter("cardNumber");
            String expDate = request.getParameter("expirationDate");

            // verify that credit card exists in the database
            PreparedStatement preparedStatement = connection.prepareStatement(CREDIT_CARD_VERIFICATION_QUERY);
            preparedStatement.setString(1, creditCardNumber);
            preparedStatement.setString(2, inputFirstName);
            preparedStatement.setString(3, inputLastName);
            preparedStatement.setString(4, expDate);

            ResultSet resultSet = preparedStatement.executeQuery();
            boolean foundCreditCard = resultSet.next();

            resultSet.close();
            preparedStatement.close();

            System.out.println("inputFirstName: " + inputFirstName);
            System.out.println("inputLastName: " + inputLastName);
            System.out.println("creditCardNumber: " + creditCardNumber);
            System.out.println("expDate: " + expDate);
            System.out.println("Found Credit Card: " + foundCreditCard);

            if (!foundCreditCard) {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("errorMessage", "Invalid Credit Card");
                response.getWriter().write(jsonObject.toString());
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            Claims claims = (Claims) request.getAttribute("claims");
            int userId = Integer.parseInt(claims.get("userId", String.class));

            HttpSession session = request.getSession(true);
            java.sql.Date today = new java.sql.Date(System.currentTimeMillis());
            HashMap<String, Item> cartItems = (HashMap<String, Item>) session.getAttribute("shoppingCart");
            JsonArray jsonArray = new JsonArray();

            if (cartItems != null) {
                connection.setAutoCommit(false);

                PreparedStatement insertStatement = connection.prepareStatement(INSERT_ITEM_QUERY, Statement.RETURN_GENERATED_KEYS);

                for (String key : cartItems.keySet()) {
                    Item item = cartItems.get(key);

                    insertStatement.setInt(1, userId);
                    insertStatement.setString(2, item.getMovieId());
                    insertStatement.setDate(3, today);

                    insertStatement.executeUpdate();

                    ResultSet generatedKeys = insertStatement.getGeneratedKeys();
                    if (generatedKeys.next()) {
                        int saleId = generatedKeys.getInt(1);

                        JsonObject saleJson = new JsonObject();
                        saleJson.addProperty("userId", userId);
                        saleJson.addProperty("movieId", item.getMovieId());
                        saleJson.addProperty("movieTitle", key);
                        saleJson.addProperty("movieQuantity", item.getQuantity());
                        saleJson.addProperty("saleId", saleId);

                        jsonArray.add(saleJson);
                    }
                    generatedKeys.close();

                }

                connection.commit();
                insertStatement.close();

                cartItems.clear();
                session.setAttribute("shoppingCart", cartItems);
            }

            response.getWriter().write(jsonArray.toString());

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
