package tams;

import java.sql.SQLException;

import javafx.application.Application;
import javafx.stage.Stage;

import tams.store.Database;
import tams.ui.AppWindow;
import tams.ui.Dialogs;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        try {
            Database.prepare();
            AppWindow.open(stage);
        } catch (SQLException e) {
            Dialogs.show("Could not open the database", e.getMessage()
                    + "\n\nIf you use MySQL, check that it is running and that the values in .env are right.");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
