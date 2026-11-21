package com.tams.tams;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ResetController {
    @FXML
    private TextField id;
    @FXML
    private Text text;
    @FXML
    private Text time;
    private ResultSet resultSetForAdmin;
    private ResultSet resultSetForFaculty;
    private ResultSet resultSetForStudent;
    private Alert alert;
    private String mainId;
    private String email;
    private int recoveryPassword;
    private char flag;
    private int stage = 1;
    private String password;
    private String query;
    @FXML
    private Button exit;
    private Timer timer;
    private TimerTask timerTask;
    @FXML
    private Button reset;

    @FXML
    void resetAction(ActionEvent event) throws SQLException, IOException {
        if (stage == 1) {
            mainId = this.id.getText();
            email = "";

            String queryForAdmin = "SELECT email FROM admin WHERE id = '" + mainId + "'";
            String queryForFaculty = "SELECT email FROM faculty WHERE id = '" + mainId + "'";
            String queryForStudent = "SELECT email FROM student WHERE id = '" + mainId + "'";

            resultSetForAdmin = DBConnection.readDB(queryForAdmin);
            resultSetForFaculty = DBConnection.readDB(queryForFaculty);
            resultSetForStudent = DBConnection.readDB(queryForStudent);

            if (resultSetForAdmin.next()) {
                email = resultSetForAdmin.getString(1);
                flag = 'a';
            }
            else if (resultSetForFaculty.next()) {
                email = resultSetForFaculty.getString(1);
                flag = 'f';
            }
            else if (resultSetForStudent.next()) {
                email = resultSetForStudent.getString(1);
                flag = 's';
            }
            else {
                alert = new Alert(Alert.AlertType.NONE);
                alert.setTitle("Wrong ID/Username!");
                alert.setContentText("Invalid Id/username! Try Again.");
                alert.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
                alert.showAndWait();

                this.id.clear();
                return;
            }


            recoveryPassword = (int) (1000 + (Math.random() * 9999));
            String subject = "TAMS: Password Recovery";
            String message = "Your Password Recovery Code: " + recoveryPassword;
            String to = email;
            String from = Env.get("MAIL_USERNAME");
            EmailSender.sendEmail(message, subject, to, from);

            this.id.clear();
            this.id.setPromptText("recovery code");
            text.setText("Your password recovery code is send to your Email. Please enter the code here with in 5 min.");
            reset.setText("Submit Code");

            timer = new Timer();
            timerTask = new TimerTask() {
                int min = 4;
                int sec = 60;
                @Override
                public void run() {
                    if (sec >= 0) {
                        time.setText(min + " : " + sec);
                        sec--;
                    } else if (min > 0){
                        sec = 60;
                        min--;
                    } else {
                        text.setText("Your password recovery code is Expired! Please Exit And Try Again.");
                        text.setFill(Color.RED);
                        time.setText("");
                        reset.setDisable(true);
                        timer.cancel();
                    }
                }
            };
            timer.scheduleAtFixedRate(timerTask, 0, 1000);

            stage++;
        }

        else if (stage == 2) {
            String code = this.id.getText();

            if (Objects.equals(code, recoveryPassword + "")) {
                text.setText("Recovery Code is Correct. Please enter your new Password.");
                this.id.clear();
                this.id.setPromptText("password");
                reset.setText("Change Password");
                timer.cancel();
                time.setText("");
                stage++;
            } else {
                alert = new Alert(Alert.AlertType.NONE);
                alert.setTitle("Wrong Recovery Code!");
                alert.setContentText("Invalid Recovery Code! Try Again.");
                alert.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
                alert.showAndWait();

                this.id.clear();
            }
        }

        else if (stage == 3) {
            password = this.id.getText();

            if (flag == 'a')
                query = "UPDATE admin SET `password`='" + password + "' WHERE id = '" + mainId + "'";
            else if (flag == 'f')
                query = "UPDATE faculty SET `password`='" + password + "' WHERE id = '" + mainId + "'";
            else if (flag == 's')
                query = "UPDATE student SET `password`='" + password + "' WHERE id = '" + mainId + "'";

            DBConnection.updateDB(query);

            String subject = "TAMS: Password Changed";
            String message = "Your TAMS account password has been changed successfully.";
            String to = email;
            String from = Env.get("MAIL_USERNAME");
            EmailSender.sendEmail(message, subject, to, from);

            alert = new Alert(Alert.AlertType.NONE);
            alert.setTitle("Password Changed Successfully!");
            alert.setContentText("Your password change successfully! Please Login.");
            alert.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
            alert.showAndWait();

            FXMLLoader fxmlLoader = new FXMLLoader(Login.class.getResource("login.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            Stage stage = (Stage) reset.getScene().getWindow();
            stage.setTitle("Admin");
            stage.setScene(scene);
            stage.show();
        }

    }

    @FXML
    void exitAction(ActionEvent event) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Login.class.getResource("login.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        Stage stage = (Stage) reset.getScene().getWindow();
        stage.setTitle("Admin");
        stage.setScene(scene);
        stage.show();
    }

}
