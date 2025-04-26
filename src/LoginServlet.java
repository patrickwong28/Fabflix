import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet(name = "LoginServlet", urlPatterns = "/api/login")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;
    private DataSource dataSource;

    final String query = "SELECT c.id, c.email, c.password FROM customers c WHERE c.email = ? ";

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        // If session exists, redirect (how do I make it so that when they try to navigate to login when session
        // exists, they get redirected to the main page without clicking the login button)
//        HttpSession existingSession = request.getSession(false);
//        if (existingSession != null && existingSession.getAttribute("userId") != null) {
//            JsonObject jsonObject = new JsonObject();
//            jsonObject.addProperty("redirect", "index.html");
//            out.write(jsonObject.toString());
//            response.setStatus(200);
//            return;
//        }

        String inputEmail = request.getParameter("email");
        String inputPassword = request.getParameter("password");

        request.getServletContext().log("Getting email: " + inputEmail);
        request.getServletContext().log("Getting password: " + inputPassword);

        try (Connection conn = dataSource.getConnection()) {
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setString(1, inputEmail);
            ResultSet rs = statement.executeQuery();

            JsonObject jsonObject = new JsonObject();
            boolean isUserFound = false;
            boolean isPasswordMatch = false;

            if (rs.next()) {
                int userId = rs.getInt("id");
                String userEmail = rs.getString("email");
                String userPassword = rs.getString("password");

                request.getServletContext().log("Getting real password: " + userPassword);

                isUserFound = true;
                isPasswordMatch = authenticatePassword(userPassword, inputPassword);
                if (isPasswordMatch) {
                    HttpSession session = request.getSession(true);
                    session.setAttribute("userId", userId);
                    session.setAttribute("userEmail", userEmail);
                    jsonObject.addProperty("message", "Login successful");
                }
            }

            rs.close();
            statement.close();

            if (!isUserFound) throw new IllegalArgumentException("Invalid email");
            else if (isUserFound && !isPasswordMatch) throw new IllegalArgumentException("Invalid password");

            out.write(jsonObject.toString());
            response.setStatus(200);
        } catch (IllegalArgumentException e) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());

            request.getServletContext().log("Error: ", e);
            response.setStatus(401);
        } catch (Exception e) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());

            request.getServletContext().log("Error", e);
            response.setStatus(500);
        } finally {
            out.close();
        }
    }

    public boolean authenticatePassword(String password, String inputPassword) {
        return password != null && password.equals(inputPassword);
    }
}