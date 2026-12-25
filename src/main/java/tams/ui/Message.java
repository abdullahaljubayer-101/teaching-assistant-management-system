package tams.ui;

import java.sql.SQLException;

import javafx.scene.control.Label;

// Shows the result of the last action in green or red.
class Message {

    static void success(Label label, String text) {
        show(label, text, "success");
    }

    static void error(Label label, String text) {
        show(label, text, "error");
    }

    static void error(Label label, SQLException e) {
        e.printStackTrace();
        show(label, "Could not reach the database. Please try again.", "error");
    }

    private static void show(Label label, String text, String style) {
        label.getStyleClass().removeAll("success", "error");
        label.getStyleClass().add(style);
        label.setText(text);
    }
}
