package tams.ui;

import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

import tams.model.Account;
import tams.model.Faculty;
import tams.store.AccountStore;
import tams.store.SelectionStore;

// The admin chooses one faculty member and opens or closes the TA selection.
public class AdminSelectionController implements Page {

    private final AccountStore accounts = new AccountStore();
    private final SelectionStore selection = new SelectionStore();

    @FXML
    private Label status;

    @FXML
    private ComboBox<Faculty> facultyBox;

    @FXML
    private Button openButton;

    @FXML
    private Button closeButton;

    @FXML
    private Label message;

    @Override
    public void open(Account account) throws SQLException {
        facultyBox.getItems().setAll(accounts.allFaculty());
        showStatus();
    }

    private void showStatus() throws SQLException {
        boolean isOpen = selection.isOpen();
        String pickerId = selection.pickerId();

        if (isOpen && pickerId != null) {
            Faculty picker = accounts.findFaculty(pickerId);
            Message.success(status, "Open. " + picker.account().name() + " is picking the TAs.");
        } else {
            Message.error(status, "Closed. Nobody can pick a TA now.");
        }

        facultyBox.setDisable(isOpen);
        openButton.setDisable(isOpen);
        closeButton.setDisable(!isOpen);
    }

    @FXML
    void openSelection() {
        Faculty faculty = facultyBox.getValue();

        if (faculty == null) {
            Message.error(message, "Choose a faculty member first.");
            return;
        }

        try {
            selection.open(faculty.account().id());
            showStatus();
            Message.success(message, faculty.account().name() + " can pick TAs now.");
        } catch (SQLException e) {
            Message.error(message, e);
        }
    }

    @FXML
    void closeSelection() {
        try {
            selection.close();
            showStatus();
            Message.success(message, "TA selection is closed.");
        } catch (SQLException e) {
            Message.error(message, e);
        }
    }
}
