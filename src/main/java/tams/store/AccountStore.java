package tams.store;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import tams.model.Account;
import tams.model.Faculty;
import tams.model.Role;
import tams.model.Student;

public class AccountStore {

    // Gives null when no account has this ID.
    public Account find(String id) throws SQLException {
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM accounts WHERE id = ?")) {
            statement.setString(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? readAccount(result) : null;
            }
        }
    }

    public boolean isPasswordRight(String id, String password) throws SQLException {
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement("SELECT password FROM accounts WHERE id = ?")) {
            statement.setString(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next() && PasswordHash.matches(password, result.getString("password"));
            }
        }
    }

    public void changePassword(String id, String password) throws SQLException {
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE accounts SET password = ? WHERE id = ?")) {
            statement.setString(1, PasswordHash.create(password));
            statement.setString(2, id);
            statement.executeUpdate();
        }
    }

    public Student findStudent(String id) throws SQLException {
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT * FROM accounts JOIN students ON students.id = accounts.id WHERE accounts.id = ?")) {
            statement.setString(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? readStudent(result) : null;
            }
        }
    }

    public Faculty findFaculty(String id) throws SQLException {
        for (Faculty faculty : allFaculty())
            if (faculty.account().id().equals(id))
                return faculty;

        return null;
    }

    public List<Faculty> allFaculty() throws SQLException {
        List<Faculty> list = new ArrayList<>();

        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT * FROM accounts JOIN faculty ON faculty.id = accounts.id ORDER BY name");
             ResultSet result = statement.executeQuery()) {
            while (result.next())
                list.add(new Faculty(readAccount(result), result.getString("department"), result.getString("post")));
        }

        return list;
    }

    void createAdmin(Account account, String password) throws SQLException {
        try (Connection connection = Database.connect()) {
            addAccount(connection, account, password);
        }
    }

    public void createStudent(Student student, String password) throws SQLException {
        try (Connection connection = Database.connect()) {
            // Either both rows are saved or none of them.
            connection.setAutoCommit(false);
            addAccount(connection, student.account(), password);

            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO students (id, department, trimester, completed_credits, cgpa, wants_ta) "
                            + "VALUES (?, ?, ?, ?, ?, ?)")) {
                statement.setString(1, student.account().id());
                statement.setString(2, student.department());
                statement.setInt(3, student.trimester());
                statement.setInt(4, student.completedCredits());
                statement.setBigDecimal(5, student.cgpa());
                statement.setBoolean(6, student.wantsToBeTA());
                statement.executeUpdate();
            }

            connection.commit();
        }
    }

    public void createFaculty(Faculty faculty, String password) throws SQLException {
        try (Connection connection = Database.connect()) {
            connection.setAutoCommit(false);
            addAccount(connection, faculty.account(), password);

            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO faculty (id, department, post) VALUES (?, ?, ?)")) {
                statement.setString(1, faculty.account().id());
                statement.setString(2, faculty.department());
                statement.setString(3, faculty.post());
                statement.executeUpdate();
            }

            connection.commit();
        }
    }

    private void addAccount(Connection connection, Account account, String password) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO accounts (id, role, name, email, phone, password, photo) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
            statement.setString(1, account.id());
            statement.setString(2, account.role().name());
            statement.setString(3, account.name());
            statement.setString(4, account.email());
            statement.setString(5, account.phone());
            statement.setString(6, PasswordHash.create(password));
            statement.setBytes(7, account.photo());
            statement.executeUpdate();
        }
    }

    private static Account readAccount(ResultSet result) throws SQLException {
        return new Account(result.getString("id"), Role.valueOf(result.getString("role")), result.getString("name"),
                result.getString("email"), result.getString("phone"), result.getBytes("photo"));
    }

    static Student readStudent(ResultSet result) throws SQLException {
        return new Student(readAccount(result), result.getString("department"), result.getInt("trimester"),
                result.getInt("completed_credits"), result.getBigDecimal("cgpa"), result.getBoolean("wants_ta"));
    }
}
