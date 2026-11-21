package com.tams.tams;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.sql.*;
import java.util.Objects;


public class CreateStudentACController {
    @FXML
    private Button choose;
    @FXML
    private Button create;
    @FXML
    private Label message;
    @FXML
    private TextField dept;
    @FXML
    private TextField email;
    @FXML
    private TextField id;
    @FXML
    private TextField name;
    @FXML
    private VBox nameVBox;
    @FXML
    private TextField password;
    @FXML
    private TextField phoneNumber;
    @FXML
    private TextField trimester;
    @FXML
    private TextField completedCredits;
    @FXML
    private TextField cgpa;
    @FXML
    private VBox vBox;
    private InputStream image;
    private File file;
    private Alert alert;

    @FXML
    void chooseAction(ActionEvent event) throws FileNotFoundException {
        FileChooser fileChooser = new FileChooser();
        file = fileChooser.showOpenDialog(null);
        image = new FileInputStream(new File(file.getAbsolutePath()));
        message.setText(file.getName());
    }

    @FXML
    void createAction(ActionEvent event) throws SQLException {
        if (Objects.equals(id.getText(), "") || Objects.equals(password.getText(), "") ||
                Objects.equals(name.getText(), "") || Objects.equals(email.getText(), "") ||
                Objects.equals(phoneNumber.getText(), "") || Objects.equals(dept.getText(), "") ||
                Objects.equals(trimester.getText(), "") || Objects.equals(completedCredits.getText(), "") ||
                Objects.equals(cgpa.getText(), "") || file == null) {
            alert = new Alert(Alert.AlertType.NONE);
            alert.setTitle("Warning!");
            alert.setContentText("Filled up all the field.");
            alert.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
            alert.showAndWait();

            id.clear();
            password.clear();
            name.clear();
            email.clear();
            phoneNumber.clear();
            dept.clear();
            trimester.clear();
            completedCredits.clear();
            cgpa.clear();
            message.setText("Choose a Profile Image");

            return;
        }

        Connection connection = DriverManager.getConnection(Env.get("DB_URL", "jdbc:mysql://localhost:3307/tams"), Env.get("DB_USERNAME", "root"), Env.get("DB_PASSWORD", ""));
        PreparedStatement statement = connection.prepareStatement("INSERT INTO `student`(`id`, `password`, `name`, `email`, `phoneNumber`, `image`, `dept`, `trimester`, `completedCredits`, `cgpa`, `isTA`) VALUES (?,?,?,?,?,?,?,?,?,?,?)");
        statement.setString(1, id.getText());
        statement.setString(2, password.getText());
        statement.setString(3, name.getText());
        statement.setString(4, email.getText());
        statement.setString(5, phoneNumber.getText());
        statement.setBlob(6, image);
        statement.setString(7, dept.getText());
        statement.setInt(8, Integer.parseInt(trimester.getText()));
        statement.setInt(9, Integer.parseInt(completedCredits.getText()));
        statement.setFloat(10, Float.parseFloat(cgpa.getText()));
        statement.setInt(11, 0);

        statement.executeUpdate();

        String subject = "TAMS: New Student Account";
        String mail = "Your TAMS account has been created successfully.\n\n" +
                "Your current login information:\n" +
                "id/username: " + id.getText() + "\n" +
                "password: " + password.getText() + "\n" +
                "(Please change your password when you login for the first time)";
        String to = email.getText();
        String from = Env.get("MAIL_USERNAME");
        EmailSender.sendEmail(mail, subject, to, from);

        id.clear();
        password.clear();
        name.clear();
        email.clear();
        phoneNumber.clear();
        dept.clear();
        trimester.clear();
        completedCredits.clear();
        cgpa.clear();
        message.setText("Choose a Profile Image");

        alert = new Alert(Alert.AlertType.NONE);
        alert.setTitle("Successful!");
        alert.setContentText("Student account created successfully");
        alert.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        alert.showAndWait();
    }

}
