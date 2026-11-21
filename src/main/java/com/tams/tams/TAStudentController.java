package com.tams.tams;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.sql.ResultSet;
import java.sql.SQLException;

public class TAStudentController {

    @FXML
    private Label routine;
    @FXML
    private VBox vBox;

    public void setup (String id) throws SQLException {
        String query = "SELECT `course`, `section`, `time` FROM `classes` WHERE idTA = '"+id+"'";
        ResultSet resultSet = DBConnection.readDB(query);

        if (resultSet.next()) {
            routine.setText(resultSet.getString(1) + " | " +
                    resultSet.getString(2) + " | " +
                    resultSet.getString(3));
        }
    }

}
