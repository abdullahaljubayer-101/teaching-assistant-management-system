package com.tams.tams;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Objects;

public class SectionDataEntryController {

    @FXML
    private TextField course;
    @FXML
    private TextField courseTitle;
    @FXML
    private VBox nameVBox;
    @FXML
    private TextField numberOfStudent;
    @FXML
    private TextField section;
    @FXML
    private TextField time;
    @FXML
    private Button update;
    @FXML
    private VBox vBox;
    private Alert alert;

    @FXML
    void updateAction(ActionEvent event) throws SQLException {
        if (Objects.equals(course.getText(), "") || Objects.equals(courseTitle.getText(), "") ||
                Objects.equals(section.getText(), "") || Objects.equals(time.getText(), "") ||
                Objects.equals(numberOfStudent.getText(), "")) {
            alert = new Alert(Alert.AlertType.NONE);
            alert.setTitle("Warning!");
            alert.setContentText("Filled up all the field.");
            alert.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
            alert.showAndWait();

            course.clear();
            courseTitle.clear();
            section.clear();
            time.clear();
            numberOfStudent.clear();

            return;
        }

        Connection connection = DriverManager.getConnection(Env.get("DB_URL", "jdbc:mysql://localhost:3307/tams"), Env.get("DB_USERNAME", "root"), Env.get("DB_PASSWORD", ""));
        PreparedStatement statement = connection.prepareStatement("INSERT INTO `classes`(`course`, `courseTitle`, `section`, `time`, `numberOfStudent`, `isTASelected`, `idTA`) VALUES (?,?,?,?,?,?,?)");
        statement.setString(1, course.getText());
        statement.setString(2, courseTitle.getText());
        statement.setString(3, section.getText());
        statement.setString(4, time.getText());
        statement.setInt(5, Integer.parseInt(numberOfStudent.getText()));
        statement.setInt(6, 0);
        statement.setString(7, "");

        statement.executeUpdate();

        course.clear();
        courseTitle.clear();
        section.clear();
        time.clear();
        numberOfStudent.clear();

        alert = new Alert(Alert.AlertType.NONE);
        alert.setTitle("Successful!");
        alert.setContentText("Section information updated successfully");
        alert.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        alert.showAndWait();
    }

}
