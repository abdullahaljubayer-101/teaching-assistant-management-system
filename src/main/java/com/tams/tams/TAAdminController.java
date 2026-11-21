package com.tams.tams;

import com.jfoenix.controls.JFXToggleButton;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class TAAdminController implements Initializable {

    @FXML
    private Button addAdministrator;
    @FXML
    private TextField idOfAdministrator;
    @FXML
    private JFXToggleButton taTime;
    @FXML
    private VBox vBox;
    private String query;
    private ResultSet resultSet;
    private Alert alert;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        query = "SELECT `taTime` FROM `admin` WHERE 1";
        try {
            resultSet = DBConnection.readDB(query);
            if (resultSet.next()) {
                int t = resultSet.getInt(1);
                if (t == 1) {
                    taTime.setSelected(true);
                    taTime.setText("ON");
                    addAdministrator.setDisable(true);
                } else {
                    taTime.setSelected(false);
                    taTime.setText("OFF");
                    addAdministrator.setDisable(false);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    void addAdministratorAction(ActionEvent event) throws SQLException {
        String id = idOfAdministrator.getText();
        query = "SELECT * FROM `faculty` WHERE id = '"+id+"'";
        resultSet = DBConnection.readDB(query);

        int rowCount = 0;
        while (resultSet.next())
            rowCount++;

        if (rowCount == 1) {
            query = "UPDATE `faculty` SET `isAdministrator`='1' WHERE id = '"+id+"'";
            DBConnection.updateDB(query);

            alert = new Alert(Alert.AlertType.NONE);
            alert.setTitle("Successful");
            alert.setContentText("Administrator selected successfully.");
            alert.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
            alert.showAndWait();

            addAdministrator.setDisable(true);
        } else {
            alert = new Alert(Alert.AlertType.NONE);
            alert.setTitle("Warning!");
            alert.setContentText("Faculty does not found! Try Again.");
            alert.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
            alert.showAndWait();
        }

        idOfAdministrator.clear();
    }

    @FXML
    void taTimeAction(ActionEvent event) throws SQLException {
        if (taTime.isSelected()) {
            taTime.setText("ON");
            addAdministrator.setDisable(true);

            query = "UPDATE `admin` SET `taTime`='1' WHERE 1";
            DBConnection.updateDB(query);
        } else {
            taTime.setText("OFF");
            addAdministrator.setDisable(false);

            query = "UPDATE `admin` SET `taTime`='0' WHERE 1";
            DBConnection.updateDB(query);

            query = "SELECT id FROM faculty WHERE isAdministrator = '1'";
            resultSet = DBConnection.readDB(query);
            if (resultSet.next()) {
                String id = resultSet.getString(1);
                query = "UPDATE `faculty` SET `isAdministrator`='0' WHERE id = '"+id+"'";
                DBConnection.updateDB(query);
            }
        }
    }
}
