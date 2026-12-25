package tams.ui;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.stage.FileChooser;

import tams.mail.Email;
import tams.model.Account;
import tams.model.Faculty;
import tams.model.Role;
import tams.model.Student;
import tams.store.AccountStore;

// The admin creates student and faculty accounts here.
public class CreateAccountController implements Page {

    private static final int MAX_PHOTO_BYTES = 2 * 1024 * 1024;

    private final AccountStore accounts = new AccountStore();
    private byte[] photo;

    @FXML
    private RadioButton studentButton;

    @FXML
    private TextField idField;

    @FXML
    private TextField passwordField;

    @FXML
    private TextField nameField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField phoneField;

    @FXML
    private TextField departmentField;

    @FXML
    private Pane studentFields;

    @FXML
    private TextField trimesterField;

    @FXML
    private TextField creditsField;

    @FXML
    private TextField cgpaField;

    @FXML
    private Pane facultyFields;

    @FXML
    private TextField postField;

    @FXML
    private Label photoName;

    @FXML
    private Label message;

    @Override
    public void open(Account account) {
        showFields();
    }

    // Shows only the fields that belong to the chosen role.
    @FXML
    void showFields() {
        boolean isStudent = studentButton.isSelected();

        studentFields.setVisible(isStudent);
        studentFields.setManaged(isStudent);
        facultyFields.setVisible(!isStudent);
        facultyFields.setManaged(!isStudent);
    }

    @FXML
    void choosePhoto() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose a photo");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Photos", "*.jpg", "*.jpeg", "*.png"));
        File file = chooser.showOpenDialog(photoName.getScene().getWindow());

        if (file == null)
            return;

        if (file.length() > MAX_PHOTO_BYTES || new Image(file.toURI().toString()).isError()) {
            Message.error(message, "Choose a JPG or PNG photo that is smaller than 2 MB.");
            return;
        }

        try {
            photo = Files.readAllBytes(file.toPath());
            photoName.setText(file.getName());
        } catch (IOException e) {
            Message.error(message, "Could not read this photo.");
        }
    }

    @FXML
    void create() {
        try {
            Role role = studentButton.isSelected() ? Role.STUDENT : Role.FACULTY;
            Account account = new Account(
                    Input.text(idField, "ID", 20), role,
                    Input.text(nameField, "Name", 60),
                    Input.email(emailField),
                    Input.text(phoneField, "Phone number", 20), photo);
            String password = Input.newPassword(passwordField);
            String department = Input.text(departmentField, "Department", 40);

            if (accounts.find(account.id()) != null) {
                Message.error(message, "Someone already has the ID " + account.id() + ".");
                return;
            }

            if (role == Role.STUDENT)
                accounts.createStudent(new Student(account, department,
                        Input.number(trimesterField, "Trimester", 1, 30),
                        Input.number(creditsField, "Completed credits", 0, 250),
                        Input.cgpa(cgpaField), false), password);
            else
                accounts.createFaculty(new Faculty(account, department, Input.text(postField, "Post", 40)), password);

            clear();
            Message.success(message, role + " account " + account.id() + " created.");

            Dialogs.sendOrShow(new Email(account.email(), "Your new account",
                    "Your account is ready.\n\nID: " + account.id() + "\nPassword: " + password
                            + "\n\nPlease change your password after the first login."));
        } catch (IllegalArgumentException e) {
            Message.error(message, e.getMessage());
        } catch (SQLException e) {
            Message.error(message, e);
        }
    }

    private void clear() {
        for (TextField field : new TextField[]{idField, passwordField, nameField, emailField, phoneField,
                departmentField, trimesterField, creditsField, cgpaField, postField})
            field.clear();

        photo = null;
        photoName.setText("No photo (optional)");
    }
}
