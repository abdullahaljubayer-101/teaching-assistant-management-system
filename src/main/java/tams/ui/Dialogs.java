package tams.ui;

import jakarta.mail.MessagingException;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import tams.mail.Email;
import tams.mail.EmailSender;

public class Dialogs {

    public static void show(String title, String text) {
        Alert alert = new Alert(Alert.AlertType.NONE, text, ButtonType.CLOSE);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.getDialogPane().setMinWidth(440);
        alert.showAndWait();
    }

    // Sends an email in the background, or shows it when it can't be sent to a real inbox.
    static void sendOrShow(Email email) {
        if (!EmailSender.canSendTo(email.to())) {
            show("Email preview", "This would be sent to " + email.to() + ":\n\n"
                    + email.subject() + "\n\n" + email.text());
            return;
        }

        Thread thread = new Thread(() -> {
            try {
                EmailSender.send(email);
            } catch (MessagingException e) {
                Platform.runLater(() -> show("Email not sent", "Could not send an email to " + email.to() + "."));
            }
        }, "email");
        thread.start();
    }
}
