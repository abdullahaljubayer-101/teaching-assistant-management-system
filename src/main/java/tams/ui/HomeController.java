package tams.ui;

import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import tams.model.Account;

// The menu on the left. Every role sees its own pages.
public class HomeController {

    private final ToggleGroup menuGroup = new ToggleGroup();
    private Account account;
    private Page page;

    @FXML
    private BorderPane root;

    @FXML
    private VBox menu;

    @FXML
    private Label nameLabel;

    @FXML
    private Label roleLabel;

    void show(Account account) {
        this.account = account;
        nameLabel.setText(account.name());
        roleLabel.setText(account.role().toString());

        switch (account.role()) {
            case ADMIN -> {
                addPage("TA selection", "admin-selection.fxml");
                addPage("Sections", "sections.fxml");
                addPage("Create account", "create-account.fxml");
                addPage("Chat", "chat.fxml");
            }
            case FACULTY -> {
                addPage("Pick a TA", "faculty-selection.fxml");
                addPage("Chat", "chat.fxml");
            }
            case STUDENT -> addPage("Apply for TA", "student-application.fxml");
        }

        addPage("Profile", "profile.fxml");

        root.getScene().getWindow().setOnHidden(e -> closePage());
        ((ToggleButton) menu.getChildren().get(0)).fire();
    }

    private void addPage(String name, String file) {
        ToggleButton button = new ToggleButton(name);
        button.setToggleGroup(menuGroup);
        button.setMaxWidth(Double.MAX_VALUE);
        button.getStyleClass().add("page-button");

        button.setOnAction(e -> {
            // Clicking the open page again should keep it selected.
            button.setSelected(true);
            openPage(file);
        });

        menu.getChildren().add(button);
    }

    private void openPage(String file) {
        closePage();

        AppWindow.Screen<Page> screen = AppWindow.load(file);
        root.setCenter(screen.root());
        page = screen.controller();

        try {
            page.open(account);
        } catch (SQLException e) {
            Label error = new Label();
            Message.error(error, e);
            root.setCenter(error);
        }
    }

    private void closePage() {
        if (page != null)
            page.close();

        page = null;
    }

    @FXML
    void logout() {
        closePage();
        AppWindow.change(root, AppWindow.LOGIN);
    }
}
