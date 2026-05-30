module com.example.studentrecordsystem {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.studentrecordsystem.student to javafx.fxml;
    opens com.example.studentrecordsystem.student.controller to javafx.fxml;
    opens com.example.studentrecordsystem.student.model to javafx.base;

    exports com.example.studentrecordsystem.student;
}