package tams.store;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import tams.model.Account;
import tams.model.Faculty;
import tams.model.Role;
import tams.model.Section;
import tams.model.Student;

// Made-up people and sections, so there is something to see on the first start.
class SampleData {

    private static final String PASSWORD = "1234";

    static void add() throws SQLException {
        AccountStore accounts = new AccountStore();
        accounts.createAdmin(account("admin", Role.ADMIN, "Ayesha Karim", "01000000001"), PASSWORD);

        accounts.createFaculty(new Faculty(account("faculty1", Role.FACULTY, "Farhana Rahman", "01000000002"),
                "CSE", "Lecturer"), PASSWORD);
        accounts.createFaculty(new Faculty(account("faculty2", Role.FACULTY, "Tanvir Ahmed", "01000000003"),
                "EEE", "Assistant Professor"), PASSWORD);

        addStudent(accounts, "student1", "Nusrat Jahan", "01000000004", 9, 96, "3.82", true);
        addStudent(accounts, "student2", "Karim Hossain", "01000000005", 8, 88, "3.64", true);
        addStudent(accounts, "student3", "Sadia Islam", "01000000006", 10, 102, "3.91", false);
        addStudent(accounts, "student4", "Rafi Chowdhury", "01000000007", 5, 54, "3.12", false);

        SectionStore sections = new SectionStore();
        sections.add(new Section(0, "CSE 1111", "Structured Programming", "A", "Sat, Tue 08:30 AM", 40, null));
        sections.add(new Section(0, "CSE 1111", "Structured Programming", "B", "Sat, Tue 11:10 AM", 38, null));
        sections.add(new Section(0, "CSE 2215", "Data Structures", "A", "Sun, Wed 09:50 AM", 35, null));

        try (Connection connection = Database.connect(); Statement statement = connection.createStatement()) {
            statement.execute("INSERT INTO ta_selection (id, is_open, picker_id) VALUES (1, TRUE, 'faculty1')");
        }
    }

    private static Account account(String id, Role role, String name, String phone) {
        return new Account(id, role, name, id + "@example.com", phone, null);
    }

    private static void addStudent(AccountStore accounts, String id, String name, String phone, int trimester,
                                   int credits, String cgpa, boolean wantsToBeTA) throws SQLException {
        accounts.createStudent(new Student(account(id, Role.STUDENT, name, phone), "CSE", trimester, credits,
                new BigDecimal(cgpa), wantsToBeTA), PASSWORD);
    }
}
