package database;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;


public class Database {
    private static final String URL = "jdbc:mysql://localhost:3306/college";
    private static final String USER = "root";
    private static final String PASSWORD = "class123";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static String save(String id, String name, String code,
            String course, String semester, LocalDate date) {

        String sql = "INSERT INTO registrations (student_id, student_name, course_code, "
                + "course_name, semester, registration_date) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection c = getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setString(1, id);
            p.setString(2, name);
            p.setString(3, code);
            p.setString(4, course);
            p.setString(5, semester);
            p.setDate(6, Date.valueOf(date));
            p.executeUpdate();
            return "Registration successful!";

        } catch (Exception e) {
            return "Database error: " + e.getMessage();
        }
    }
}
