import java.sql.*;

public class DBConnection {
    private static final String URL = "jdbc:postgresql://localhost:5432/push_down_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "1234";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}