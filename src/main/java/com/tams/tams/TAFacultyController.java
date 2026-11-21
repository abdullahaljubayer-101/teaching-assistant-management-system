package com.tams.tams;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.ResourceBundle;

public class TAFacultyController implements Initializable {

    @FXML
    private Button setTA;
    @FXML
    private ChoiceBox<String> selectSection;
    @FXML
    private ChoiceBox<String> taSection;
    @FXML
    private VBox vBox;
    private ArrayList<String> sections = new ArrayList<>();
    private ArrayList<String> students = new ArrayList<>();
    private Alert alert;
    private String query;
    private ResultSet resultSet;
    private String s;
    private String t;


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setup();
    }

    void selectSectionAction(ActionEvent event) {
        s = selectSection.getValue().substring(0, 8);
    }

    void taSectionAction(ActionEvent event) {
        t = taSection.getValue().substring(0, 9);
    }
    @FXML
    void setTAAction(ActionEvent event) throws SQLException {
        query = "UPDATE `student` SET `isTA`='1' WHERE id = '"+t+"'";
        DBConnection.updateDB(query);

        query = "UPDATE `classes` SET `isTASelected`='1',`idTA`='"+t+"' WHERE course = '"+s+"'";
        DBConnection.updateDB(query);

        alert = new Alert(Alert.AlertType.NONE);
        alert.setTitle("Successful!");
        alert.setContentText("TA selected successfully.");
        alert.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        alert.showAndWait();

        sections.removeAll(sections);
        students.removeAll(students);
        selectSection.getItems().clear();
        taSection.getItems().clear();
        setup();
    }

    void setup() {
        query = "SELECT course, section, isTASelected FROM `classes`";
        try {
            resultSet = DBConnection.readDB(query);
            while (resultSet.next()) {
                String course = resultSet.getString(1);
                String section = resultSet.getString(2);
                int isTASelected = resultSet.getInt(3);

                if (isTASelected == 0)
                    sections.add(course + " (" + section + ")");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        selectSection.getItems().addAll(sections);
        selectSection.setOnAction(this::selectSectionAction);

        query = "SELECT id, completedCredits, cgpa, isTA, wantTA FROM `student` ORDER BY cgpa DESC";
        try {
            resultSet = DBConnection.readDB(query);
            while (resultSet.next()) {
                String id = resultSet.getString(1);
                int completedCredits = resultSet.getInt(2);
                float cgpa = resultSet.getFloat(3);
                int isTA = resultSet.getInt(4);
                int wantTA = resultSet.getInt(5);

                if (cgpa >= 3.50 && completedCredits >= 80 && isTA == 0 &&  wantTA == 1)
                    students.add(id + " -- " + completedCredits + " -- " + cgpa);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        taSection.getItems().addAll(students);
        taSection.setOnAction(this::taSectionAction);
    }
}
