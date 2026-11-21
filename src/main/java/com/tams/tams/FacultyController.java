package com.tams.tams;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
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

public class FacultyController {

    @FXML
    private BorderPane borderPane;
    @FXML
    private HBox chatHBox;
    @FXML
    private Label chatLabel;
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
        FXMLLoader loader = new FXMLLoader(getClass().getResource("facultyProfile.fxml"));
        vBox = loader.load();
        FacultyProfileController facultyProfileController = loader.getController();
        facultyProfileController.setup(mainId);
        borderPane.setCenter(vBox);
    }

    @FXML
    void taAction(MouseEvent event) throws IOException, SQLException {
        String query = "SELECT `isAdministrator` FROM `faculty` WHERE id = '"+mainId+"'";
        ResultSet resultSet = DBConnection.readDB(query);

        if (resultSet.next()) {
            if (resultSet.getInt(1) == 1) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("taFaculty.fxml"));
                vBox = loader.load();
                borderPane.setCenter(vBox);
            } else {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("taFacultyNo.fxml"));
                vBox = loader.load();
                borderPane.setCenter(vBox);
            }
        }


    }

    @FXML
    void chatAction(MouseEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("client.fxml"));
        Parent root = loader.load();
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setTitle("Student");
        stage.setScene(scene);
        stage.show();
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
