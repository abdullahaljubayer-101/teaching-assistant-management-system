package tams.model;

public enum Role {
    ADMIN("Admin"),
    FACULTY("Faculty"),
    STUDENT("Student");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
