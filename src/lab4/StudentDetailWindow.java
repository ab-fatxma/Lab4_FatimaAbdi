package lab4;

 

import javafx.beans.property.SimpleIntegerProperty;

import javafx.beans.property.SimpleStringProperty;

import javafx.collections.FXCollections;

import javafx.collections.ObservableList;

import javafx.geometry.Insets;

import javafx.scene.Scene;

import javafx.scene.control.*;

import javafx.scene.control.cell.PropertyValueFactory;

import javafx.scene.layout.GridPane;

import javafx.scene.layout.HBox;

import javafx.scene.layout.VBox;

import javafx.stage.Stage;

 

import java.sql.*;

import java.time.LocalDate;

 

public class StudentDetailWindow {

 

    // === EDIT ONLY THIS PASSWORD ===

    private static final String URL  = "jdbc:mysql://localhost:3306/lab4_FatimaAbdi?useSSL=false&serverTimezone=UTC";

    private static final String USER = "root";                 // default MySQL user

    private static final String PASS = "Pepsibebsi96!";   // <-- put your MySQL password

 

    private final TableView<StudentRow> table = new TableView<>();

 

    // form fields

    private final TextField tfNum = new TextField();

    private final TextField tfName = new TextField();

    private final TextField tfAddr = new TextField();

    private final DatePicker dpBirth = new DatePicker();

    private final ComboBox<String> cbGender = new ComboBox<>();

    private final TextField tfEmail = new TextField();

 

    public void show() {

        Stage stage = new Stage();

        stage.setTitle("Student Details");

 

        // --- table setup

        TableColumn<StudentRow, Integer> cNum    = new TableColumn<>("Student #");

        cNum.setCellValueFactory(new PropertyValueFactory<>("studentNumber"));

 

        TableColumn<StudentRow, String> cName    = new TableColumn<>("Full Name");

        cName.setCellValueFactory(new PropertyValueFactory<>("fullName"));

 

        TableColumn<StudentRow, String> cAddr    = new TableColumn<>("Address");

        cAddr.setCellValueFactory(new PropertyValueFactory<>("address"));

 

        TableColumn<StudentRow, String> cBirth   = new TableColumn<>("Birth Date");

        cBirth.setCellValueFactory(new PropertyValueFactory<>("birthDate"));

 

        TableColumn<StudentRow, String> cGender  = new TableColumn<>("Gender");

        cGender.setCellValueFactory(new PropertyValueFactory<>("gender"));

 

        TableColumn<StudentRow, String> cEmail   = new TableColumn<>("Email");

        cEmail.setCellValueFactory(new PropertyValueFactory<>("studentEmail"));

 

        table.getColumns().addAll(cNum, cName, cAddr, cBirth, cGender, cEmail);

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        refreshTable();

 

        // --- form

        cbGender.getItems().addAll("Male", "Female", "Other");

 

        GridPane form = new GridPane();

        form.setHgap(8); form.setVgap(8); form.setPadding(new Insets(10));

        int r = 0;

        form.add(new Label("Student #:"), 0, r); form.add(tfNum, 1, r++);

        form.add(new Label("Full Name:"), 0, r); form.add(tfName, 1, r++);

        form.add(new Label("Address:"),   0, r); form.add(tfAddr, 1, r++);

        form.add(new Label("Birth Date:"),0, r); form.add(dpBirth,1, r++);

        form.add(new Label("Gender:"),    0, r); form.add(cbGender,1, r++);

        form.add(new Label("Email:"),     0, r); form.add(tfEmail, 1, r++);

 

        Button btnAdd = new Button("Insert");

        Button btnClear = new Button("Clear");

        btnAdd.setOnAction(e -> insertStudent());

        btnClear.setOnAction(e -> clearForm());

        HBox btns = new HBox(10, btnAdd, btnClear);

 

        VBox root = new VBox(10, table, form, btns);

        root.setPadding(new Insets(10));

 

        stage.setScene(new Scene(root, 900, 520));

        stage.show();

    }

 

    private void clearForm() {

        tfNum.clear(); tfName.clear(); tfAddr.clear(); tfEmail.clear();

        dpBirth.setValue(null); cbGender.getSelectionModel().clearSelection();

    }

 

    private void refreshTable() {

        table.setItems(loadStudents());

    }

 

    private void insertStudent() {

        // basic validation

        if (tfNum.getText().isBlank() || tfName.getText().isBlank() || tfAddr.getText().isBlank()

                || dpBirth.getValue() == null || cbGender.getValue() == null || tfEmail.getText().isBlank()) {

            alert(Alert.AlertType.WARNING, "Please fill all fields.");

            return;

        }

        int num;

        try {

            num = Integer.parseInt(tfNum.getText().trim());

        } catch (NumberFormatException ex) {

            alert(Alert.AlertType.ERROR, "Student # must be an integer.");

            return;

        }

        LocalDate birth = dpBirth.getValue();

 

        String sql = "INSERT INTO Student (studentNumber, fullName, address, birthDate, gender, studentEmail) " +

                     "VALUES (?, ?, ?, ?, ?, ?)";

 

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);

             PreparedStatement ps = conn.prepareStatement(sql)) {

 

            ps.setInt(1, num);

            ps.setString(2, tfName.getText().trim());

            ps.setString(3, tfAddr.getText().trim());

            ps.setDate(4, Date.valueOf(birth));

            ps.setString(5, cbGender.getValue());

            ps.setString(6, tfEmail.getText().trim());

 

            int rows = ps.executeUpdate();

            System.out.println(rows + " student(s) inserted!");

 

            clearForm();

            refreshTable();

            alert(Alert.AlertType.INFORMATION, "Inserted successfully.");

 

        } catch (SQLIntegrityConstraintViolationException dup) {

            alert(Alert.AlertType.ERROR, "Student # already exists.");

        } catch (Exception ex) {

            ex.printStackTrace();

            alert(Alert.AlertType.ERROR, "DB error: " + ex.getMessage());

        }

    }

 

    private ObservableList<StudentRow> loadStudents() {

        ObservableList<StudentRow> rows = FXCollections.observableArrayList();

        String sql = "SELECT studentNumber, fullName, address, birthDate, gender, studentEmail FROM Student ORDER BY studentNumber";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);

             PreparedStatement ps = conn.prepareStatement(sql);

             ResultSet rs = ps.executeQuery()) {

 

            while (rs.next()) {

                rows.add(new StudentRow(

                        rs.getInt("studentNumber"),

                        rs.getString("fullName"),

                        rs.getString("address"),

                        String.valueOf(rs.getDate("birthDate")),

                        rs.getString("gender"),

                        rs.getString("studentEmail")

                ));

            }

        } catch (Exception ex) {

            ex.printStackTrace();

            alert(Alert.AlertType.ERROR, "DB error: " + ex.getMessage());

        }

        return rows;

    }

 

    private void alert(Alert.AlertType type, String msg) {

        Alert a = new Alert(type, msg, ButtonType.OK);

        a.setHeaderText(null);

        a.showAndWait();

    }

 

    // simple row model for the TableView

    public static class StudentRow {

        private final SimpleIntegerProperty studentNumber;

        private final SimpleStringProperty  fullName, address, birthDate, gender, studentEmail;

        public StudentRow(int num, String name, String addr, String birth, String gen, String email) {

            this.studentNumber = new SimpleIntegerProperty(num);

            this.fullName      = new SimpleStringProperty(name);

            this.address       = new SimpleStringProperty(addr);

            this.birthDate     = new SimpleStringProperty(birth);

            this.gender        = new SimpleStringProperty(gen);

            this.studentEmail  = new SimpleStringProperty(email);

        }

        public int getStudentNumber() { return studentNumber.get(); }

        public String getFullName()   { return fullName.get(); }

        public String getAddress()    { return address.get(); }

        public String getBirthDate()  { return birthDate.get(); }

        public String getGender()     { return gender.get(); }

        public String getStudentEmail(){ return studentEmail.get(); }

    }

}