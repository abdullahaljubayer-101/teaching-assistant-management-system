package tams.ui;

import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

import tams.model.Account;
import tams.model.Section;
import tams.model.Student;
import tams.store.SectionStore;
import tams.store.SelectionStore;

// The chosen faculty member picks a TA for every section.
public class FacultySelectionController implements Page {

    private final SelectionStore selection = new SelectionStore();
    private final SectionStore sections = new SectionStore();
    private Account account;

    @FXML
    private Label status;

    @FXML
    private ComboBox<Section> sectionBox;

    @FXML
    private ComboBox<Student> studentBox;

    @FXML
    private Button pickButton;

    @FXML
    private Label message;

    @Override
    public void open(Account account) throws SQLException {
        this.account = account;
        showChoices();
    }

    private boolean canPick() throws SQLException {
        return selection.isOpen() && account.id().equals(selection.pickerId());
    }

    private void showChoices() throws SQLException {
        boolean canPick = canPick();

        sectionBox.getItems().setAll(sections.all().stream().filter(section -> section.taName() == null).toList());
        studentBox.getItems().setAll(selection.candidates());

        if (!canPick)
            Message.error(status, "You can't pick a TA now. The admin has to open the selection for you.");
        else if (sectionBox.getItems().isEmpty())
            Message.success(status, "Every section has a TA.");
        else if (studentBox.getItems().isEmpty())
            Message.error(status, "No more students to pick from.");
        else
            Message.success(status, "TA selection is open. " + sectionBox.getItems().size() + " sections need a TA.");

        boolean hasChoices = canPick && !sectionBox.getItems().isEmpty() && !studentBox.getItems().isEmpty();
        sectionBox.setDisable(!hasChoices);
        studentBox.setDisable(!hasChoices);
        pickButton.setDisable(!hasChoices);
    }

    @FXML
    void pick() {
        Section section = sectionBox.getValue();
        Student student = studentBox.getValue();

        if (section == null || student == null) {
            Message.error(message, "Choose a section and a student first.");
            return;
        }

        try {
            // The admin may have closed the selection while this page was open.
            if (!canPick())
                Message.error(message, "The admin closed the selection.");
            else if (selection.pick(section.id(), student.account().id()))
                Message.success(message, student.account().name() + " is now the TA of "
                        + section.course() + " (" + section.name() + ").");
            else
                Message.error(message, "This section already has a TA.");

            showChoices();
        } catch (SQLException e) {
            Message.error(message, e);
        }
    }
}
