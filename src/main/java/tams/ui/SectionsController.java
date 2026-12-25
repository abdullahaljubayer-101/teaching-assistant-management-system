package tams.ui;

import java.sql.SQLException;
import java.util.function.Function;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import tams.model.Account;
import tams.model.Section;
import tams.store.SectionStore;

// The admin sees all sections with their TAs, and adds new ones.
public class SectionsController implements Page {

    private final SectionStore sections = new SectionStore();

    @FXML
    private TableView<Section> table;

    @FXML
    private TextField courseField;

    @FXML
    private TextField titleField;

    @FXML
    private TextField nameField;

    @FXML
    private TextField timeField;

    @FXML
    private TextField studentCountField;

    @FXML
    private Label message;

    @Override
    public void open(Account account) throws SQLException {
        addColumn("Course", 90, Section::course);
        addColumn("Title", 170, Section::title);
        addColumn("Section", 65, Section::name);
        addColumn("Time", 150, Section::time);
        addColumn("Students", 75, section -> String.valueOf(section.studentCount()));
        addColumn("TA", 130, section -> section.taName() == null ? "Not picked" : section.taName());

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.getItems().setAll(sections.all());
    }

    private void addColumn(String name, double width, Function<Section, String> value) {
        TableColumn<Section, String> column = new TableColumn<>(name);
        column.setCellValueFactory(cell -> new SimpleStringProperty(value.apply(cell.getValue())));
        column.setPrefWidth(width);
        column.setReorderable(false);
        table.getColumns().add(column);
    }

    @FXML
    void add() {
        try {
            Section section = new Section(0,
                    Input.text(courseField, "Course", 20),
                    Input.text(titleField, "Title", 80),
                    Input.text(nameField, "Section", 10),
                    Input.text(timeField, "Time", 60),
                    Input.number(studentCountField, "Students", 1, 500), null);

            if (!sections.add(section)) {
                Message.error(message, section.course() + " already has a section " + section.name() + ".");
                return;
            }

            table.getItems().setAll(sections.all());

            for (TextField field : new TextField[]{courseField, titleField, nameField, timeField, studentCountField})
                field.clear();

            Message.success(message, section.course() + " (" + section.name() + ") added.");
        } catch (IllegalArgumentException e) {
            Message.error(message, e.getMessage());
        } catch (SQLException e) {
            Message.error(message, e);
        }
    }
}
