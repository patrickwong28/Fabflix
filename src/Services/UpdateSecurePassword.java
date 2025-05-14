package Services;
import java.sql.*;
import java.util.ArrayList;

import com.google.gson.JsonObject;
import jakarta.servlet.ServletConfig;
import org.jasypt.util.password.PasswordEncryptor;
import org.jasypt.util.password.StrongPasswordEncryptor;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public class UpdateSecurePassword {
    private static final long serialVersionUID = 2L;
    private final String ALTER_PASSWORD_QUERY = "ALTER TABLE customers MODIFY COLUMN password VARCHAR(128)";
    private final String SELECT_ID_PASSWORD_QUERY = "SELECT id, password FROM customers";
    private final String UPDATE_PASSWORD_QUERY = "UPDATE customers SET password=? WHERE id=?";

    private void updatePasswords(Connection connection) {
        try {
            alterPasswordColumn(connection);
            ArrayList<PreparedStatement> updateQueries = getUpdateQueryList(connection);
            executeUpdateQueries(updateQueries);
        } catch (Exception e) {
            System.out.println("Error: something went wrong with updating the passwords");
        }
    }

    private void alterPasswordColumn(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            int alterResult = statement.executeUpdate(ALTER_PASSWORD_QUERY);
        }
    }

    private ArrayList<PreparedStatement> getUpdateQueryList(Connection connection) throws SQLException {
        ArrayList<PreparedStatement> updateQueryList = new ArrayList<>();
        PasswordEncryptor passwordEncryptor = new StrongPasswordEncryptor();

        try (Statement statement = connection.createStatement()) {
            ResultSet resultSet = statement.executeQuery(SELECT_ID_PASSWORD_QUERY);

            // This loop can probably be written as a method to get the ArrayList of PreparedStatements
            while (resultSet.next()) {
                int userId = resultSet.getInt("id");
                String password = resultSet.getString("password");

                String encryptedPassword = passwordEncryptor.encryptPassword(password);
                PreparedStatement updateQuery = connection.prepareStatement(UPDATE_PASSWORD_QUERY);
                updateQuery.setString(1, encryptedPassword);
                updateQuery.setInt(2, userId);
                updateQueryList.add(updateQuery);
            }
            resultSet.close();
        }

        return updateQueryList;
    }

    private void executeUpdateQueries(ArrayList<PreparedStatement> updateQueryList) throws SQLException {
        int updateCount = 0;
        for (PreparedStatement updateQuery : updateQueryList) {
            int updateResult = updateQuery.executeUpdate();
            updateCount++;
        }

        System.out.println("Updated " + updateCount + " users' passwords");
    }

    public static void main(String[] args) throws Exception {
        String loginUser = "mytestuser";
        String loginPassword = "My6$Password";
        String loginUrl = "jdbc:mysql://localhost:3306/moviedb";
        Class.forName("com.mysql.cj.jdbc.Driver");

        try (Connection connection = DriverManager.getConnection(loginUrl, loginUser, loginPassword)) {
            UpdateSecurePassword passwordUpdater = new UpdateSecurePassword();
//            passwordUpdater.init(null);
            passwordUpdater.updatePasswords(connection);
        } catch (Exception e) {
            System.out.println("Error: something went wrong with connecting to the database");
        }

        com.mysql.cj.jdbc.AbandonedConnectionCleanupThread.checkedShutdown();
    }
}
