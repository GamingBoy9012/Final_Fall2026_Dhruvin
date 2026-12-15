package thread;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import database.Database;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;

public class Threads implements Runnable {

    private TableView<String[]> list;
    private Label message;

    public Threads(TableView<String[]> list, Label message) {
        this.list = list;
        this.message = message;
    }

    @Override
    public void run() {
        String sql = "SELECT * FROM registrations";
        ArrayList<String[]> rows = new ArrayList<>();

        try (Connection c = Database.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet rs = p.executeQuery()) {

            // each row is a small list of values, one per column
            while (rs.next()) {
                rows.add(new String[] {
                        rs.getString("registration_id"),
                        rs.getString("student_id"),
                        rs.getString("student_name"),
                        rs.getString("course_code"),
                        rs.getString("course_name"),
                        rs.getString("semester"),
                        rs.getString("registration_date")
                });
            }

            Platform.runLater(new Runnable() {
                @Override
                public void run() {
                    list.getItems().setAll(rows);
                    message.setText("Records found: " + rows.size());
                }
            });

        } catch (Exception e) {
            Platform.runLater(new Runnable() {
                @Override
                public void run() {
                    message.setText("Database error: " + e.getMessage());
                }
            });
        }
    }
}