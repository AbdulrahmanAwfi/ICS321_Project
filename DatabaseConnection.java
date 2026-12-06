import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** STUDENT WORKSPACE: configure a local database using environment variables.
 * Requires MySQL Connector/J on the runtime classpath in --mysql mode.
 */
public final class DatabaseConnection {
    private DatabaseConnection() {}
    public static Connection open() throws SQLException {
        String url = System.getenv("GYM_DB_URL");
        String user = System.getenv("GYM_DB_USER");
        String password = System.getenv("GYM_DB_PASSWORD");
        if (url == null || user == null || password == null)
            throw new SQLException("Set GYM_DB_URL, GYM_DB_USER, GYM_DB_PASSWORD environment variables.");
        return DriverManager.getConnection(url, user, password);
    }
}
