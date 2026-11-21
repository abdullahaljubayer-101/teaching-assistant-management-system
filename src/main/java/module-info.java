module com.tams.tams {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.mail;
    requires java.desktop;
    requires com.jfoenix;


    opens com.tams.tams to javafx.fxml;
    exports com.tams.tams;

}