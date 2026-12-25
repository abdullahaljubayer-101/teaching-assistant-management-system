package tams.ui;

import java.io.IOException;
import java.io.UncheckedIOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Window;

// Opens windows and changes the screen inside a window.
public class AppWindow {

    static final String LOGIN = "login.fxml";

    // A loaded screen and the class that controls it.
    record Screen<T>(Parent root, T controller) {
    }

    public static void open(Stage stage) {
        Scene scene = new Scene(load(LOGIN).root(), 960, 640);

        stage.setTitle("Teaching Assistant Management System");
        stage.setMinWidth(820);
        stage.setMinHeight(580);
        stage.setScene(scene);
        stage.show();
    }

    // A little lower and to the right, so it doesn't hide the first window.
    static void openAnother(Window first) {
        Stage stage = new Stage();
        stage.setX(first.getX() + 40);
        stage.setY(first.getY() + 40);
        open(stage);
    }

    static <T> Screen<T> load(String file) {
        try {
            FXMLLoader loader = new FXMLLoader(AppWindow.class.getResource("/tams/" + file));
            Parent root = loader.load();

            return new Screen<>(root, loader.getController());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // Replaces the whole screen that the given node is on.
    static <T> T change(Node node, String file) {
        Screen<T> screen = load(file);
        node.getScene().setRoot(screen.root());

        return screen.controller();
    }
}
