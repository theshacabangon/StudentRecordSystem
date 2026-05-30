package com.example.studentrecordsystem.student.controller;

import com.example.studentrecordsystem.student.database.DBConnection;
import com.example.studentrecordsystem.student.model.Student;
import com.example.studentrecordsystem.student.model.YearLevel;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.*;

public class Controller {

    @FXML private TextField txtName;
    @FXML private TextField txtCourse;
    @FXML private ChoiceBox<YearLevel> cbYear;
    @FXML private TableView<Student> table;
    @FXML private TableColumn<Student, Integer> colId;
    @FXML private TableColumn<Student, String> colName;
    @FXML private TableColumn<Student, String> colCourse;
    @FXML private TableColumn<Student, String> colYear;

    private ObservableList<Student> studentList = FXCollections.observableArrayList();
    private Connection conn;
    private int selectedId = -1;

    @FXML
    public void initialize() {
        // I-PRINT KUNG NAKIKITA ANG MGA COMPONENTS
        System.out.println("txtName: " + txtName);
        System.out.println("txtCourse: " + txtCourse);
        System.out.println("cbYear: " + cbYear);
        System.out.println("table: " + table);

        conn = DBConnection.connect();

        if (cbYear != null) {
            cbYear.getItems().setAll(YearLevel.values());
        } else {
            System.out.println("ERROR: cbYear is NULL! Check FXML fx:id");
        }

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colCourse.setCellValueFactory(new PropertyValueFactory<>("course"));
        colYear.setCellValueFactory(new PropertyValueFactory<>("yearLevel"));

        loadData();

        table.setOnMouseClicked(event -> {
            Student selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                selectedId = selected.getId();
                txtName.setText(selected.getName());
                txtCourse.setText(selected.getCourse());

                for (YearLevel yl : YearLevel.values()) {
                    if (yl.toString().equals(selected.getYearLevel())) {
                        cbYear.setValue(yl);
                        break;
                    }
                }
            }
        });
    }

    private void loadData() {
        studentList.clear();
        try {
            String query = "SELECT * FROM students ORDER BY id";
            ResultSet rs = conn.createStatement().executeQuery(query);

            while (rs.next()) {
                studentList.add(new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("course"),
                        rs.getString("year_level")
                ));
            }
            table.setItems(studentList);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private boolean validateInputs() {
        if (txtName.getText().trim().isEmpty()) {
            showAlert("Error", "Name is required!");
            return false;
        }
        if (txtCourse.getText().trim().isEmpty()) {
            showAlert("Error", "Course is required!");
            return false;
        }
        if (cbYear.getValue() == null) {
            showAlert("Error", "Please select year level!");
            return false;
        }
        return true;
    }

    @FXML
    private void addStudent() {
        if (!validateInputs()) return;

        try {
            String query = "INSERT INTO students(name, course, year_level) VALUES (?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, txtName.getText().trim());
            pst.setString(2, txtCourse.getText().trim());
            pst.setString(3, cbYear.getValue().toString());
            pst.executeUpdate();

            loadData();
            clearFields();
            showAlert("Success", "Student added!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void updateStudent() {
        if (selectedId == -1) {
            showAlert("Error", "Please select a student to update!");
            return;
        }
        if (!validateInputs()) return;

        try {
            String query = "UPDATE students SET name=?, course=?, year_level=? WHERE id=?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, txtName.getText().trim());
            pst.setString(2, txtCourse.getText().trim());
            pst.setString(3, cbYear.getValue().toString());
            pst.setInt(4, selectedId);
            pst.executeUpdate();

            loadData();
            clearFields();
            showAlert("Success", "Student updated!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void deleteStudent() {
        if (selectedId == -1) {
            showAlert("Error", "Please select a student to delete!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setContentText("Delete this student?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            try {
                String query = "DELETE FROM students WHERE id=?";
                PreparedStatement pst = conn.prepareStatement(query);
                pst.setInt(1, selectedId);
                pst.executeUpdate();

                loadData();
                clearFields();
                showAlert("Success", "Student deleted!");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void clearFields() {
        txtName.clear();
        txtCourse.clear();
        cbYear.setValue(null);
        selectedId = -1;
        table.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}