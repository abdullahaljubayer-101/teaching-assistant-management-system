package tams.model;

// One section of a course. The TA name is null until a TA is picked.
public record Section(int id, String course, String title, String name, String time, int studentCount, String taName) {

    @Override
    public String toString() {
        return course + " (" + name + "), " + title;
    }
}
