import Models.Employee;
import Models.User;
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
import org.jasypt.util.password.StrongPasswordEncryptor;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet(name = "LoginServlet", urlPatterns = "/api/login")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;
    private DataSource dataSourceWrite;

    private final String PASSWORD_LOOKUP_QUERY_CUSTOMER = "SELECT c.id, c.email, c.password FROM customers c WHERE c.email = ? ";
    private final String PASSWORD_LOOKUP_QUERY_EMPLOYEE = "SELECT e.email, e.password, e.fullname FROM employees e WHERE e.email = ? ";
    private final String RECAPTCHA_ERROR_MESSAGE = "Please try again, it looks like we couldn't verify you as a human this time";
    private final String EMAIL_ERROR_MESSAGE = "Invalid email";
    private final String PASSWORD_ERROR_MESSAGE = "Invalid password";
    private final String LOGIN_SUCCESS_MESSAGE = "Successfully logged in";

    public void init(ServletConfig config) {
        try {
            dataSourceWrite = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb-write");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

//        String gRecaptchaResponse = request.getParameter("g-recaptcha-response");
//
//        try {
//            if (!verifyRecaptcha(gRecaptchaResponse, response, out)) return; // refactor
//        } catch (Exception e) {
//            handleErrorResponse(request, response, e, HttpServletResponse.SC_FORBIDDEN, out);
//            out.close();
//            return;
//        }

        String inputEmail = request.getParameter("email");
        String inputPassword = request.getParameter("password");
        request.getServletContext().log("Getting email: " + inputEmail);
        request.getServletContext().log("Getting password: " + inputPassword);

        String type = request.getParameter("type");

        try (Connection conn = dataSourceWrite.getConnection()) {
            JsonObject jsonObject = new JsonObject();
            boolean isUserFound = false;
            boolean isPasswordMatch = false;

            if ("employee".equals(type)) {
                Employee employee = getEmployeeCredentials(inputEmail, conn);
                if (employee != null) {
                    isUserFound = true;
                    request.getServletContext().log("Getting real password: " + employee.getPassword());
                    isPasswordMatch = authenticatePassword(inputPassword, employee.getPassword());

                    if (isPasswordMatch) {
                        createEmployeeSession(request, employee.getFullName(), employee.getEmail());
                        jsonObject.addProperty("credentials", "test");
                        jsonObject.addProperty("message", LOGIN_SUCCESS_MESSAGE);
                    }
                }
            }
            else { // type == "customer"
                User user = getUserCredentials(inputEmail, conn);
                if (user != null) {
                    isUserFound = true;
                    request.getServletContext().log("Getting real password: " + user.getPassword());
                    isPasswordMatch = authenticatePassword(inputPassword, user.getPassword());

                    if (isPasswordMatch) {
                        createUserSession(request, user.getId(), user.getEmail()); // refactor
                        jsonObject.addProperty("credentials", "test");
                        jsonObject.addProperty("message", LOGIN_SUCCESS_MESSAGE);
                    }
                }
            }

            if (!isUserFound) throw new IllegalArgumentException(EMAIL_ERROR_MESSAGE);
            else if (isUserFound && !isPasswordMatch) throw new IllegalArgumentException(PASSWORD_ERROR_MESSAGE);

            out.write(jsonObject.toString());
            response.setStatus(HttpServletResponse.SC_OK);
        } catch (IllegalArgumentException e) {
//            JsonObject jsonObject = new JsonObject();
//            jsonObject.addProperty("errorMessage", e.getMessage());
//            out.write(jsonObject.toString());
//            request.getServletContext().log("Error: ", e);
//            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            handleErrorResponse(request, response, e, HttpServletResponse.SC_UNAUTHORIZED, out); // refactor
        } catch (Exception e) {
//            JsonObject jsonObject = new JsonObject();
//            jsonObject.addProperty("errorMessage", e.getMessage());
//            out.write(jsonObject.toString());
//            request.getServletContext().log("Error", e);
//            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            handleErrorResponse(request, response, e, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, out); // refactor
        } finally {
            out.close();
        }
    }

    private boolean verifyRecaptcha(String gRecaptchaResponse, HttpServletResponse response, PrintWriter out) throws IOException {
        try {
            RecaptchaVerifyUtils.verify(gRecaptchaResponse);
            return true;
        } catch (Exception e) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", RECAPTCHA_ERROR_MESSAGE);
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.write(jsonObject.toString());
            out.close();
            return false;
        }
    }

    private User getUserCredentials(String email, Connection conn) throws Exception {
        try (PreparedStatement statement = conn.prepareStatement(PASSWORD_LOOKUP_QUERY_CUSTOMER)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    int userId = resultSet.getInt("id");
                    String userEmail = resultSet.getString("email");
                    String userPassword = resultSet.getString("password");
                    return new User(userId, userEmail, userPassword);
                }
                else {
                    return null;
                }
            }
        }
    }

    private Employee getEmployeeCredentials(String email, Connection conn) throws Exception {
        try (PreparedStatement statement = conn.prepareStatement(PASSWORD_LOOKUP_QUERY_EMPLOYEE)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    String employeeFullName = resultSet.getString("fullname");
                    String employeeEmail = resultSet.getString("email");
                    String employeePassword = resultSet.getString("password");
                    return new Employee(employeeFullName, employeeEmail, employeePassword);
                }
                else {
                    return null;
                }
            }
        }
    }

    private void createUserSession(HttpServletRequest request, int userId, String userEmail) {
        HttpSession session = request.getSession(true);
        session.setAttribute("userId", userId);
        session.setAttribute("userEmail", userEmail);
    }

    private void createEmployeeSession(HttpServletRequest request, String employeeFullName, String employeeEmail) {
        HttpSession session = request.getSession(true);
        session.setAttribute("employeeFullName", employeeFullName);
        session.setAttribute("employeeEmail", employeeEmail);
    }

    private void handleErrorResponse(HttpServletRequest request, HttpServletResponse response, Exception e,
                                     int statusCode, PrintWriter out) throws IOException {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("errorMessage", e.getMessage());
        out.write(jsonObject.toString());
        request.getServletContext().log("Error: ", e);
        response.setStatus(statusCode);
    }

    private boolean authenticatePassword(String inputPassword, String userPassword) {
//        return new StrongPasswordEncryptor().checkPassword(inputPassword, encryptedPassword);
        return inputPassword != null && inputPassword.equals(userPassword);
    }
}