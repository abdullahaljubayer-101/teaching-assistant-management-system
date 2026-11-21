package com.tams.tams;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;

public class StudentController {

    @FXML
    private HBox applyForTAHBox;
    @FXML
    private BorderPane borderPane;
    @FXML
    private HBox chatHBox;
    @FXML
    private Label chatLabel;
    @FXML
    private Label applyForTALabel;
    @FXML
    private Label id;
    @FXML
    private HBox logoutHBox;
    @FXML
    private Label logoutLabel;
    @FXML
    private Label name;
    @FXML
    private HBox profileHBox;
    @FXML
    private ImageView profileImage;
    @FXML
    private Label profileLabel;
    @FXML
    private HBox taHBox;
    @FXML
    private Label taLabel;
    private String mainId;
    private VBox vBox;

    @FXML
    void profileMouseEntered(MouseEvent event) {
        profileHBox.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(227, 142, 51), 10, 0, 0, 0);");
    }
    @FXML
    void profileMouseExited(MouseEvent event) {
        profileHBox.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0, 0, 0, 0.2), 10, 0, 0, 0);");
    }

    @FXML
    void taMouseEntered(MouseEvent event) {
        taHBox.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(227, 142, 51), 10, 0, 0, 0);");
    }
    @FXML
    void taMouseExited(MouseEvent event) {
        taHBox.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0, 0, 0, 0.2), 10, 0, 0, 0);");
    }

    @FXML
    void applyForTAMouseEntered(MouseEvent event) {
        applyForTAHBox.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(227, 142, 51), 10, 0, 0, 0);");
    }
    @FXML
    void applyForTAMouseExited(MouseEvent event) {
        applyForTAHBox.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0, 0, 0, 0.2), 10, 0, 0, 0);");
    }

    @FXML
    void chatMouseEntered(MouseEvent event) {
        chatHBox.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(227, 142, 51), 10, 0, 0, 0);");
    }
    @FXML
    void chatMouseExited(MouseEvent event) {
        chatHBox.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0, 0, 0, 0.2), 10, 0, 0, 0);");
    }

    @FXML
    void logoutMouseEntered(MouseEvent event) {
        logoutHBox.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(227, 142, 51), 10, 0, 0, 0);");
    }
    @FXML
    void logoutMouseExited(MouseEvent event) {
        logoutHBox.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0, 0, 0, 0.2), 10, 0, 0, 0);");
    }

    public void setId(String id) {
        this.mainId = id;
    }

    @FXML
    void profileAction(MouseEvent event) throws IOException, SQLException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("studentProfile.fxml"));
        vBox = loader.load();
        StudentProfileController studentProfileController = loader.getController();
        studentProfileController.setup(mainId);
        borderPane.setCenter(vBox);
    }

    @FXML
    void taAction(MouseEvent event) throws IOException, SQLException {
        String query = "SELECT `wantTA` FROM `student` WHERE id = '"+mainId+"'";
        ResultSet resultSet = DBConnection.readDB(query);

        if (resultSet.next()) {
            if (resultSet.getInt(1) == 1) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("taStudent.fxml"));
                vBox = loader.load();
                TAStudentController taStudentController = loader.getController();
                taStudentController.setup(mainId);
                borderPane.setCenter(vBox);
            } else {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("taStudentNo.fxml"));
                vBox = loader.load();
                borderPane.setCenter(vBox);
            }
        }
    }

    @FXML
    void applyForTAAction(MouseEvent event) throws IOException, SQLException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("applyForTA.fxml"));
        vBox = loader.load();
        ApplyForTAController taStudentController = loader.getController();
        taStudentController.setup(mainId);
        borderPane.setCenter(vBox);
    }

    @FXML
    void chatAction(MouseEvent event) throws IOException, SQLException {
        vBox = FXMLLoader.load(getClass().getResource("chat.fxml"));
        borderPane.setCenter(vBox);




    }

    @FXML
    void logoutAction(MouseEvent event) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Login.class.getResource("login.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        Stage stage = (Stage) logoutHBox.getScene().getWindow();
        stage.setTitle("Admin");
        stage.setScene(scene);
        stage.show();
    }

}
