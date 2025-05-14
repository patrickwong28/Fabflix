package Services;

import org.jasypt.util.password.PasswordEncryptor;
import org.jasypt.util.password.StrongPasswordEncryptor;

import java.sql.*;
import java.util.ArrayList;

public class InsertEmployeeWithEncryption {

    public static final String ALTER_PASSWORD_COLUMN_QUERY =
            "ALTER TABLE employees MODIFY COLUMN password VARCHAR(128)";

    public static final String INSERT_EMPLOYEE_QUERY =
            "INSERT INTO employees (email, password, fullname) " +
                    "VALUES (?, ?, ?)";

    private void alterPasswordColumn(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            int alterResult = statement.executeUpdate(ALTER_PASSWORD_COLUMN_QUERY);
        }
    }

    private void insertEmployeeWithEncryptedPassword(Connection connection) throws SQLException {
        PasswordEncryptor passwordEncryptor = new StrongPasswordEncryptor();
        String email = "classta@email.edu";
        String fullName = "TA CS122B";
        String password = "classta";
        String encryptedPassword = passwordEncryptor.encryptPassword(password);

        try (PreparedStatement statement = connection.prepareStatement(INSERT_EMPLOYEE_QUERY)) {
            statement.setString(1, email);
            statement.setString(2, encryptedPassword);
            statement.setString(3, fullName);
            statement.executeUpdate();
        }
    }

    public static void main(String[] args) throws Exception {
        String loginUser = "mytestuser";
        String loginPassword = "My6$Password";
        String loginUrl = "jdbc:mysql://localhost:3306/moviedb";
        Class.forName("com.mysql.cj.jdbc.Driver");

        try (Connection connection = DriverManager.getConnection(loginUrl, loginUser, loginPassword)) {
            InsertEmployeeWithEncryption passwordUpdater = new InsertEmployeeWithEncryption();
            passwordUpdater.alterPasswordColumn(connection);
            passwordUpdater.insertEmployeeWithEncryptedPassword(connection);
        } catch (Exception e) {
            System.out.println("Error: something went wrong with connecting to the database");
        }

        com.mysql.cj.jdbc.AbandonedConnectionCleanupThread.checkedShutdown();
    }
}
