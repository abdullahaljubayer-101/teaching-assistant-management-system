package tams.ui;

import java.io.ByteArrayInputStream;
import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;

import tams.mail.Email;
import tams.model.Account;
import tams.model.Faculty;
import tams.model.Student;
import tams.store.AccountStore;

public class ProfileController implements Page {

    private final AccountStore accounts = new AccountStore();
    private Account account;

    @FXML
    private ImageView photo;

    @FXML
    private GridPane details;

    @FXML
    private PasswordField oldPasswordField;

    @FXML
    private PasswordField newPasswordField;

    @FXML
    private PasswordField repeatPasswordField;

    @FXML
    private Label message;

    @Override
    public void open(Account account) throws SQLException {
        this.account = account;

        addDetail("ID", account.id());
        addDetail("Name", account.name());
        addDetail("Email", account.email());
        addDetail("Phone", account.phone());

        switch (account.role()) {
            case STUDENT -> {
                Student student = accounts.findStudent(account.id());
                addDetail("Department", student.department());
                addDetail("Trimester", String.valueOf(student.trimester()));
                addDetail("Completed credits", String.valueOf(student.completedCredits()));
                addDetail("CGPA", student.cgpa().toString());
            }
            case FACULTY -> {
                Faculty faculty = accounts.findFaculty(account.id());
                addDetail("Department", faculty.department());
                addDetail("Post", faculty.post());
            }
            case ADMIN -> {
            }
        }

        if (account.photo() != null)
            photo.setImage(new Image(new ByteArrayInputStream(account.photo())));

        photo.setManaged(account.photo() != null);
    }

    private void addDetail(String name, String value) {
        Label nameLabel = new Label(name);
        nameLabel.getStyleClass().add("hint");
        details.addRow(details.getRowCount(), nameLabel, new Label(value));
    }

    @FXML
    void changePassword() {
        try {
            String password = Input.newPassword(newPasswordField);

            if (!password.equals(repeatPasswordField.getText())) {
                Message.error(message, "The two new passwords are not the same.");
                return;
            }

            if (!accounts.isPasswordRight(account.id(), oldPasswordField.getText())) {
                Message.error(message, "The old password is wrong.");
                return;
            }

            accounts.changePassword(account.id(), password);

            oldPasswordField.clear();
            newPasswordField.clear();
            repeatPasswordField.clear();
            Message.success(message, "Password changed.");

            Dialogs.sendOrShow(new Email(account.email(), "Your password was changed",
                    "The password of your account was changed. If this was not you, contact the admin."));
        } catch (IllegalArgumentException e) {
            Message.error(message, e.getMessage());
        } catch (SQLException e) {
            Message.error(message, e);
        }
    }
}
