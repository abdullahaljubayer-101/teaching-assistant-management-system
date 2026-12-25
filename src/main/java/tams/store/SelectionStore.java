package tams.store;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import tams.model.Student;

// Everything about choosing teaching assistants.
public class SelectionStore {

    public boolean isOpen() throws SQLException {
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement("SELECT is_open FROM ta_selection");
             ResultSet result = statement.executeQuery()) {
            return result.next() && result.getBoolean("is_open");
        }
    }

    // The ID of the faculty member who picks the TAs, or null.
    public String pickerId() throws SQLException {
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement("SELECT picker_id FROM ta_selection");
             ResultSet result = statement.executeQuery()) {
            return result.next() ? result.getString("picker_id") : null;
        }
    }

    public void open(String pickerId) throws SQLException {
        update(true, pickerId);
    }

    public void close() throws SQLException {
        update(false, null);
    }

    private void update(boolean isOpen, String pickerId) throws SQLException {
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE ta_selection SET is_open = ?, picker_id = ?")) {
            statement.setBoolean(1, isOpen);
            statement.setString(2, pickerId);
            statement.executeUpdate();
        }
    }

    public void apply(String studentId, boolean wantsToBeTA) throws SQLException {
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE students SET wants_ta = ? WHERE id = ?")) {
            statement.setBoolean(1, wantsToBeTA);
            statement.setString(2, studentId);
            statement.executeUpdate();
        }
    }

    // Students who applied, are good enough and are not a TA yet. The best CGPA comes first.
    public List<Student> candidates() throws SQLException {
        List<Student> students = new ArrayList<>();

        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT * FROM accounts JOIN students ON students.id = accounts.id "
                             + "WHERE wants_ta = TRUE AND students.id NOT IN "
                             + "(SELECT ta_id FROM sections WHERE ta_id IS NOT NULL) ORDER BY cgpa DESC");
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                Student student = AccountStore.readStudent(result);

                if (student.canBeTA())
                    students.add(student);
            }
        }

        return students;
    }

    // Gives false when someone else already picked a TA for this section.
    public boolean pick(int sectionId, String studentId) throws SQLException {
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE sections SET ta_id = ? WHERE id = ? AND ta_id IS NULL")) {
            statement.setString(1, studentId);
            statement.setInt(2, sectionId);

            return statement.executeUpdate() == 1;
        }
    }
}
