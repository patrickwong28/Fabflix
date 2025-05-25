import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "DatabaseMetadataServlet", urlPatterns = "/api/database-metadata")
public class DatabaseMetadataServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;

    // Create a dataSource which registered in web.xml
    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb-read");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");

        try (Connection connection = dataSource.getConnection()) {
            JsonArray tablesArray = new JsonArray();
            java.sql.DatabaseMetaData metaData = connection.getMetaData();
            ResultSet tables = metaData.getTables(null, null, "%", new String[] { "TABLE" });
            while (tables.next()) {
                String tableName = tables.getString("TABLE_NAME");
                JsonObject tableObject = new JsonObject();
                tableObject.addProperty("tableName", tableName);

                JsonArray columnsArray = new JsonArray();
                ResultSet columns = metaData.getColumns(null, null, tableName, null);
                while (columns.next()) {
                    JsonObject columnObject = new JsonObject();
                    String columnName = columns.getString("COLUMN_NAME");
                    String columnType = columns.getString("TYPE_NAME");
                    columnObject.addProperty("columnName", columnName);
                    columnObject.addProperty("columnType", columnType);
                    columnsArray.add(columnObject);
                }
                tableObject.add("columns", columnsArray);
                tablesArray.add(tableObject);
            }
            JsonObject responseObject = new JsonObject();
            responseObject.add("tables", tablesArray);
            response.getWriter().write(responseObject.toString());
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
