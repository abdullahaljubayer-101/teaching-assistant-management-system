package com.tams.tams;

import com.jfoenix.controls.JFXToggleButton;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.layout.VBox;

import java.sql.ResultSet;
import java.sql.SQLException;

public class ApplyForTAController {

    @FXML
    private JFXToggleButton ta;
    @FXML
    private VBox vBox;
    private String query;
    private ResultSet resultSet;
    private String mainID;

    public void setup(String id) throws SQLException {
        this.mainID = id;

        query = "SELECT `wantTA` FROM `student` WHERE id = '"+mainID+"'";
        resultSet = DBConnection.readDB(query);

        if (resultSet.next()) {
            if (resultSet.getInt(1) == 0) {
                ta.setSelected(false);
                ta.setText("NO");
            } else {
                ta.setSelected(true);
                ta.setText("TES");
            }
        }
    }

    @FXML
    void taAction(ActionEvent event) throws SQLException {
        if (ta.isSelected()) {
            query = "UPDATE `student` SET `wantTA`='1' WHERE id = '"+mainID+"'";
            DBConnection.updateDB(query);
            ta.setSelected(true);
            ta.setText("TES");
        } else {
            query = "UPDATE `student` SET `wantTA`='0' WHERE id = '"+mainID+"'";
            DBConnection.updateDB(query);
            ta.setSelected(false);
            ta.setText("NO");
        }
    }
}
