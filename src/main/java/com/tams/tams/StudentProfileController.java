package com.tams.tams;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

import java.io.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;

public class StudentProfileController {

    @FXML
    private Label id;
    @FXML
    private TextField oldPassword;
    @FXML
    private TextField newPassword;
    @FXML
    private TextField confirmNewPassword;
    @FXML
    private Button changePassword;
    @FXML
    private VBox nameVBox;
    @FXML
    private Label name;
    @FXML
    private Label email;
    @FXML
    private Label phoneNumber;
    @FXML
    private Label dept;
    @FXML
    private Label trimester;
    @FXML
    private Label completedCredits;
    @FXML
    private Label cgpa;
    @FXML
    private ImageView imageView;
    private String mainId;
    private String query;
    private ResultSet resultSet;
    private String mailEmail;
    private String password;
    private Alert alert;

    public void setup(String id) throws SQLException, IOException {
        mainId = id;
        query = "SELECT * FROM `student` WHERE id = '" + mainId + "'";
        resultSet = DBConnection.readDB(query);


        if (resultSet.next()) {
            name.setText("Name: " + resultSet.getString(4));
            this.id.setText("ID: " + mainId);
            email.setText("Email: " + resultSet.getString(5));
            phoneNumber.setText("Phone Number: " + resultSet.getString(6));
            dept.setText("Dept: " + resultSet.getString(8));
            trimester.setText("Post: " + resultSet.getString(9));
            completedCredits.setText("Completed Credits: " + resultSet.getString(10));
            cgpa.setText("CGPA: " + resultSet.getString(11));

            InputStream inputStream = resultSet.getBinaryStream(7);
            OutputStream outputStream = new FileOutputStream(new File("image.jpg"));
            byte[] content = new byte[1024];
            int size = 0;

            while ((size = inputStream.read(content)) != -1) {
                outputStream.write(content, 0, size);
            }

            inputStream.close();
            outputStream.close();

            Image image = new Image("file:image.jpg");
            imageView.setImage(image);
            imageView.setFitWidth(150);
            imageView.setFitHeight(150);
        }
    }

    @FXML
    public void changePasswordAction(ActionEvent event) throws SQLException {
        query = "SELECT `password`, `email` FROM `student` WHERE id = '" + mainId + "'";
        resultSet = DBConnection.readDB(query);
        if (resultSet.next()) {
            password = resultSet.getString(1);
            mailEmail = resultSet.getString(2);
        }

        if (Objects.equals(password, oldPassword.getText()) &&
                Objects.equals(newPassword.getText(), confirmNewPassword.getText())) {
            query = "UPDATE `student` SET `password`='" + newPassword.getText() + "' WHERE id = '" + mainId + "'";
            DBConnection.updateDB(query);

            String subject = "TAMS: Password Changed";
            String mail = "Your TAMS account password has been changed successfully.";
            String to = mailEmail;
            String from = Env.get("MAIL_USERNAME");
            EmailSender.sendEmail(mail, subject, to, from);

            alert = new Alert(Alert.AlertType.NONE);
            alert.setTitle("Password Changed!");
            alert.setContentText("Your password changed successfully!");
            alert.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
            alert.showAndWait();
        } else {
            alert = new Alert(Alert.AlertType.NONE);
            alert.setTitle("Wrong Information !");
            alert.setContentText("Old password is WRONG OR new password and confirm new password DOESN'T MATCH! Please try again.");
            alert.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
            alert.showAndWait();
        }

        oldPassword.clear();
        newPassword.clear();
        confirmNewPassword.clear();
    }

}
