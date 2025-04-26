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
            String creditCardNumber = request.getParameter("creditCardNumber");
            String expDate = request.getParameter("expiration");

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

            if (!foundCreditCard) {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("errorMessage", "Invalid Credit Card");
                response.getWriter().write(jsonObject.toString());
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            // add purchase to database
            connection.setAutoCommit(false);
            PreparedStatement preparedStatementTwo;

            HttpSession session = request.getSession(true);
            HashMap<String, Integer> cartItems = (HashMap<String, Integer>) session.getAttribute("shoppingCart");
            java.sql.Date today = new java.sql.Date(System.currentTimeMillis());

            for (String key : cartItems.keySet()) {
                int itemCount = cartItems.get(key);

                for (int i = 0; i < itemCount; i++) {
                    preparedStatementTwo = connection.prepareStatement(INSERT_ITEM_QUERY);
                    int userId = (int) session.getAttribute("userId");

                    preparedStatementTwo.setInt(1, userId);
                    preparedStatementTwo.setString(2, key);
                    preparedStatementTwo.setDate(3, today);

                    preparedStatementTwo.executeUpdate();
                }
            }

            cartItems.clear();
            session.setAttribute("shoppingCart", cartItems);

            connection.commit();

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
