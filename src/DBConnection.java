import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    public static Connection getConnection() {
        try {
            Connection conn = DriverManager.getConnection(
                "jdbc:postgresql://localhost:6000/my_app_db",
                "postgres",
                "!@#$%^&*"
            );
            if (conn != null) {
                System.out.println("Connected to the database!");
            }
            return conn;
        } catch (Exception e) {
            System.err.println("Database Connection Error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}
