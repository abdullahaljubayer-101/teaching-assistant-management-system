package tams.ui;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import tams.chat.Chat;
import tams.model.Account;
import tams.model.Role;

public class ChatController implements Page, Chat.Listener {

    private Chat chat;
    private String waitingText;

    @FXML
    private Label status;

    @FXML
    private ScrollPane scrollPane;

    @FXML
    private VBox messages;

    @FXML
    private TextField field;

    @Override
    public void open(Account account) {
        boolean isAdmin = account.role() == Role.ADMIN;

        waitingText = isAdmin ? "Waiting for a faculty member to open the chat."
                : "Waiting for the admin to open the chat.";
        status.setText(waitingText);

        // Always show the newest message.
        messages.heightProperty().addListener((property, oldHeight, newHeight) -> scrollPane.setVvalue(1));

        chat = new Chat(isAdmin, account.name(), this);
        chat.start();
    }

    @Override
    public void close() {
        chat.close();
    }

    @FXML
    void send() {
        String text = field.getText().strip();

        if (!text.isEmpty() && chat.send(text)) {
            addMessage(text, "mine", Pos.CENTER_RIGHT);
            field.clear();
        }
    }

    @Override
    public void onConnected(String otherName) {
        Platform.runLater(() -> {
            Message.success(status, "Connected to " + otherName + ".");
            field.setDisable(false);
            field.requestFocus();
        });
    }

    @Override
    public void onDisconnected() {
        Platform.runLater(() -> {
            Message.error(status, "The other person left. " + waitingText);
            field.setDisable(true);
        });
    }

    @Override
    public void onMessage(String text) {
        Platform.runLater(() -> addMessage(text, "theirs", Pos.CENTER_LEFT));
    }

    private void addMessage(String text, String style, Pos side) {
        Label bubble = new Label(text);
        bubble.setWrapText(true);
        bubble.setMaxWidth(420);
        bubble.getStyleClass().addAll("bubble", style);

        HBox row = new HBox(bubble);
        row.setAlignment(side);
        messages.getChildren().add(row);
    }
}
