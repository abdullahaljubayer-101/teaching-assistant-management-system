module tams {
    requires jakarta.mail;
    requires java.sql;
    requires javafx.controls;
    requires javafx.fxml;

    exports tams;
    opens tams.ui to javafx.fxml;
}
