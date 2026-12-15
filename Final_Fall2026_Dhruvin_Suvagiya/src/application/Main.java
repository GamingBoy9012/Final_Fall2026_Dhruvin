package application;

import database.Database;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Callback;
import thread.Threads;

public class Main extends Application {

    private TextField studentId = new TextField();
    private TextField studentName = new TextField();
    private TextField courseCode = new TextField();
    private TextField courseName = new TextField();
    private ComboBox<String> semester = new ComboBox<>();
    private DatePicker date = new DatePicker();
    private TableView<String[]> list = new TableView<>();
    private Label message = new Label();

    @Override
    public void start(Stage stage) {
        semester.getItems().addAll("Fall", "Winter", "Summer");
        date.setEditable(false);
        semester.setPrefWidth(250);
        date.setPrefWidth(250);

        // make one column for each title
        String[] titles = {"ID", "Student ID", "Student Name", "Course Code",
                "Course Name", "Semester", "Date"};
        for (int i = 0; i < titles.length; i++) {
            int n = i;
            TableColumn<String[], String> col = new TableColumn<>(titles[i]);
            col.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<String[], String>, ObservableValue<String>>() {
                @Override
                public ObservableValue<String> call(TableColumn.CellDataFeatures<String[], String> d) {
                    return new SimpleStringProperty(d.getValue()[n]);
                }
            });
            list.getColumns().add(col);
        }

        // Top: HBox with logo and title
        Label logo = new Label("\uD83C\uDF93"); // graduation cap
        logo.setStyle("-fx-font-size: 36px; -fx-text-fill: white;");
        Label title = new Label("Student Course Registration System");
        title.setStyle("-fx-font-size: 22px; -fx-text-fill: white;");

        HBox header = new HBox(15, logo, title);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(15));
        header.setStyle("-fx-background-color: #1b3f73;");

        // Left: VBox with two buttons
        Button sideRegisterButton = new Button("Course Registration");
        Button sideViewButton = new Button("View Registrations");
        sideRegisterButton.setPrefWidth(160);
        sideViewButton.setPrefWidth(160);
        sideRegisterButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                studentId.requestFocus();
            }
        });
        sideViewButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                viewRegistrations();
            }
        });

        VBox sideBox = new VBox(10, sideRegisterButton, sideViewButton);
        sideBox.setPadding(new Insets(15));
        sideBox.setStyle("-fx-background-color: #e8eef7;");

        // GridPane for the form
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(12);

        grid.add(new Label("Student ID:"), 0, 0);
        grid.add(studentId, 1, 0);
        grid.add(new Label("Student Name:"), 0, 1);
        grid.add(studentName, 1, 1);
        grid.add(new Label("Course Code:"), 0, 2);
        grid.add(courseCode, 1, 2);
        grid.add(new Label("Course Name:"), 0, 3);
        grid.add(courseName, 1, 3);
        grid.add(new Label("Semester:"), 0, 4);
        grid.add(semester, 1, 4);
        grid.add(new Label("Registration Date:"), 0, 5);
        grid.add(date, 1, 5);

        Button registerButton = new Button("Register Student");
        Button viewButton = new Button("View Registrations");
        registerButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                registerStudent();
            }
        });
        viewButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                viewRegistrations();
            }
        });

        HBox buttons = new HBox(10, registerButton, viewButton);
        grid.add(buttons, 1, 6);

        // Center: VBox with the form above the list
        VBox content = new VBox(20, grid, list);
        content.setPadding(new Insets(20));

        message.setPadding(new Insets(10));

        // BorderPane is the main layout
        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setLeft(sideBox);
        root.setCenter(content);
        root.setBottom(message);

        stage.setTitle("Student Course Registration System");
        stage.setScene(new Scene(root, 850, 650));
        stage.show();
    }

    private void registerStudent() {
        if (studentId.getText().isBlank() || studentName.getText().isBlank()
                || courseCode.getText().isBlank() || courseName.getText().isBlank()) {
            message.setText("Please fill in all the text fields.");
            return;
        }
        if (semester.getValue() == null) {
            message.setText("Please select a semester.");
            return;
        }
        if (date.getValue() == null) {
            message.setText("Please select a registration date.");
            return;
        }

        message.setText(Database.save(
                studentId.getText().trim(), studentName.getText().trim(),
                courseCode.getText().trim(), courseName.getText().trim(),
                semester.getValue(), date.getValue()));
    }

    private void viewRegistrations() {
        message.setText("Loading...");
        Thread thread = new Thread(new Threads(list, message));
        thread.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}