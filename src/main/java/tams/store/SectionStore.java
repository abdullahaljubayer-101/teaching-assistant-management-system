package tams.store;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import tams.model.Section;

public class SectionStore {

    private static final String SELECT = "SELECT sections.*, accounts.name AS ta_name FROM sections "
            + "LEFT JOIN accounts ON accounts.id = sections.ta_id ";

    public List<Section> all() throws SQLException {
        List<Section> sections = new ArrayList<>();

        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(SELECT + "ORDER BY course, sections.name");
             ResultSet result = statement.executeQuery()) {
            while (result.next())
                sections.add(read(result));
        }

        return sections;
    }

    // The section a student is the TA of, or null.
    public Section findByTA(String studentId) throws SQLException {
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(SELECT + "WHERE ta_id = ?")) {
            statement.setString(1, studentId);

            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? read(result) : null;
            }
        }
    }

    // Gives false when the course already has a section with this name.
    public boolean add(Section section) throws SQLException {
        for (Section saved : all())
            if (saved.course().equalsIgnoreCase(section.course()) && saved.name().equalsIgnoreCase(section.name()))
                return false;

        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO sections (course, title, name, class_time, student_count) VALUES (?, ?, ?, ?, ?)")) {
            statement.setString(1, section.course());
            statement.setString(2, section.title());
            statement.setString(3, section.name());
            statement.setString(4, section.time());
            statement.setInt(5, section.studentCount());
            statement.executeUpdate();
        }

        return true;
    }

    private static Section read(ResultSet result) throws SQLException {
        return new Section(result.getInt("id"), result.getString("course"), result.getString("title"),
                result.getString("name"), result.getString("class_time"), result.getInt("student_count"),
                result.getString("ta_name"));
    }
}
