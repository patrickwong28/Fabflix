import Models.Item;
import Models.Movie;
import Models.Star;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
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
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@WebServlet(name = "PlaceOrderServlet", urlPatterns = "/api/order")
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

    private static final String SALES_COUNT_QUERY =
            "SELECT COUNT(*) AS totalSales FROM sales";

    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        try (Connection connection = dataSource.getConnection()) {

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

            // get total sales count before adding
            int totalSalesCount = 0;
            PreparedStatement countStatement = connection.prepareStatement(SALES_COUNT_QUERY);
            ResultSet countResultSet = countStatement.executeQuery();
            if (countResultSet.next()) {
                totalSalesCount = countResultSet.getInt(1);
            }
            countResultSet.close();

            // add purchase to database
            PreparedStatement preparedStatementTwo;

            HttpSession session = request.getSession(true);
            int userId = (int) session.getAttribute("userId");
            java.sql.Date today = new java.sql.Date(System.currentTimeMillis());
            HashMap<String, Item> cartItems = (HashMap<String, Item>) session.getAttribute("shoppingCart");
            JsonArray jsonArray = new JsonArray();

            if (cartItems != null) {
                connection.setAutoCommit(false);
                for (String key : cartItems.keySet()) {
                    JsonObject jsonObject = new JsonObject();
                    Item item = cartItems.get(key);
                    preparedStatementTwo = connection.prepareStatement(INSERT_ITEM_QUERY);

                    preparedStatementTwo.setInt(1, userId);
                    preparedStatementTwo.setString(2, item.getMovieId());
                    preparedStatementTwo.setDate(3, today);

                    preparedStatementTwo.executeUpdate();

                    totalSalesCount++;
                    jsonObject.addProperty("userId", userId);
                    jsonObject.addProperty("movieId", item.getMovieId());
                    jsonObject.addProperty("movieTitle", key);
                    jsonObject.addProperty("movieQuantity", item.getQuantity());
                    jsonObject.addProperty("saleId", totalSalesCount);
                    jsonArray.add(jsonObject);

                    preparedStatementTwo.close();
                }

                connection.commit();
                preparedStatement.close();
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
