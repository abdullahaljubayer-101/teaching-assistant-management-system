package tams.ui;

import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import tams.model.Account;
import tams.store.AccountStore;

public class LoginController {

    private final AccountStore accounts = new AccountStore();

    @FXML
    private TextField idField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label message;

    @FXML
    void login() {
        String id = idField.getText().strip();

        try {
            if (!accounts.isPasswordRight(id, passwordField.getText())) {
                Message.error(message, "Wrong ID or password. Please try again.");
                passwordField.clear();
                return;
            }

            Account account = accounts.find(id);
            HomeController home = AppWindow.change(idField, "home.fxml");
            home.show(account);
        } catch (SQLException e) {
            Message.error(message, e);
        }
    }

    @FXML
    void forgotPassword() {
        AppWindow.change(idField, "reset.fxml");
    }

    @FXML
    void openAnotherWindow() {
        AppWindow.openAnother(idField.getScene().getWindow());
    }
}
