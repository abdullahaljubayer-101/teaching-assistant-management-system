package tams.ui;

import java.security.SecureRandom;
import java.sql.SQLException;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import tams.mail.Email;
import tams.model.Account;
import tams.store.AccountStore;

// Forgot password: type the ID, get a code by email, then set a new password.
public class ResetController {

    private static final int CODE_SECONDS = 5 * 60;
    private static final int MAX_TRIES = 5;

    private final AccountStore accounts = new AccountStore();
    private final Timeline timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> countDown()));

    private Account account;
    private String code;
    private int secondsLeft;
    private int triesLeft;

    @FXML
    private VBox idStep;

    @FXML
    private VBox codeStep;

    @FXML
    private TextField idField;

    @FXML
    private TextField codeField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label time;

    @FXML
    private Label message;

    @FXML
    void sendCode() {
        try {
            account = accounts.find(idField.getText().strip());
        } catch (SQLException e) {
            Message.error(message, e);
            return;
        }

        if (account == null) {
            Message.error(message, "No account has this ID.");
            return;
        }

        code = String.format("%06d", new SecureRandom().nextInt(1_000_000));
        secondsLeft = CODE_SECONDS;
        triesLeft = MAX_TRIES;

        showStep(codeStep);
        Message.success(message, "We sent a code to your email.");
        timer.setCycleCount(Animation.INDEFINITE);
        timer.playFromStart();
        showTime();

        Dialogs.sendOrShow(new Email(account.email(), "Your password reset code",
                "Your code is " + code + ". It works for 5 minutes."));
    }

    @FXML
    void changePassword() {
        if (!codeField.getText().strip().equals(code)) {
            triesLeft--;

            if (triesLeft == 0)
                startAgain("Too many wrong codes. Please ask for a new one.");
            else
                Message.error(message, "This code is not right. Please check your email.");

            return;
        }

        try {
            accounts.changePassword(account.id(), Input.newPassword(passwordField));
            timer.stop();

            Dialogs.sendOrShow(new Email(account.email(), "Your password was changed",
                    "The password of your account was changed. If this was not you, contact the admin."));
            goBack();
        } catch (IllegalArgumentException e) {
            Message.error(message, e.getMessage());
        } catch (SQLException e) {
            Message.error(message, e);
        }
    }

    private void countDown() {
        secondsLeft--;
        showTime();

        if (secondsLeft == 0)
            startAgain("The code is too old. Please ask for a new one.");
    }

    private void showTime() {
        time.setText(String.format("The code works for %d:%02d more", secondsLeft / 60, secondsLeft % 60));
    }

    private void startAgain(String reason) {
        timer.stop();
        code = null;
        codeField.clear();
        passwordField.clear();
        showStep(idStep);
        Message.error(message, reason);
    }

    private void showStep(VBox step) {
        for (VBox box : new VBox[]{idStep, codeStep}) {
            box.setVisible(box == step);
            box.setManaged(box == step);
        }
    }

    @FXML
    void goBack() {
        timer.stop();
        AppWindow.change(message, AppWindow.LOGIN);
    }
}
