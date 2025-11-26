import java.sql.*;
import java.io.*;
import java.util.Properties;

public class TestDBApp {

    public static void main(String[] args) {

        Properties props = new Properties();

        try {
            // File handling - read DB config
            FileInputStream fis = new FileInputStream("config/db.properties");
            props.load(fis);
            fis.close();

        } catch (FileNotFoundException e) {
            System.out.println("Config file not found: " + e.getMessage());
            return;
        } catch (IOException e) {
            System.out.println("Unable to read config file: " + e.getMessage());
            return;
        }

        String url = props.getProperty("db.url");
        String username = props.getProperty("db.username");
        String password = props.getProperty("db.password");

        Connection con = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(url, username, password);
            System.out.println("Connected to database successfully!");

            insertUser(con, "Adil", "adil@example.com");
            readUsers(con);

        } catch (ClassNotFoundException e) {
            System.out.println("MySQL Driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Unexpected Error: " + e.getMessage());
        } finally {
            try {
                if (con != null)
                    con.close();
                System.out.println("Connection closed.");
            } catch (SQLException e) {
                System.out.println("Error closing connection: " + e.getMessage());
            }
        }
    }

    private static void insertUser(Connection con, String name, String email) throws SQLException {
        String sql = "INSERT INTO users (name, email) VALUES (?, ?)";
        PreparedStatement stmt = con.prepareStatement(sql);
        stmt.setString(1, name);
        stmt.setString(2, email);
        int rows = stmt.executeUpdate();
        System.out.println("Inserted users (" + name + ") – Rows affected: " + rows);
        stmt.close();
    }

    private static void readUsers(Connection con) throws SQLException {
        String sql = "SELECT * FROM users";
        Statement stmt = con.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        System.out.println("\nUsers:");
        while (rs.next()) {
            System.out.println(rs.getInt("id") + " | " + rs.getString("name") + " | " + rs.getString("email"));
        }
        rs.close();
        stmt.close();
    }
}
