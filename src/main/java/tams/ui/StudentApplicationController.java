package tams.ui;

import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import tams.model.Account;
import tams.model.Section;
import tams.model.Student;
import tams.store.AccountStore;
import tams.store.SectionStore;
import tams.store.SelectionStore;

// A student applies here and later sees the section they got.
public class StudentApplicationController implements Page {

    private final AccountStore accounts = new AccountStore();
    private final SectionStore sections = new SectionStore();
    private final SelectionStore selection = new SelectionStore();
    private Student student;

    @FXML
    private Label rule;

    @FXML
    private Label result;

    @FXML
    private Label status;

    @FXML
    private Button button;

    @FXML
    private Label message;

    @Override
    public void open(Account account) throws SQLException {
        rule.setText("You need a CGPA of " + Student.MIN_CGPA + " and " + Student.MIN_CREDITS + " completed credits.");
        show(account.id());
    }

    private void show(String id) throws SQLException {
        student = accounts.findStudent(id);
        Section section = sections.findByTA(id);

        result.setText("You have a CGPA of " + student.cgpa() + " and " + student.completedCredits() + " credits.");
        button.setText(student.wantsToBeTA() ? "Withdraw application" : "Apply");
        button.setDisable(section != null || !student.canBeTA() && !student.wantsToBeTA());

        if (section != null)
            Message.success(status, "You are the TA of " + section + ". Class time: " + section.time() + ".");
        else if (!student.canBeTA())
            Message.error(status, "You can't apply yet.");
        else if (student.wantsToBeTA())
            Message.success(status, "You applied. You will see your section here when you are picked.");
        else
            Message.success(status, "You can apply.");
    }

    @FXML
    void applyOrWithdraw() {
        String id = student.account().id();

        try {
            // A faculty member may have picked this student while the page was open.
            if (sections.findByTA(id) == null) {
                selection.apply(id, !student.wantsToBeTA());
                Message.success(message, student.wantsToBeTA() ? "Application withdrawn." : "Application sent.");
            }

            show(id);
        } catch (SQLException e) {
            Message.error(message, e);
        }
    }
}
