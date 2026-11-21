package com.tams.tams;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginController {
    @FXML
    private Button login;
    @FXML
    private PasswordField password;
    @FXML
    private Button reset;
    @FXML
    private TextField id;
    @FXML
    private AnchorPane anchorPane;
    private Alert alert;
    private Stage stage;
    private Scene scene;
    private Parent root;
    private ResultSet resultSetForAdmin;
    private ResultSet resultSetForFaculty;
    private ResultSet resultSetForStudent;

    @FXML
    void loginAction(ActionEvent event) throws SQLException, IOException {
        String id = this.id.getText();
        String password = this.password.getText();
        String queryForAdmin = "SELECT id, password FROM admin WHERE id = '" + id + "' && password = '" + password + "'";
        String queryForFaculty = "SELECT id, password FROM faculty WHERE id = '" + id + "' && password = '" + password + "'";
        String queryForStudent = "SELECT id, password FROM student WHERE id = '" + id + "' && password = '" + password + "'";

        resultSetForAdmin = DBConnection.readDB(queryForAdmin);
        resultSetForFaculty = DBConnection.readDB(queryForFaculty);
        resultSetForStudent = DBConnection.readDB(queryForStudent);

        int numberOfRowForAdmin = 0;
        int numberOfRowForFaculty = 0;
        int numberOfRowForStudent = 0;

        while (resultSetForAdmin.next())
            numberOfRowForAdmin++;
        while (resultSetForFaculty.next())
            numberOfRowForFaculty++;
        while (resultSetForStudent.next())
            numberOfRowForStudent++;

        if (numberOfRowForAdmin == 1) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("admin.fxml"));
            root = loader.load();
            AdminController adminController = loader.getController();
            adminController.setId(id);
            stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            scene = new Scene(root);
            stage.setTitle("Admin");
            stage.setScene(scene);
            stage.show();
        } else if (numberOfRowForFaculty == 1) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("faculty.fxml"));
            root = loader.load();
            FacultyController facultyController = loader.getController();
            facultyController.setId(id);
            stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            scene = new Scene(root);
            stage.setTitle("Faculty");
            stage.setScene(scene);
            stage.show();
        } else if (numberOfRowForStudent == 1) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("student.fxml"));
            root = loader.load();
            StudentController studentController = loader.getController();
            studentController.setId(id);
            stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            scene = new Scene(root);
            stage.setTitle("Student");
            stage.setScene(scene);
            stage.show();
        } else {
            alert = new Alert(Alert.AlertType.NONE);
            alert.setTitle("Login Unsuccessful!");
            alert.setContentText("Invalid Id/username or password! Try Again.");
            alert.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
            alert.showAndWait();
        }

        this.id.clear();
        this.password.clear();
    }

    @FXML
    void resetAction(ActionEvent event) throws IOException {
        HBox hBox = FXMLLoader.load(getClass().getResource("reset.fxml"));
        AnchorPane.setTopAnchor(hBox, 0.0);
        AnchorPane.setRightAnchor(hBox, 0.0);
        AnchorPane.setLeftAnchor(hBox, 0.0);
        AnchorPane.setBottomAnchor(hBox, 0.0);
        anchorPane.getChildren().add(hBox);
    }

}
