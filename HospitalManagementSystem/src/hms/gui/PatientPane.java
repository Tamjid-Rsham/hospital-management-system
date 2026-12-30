package hms.gui;

import hms.model.Patient;
import hms.service.HospitalService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class PatientPane extends BorderPane implements Refreshable {
    private final HospitalService service;
    private final TableView<Patient> table = new TableView<>();
    private final TextField search = new TextField();
    private final TextField name = new TextField();
    private final TextField age = new TextField();
    private final TextField phone = new TextField();
    private final TextField diagnosis = new TextField();
    private final ComboBox<String> gender =
            new ComboBox<>(FXCollections.observableArrayList("Male", "Female", "Other"));

    public PatientPane(HospitalService service) {
        this.service = service;
        setPadding(new Insets(12));

        UiUtil.addColumn(table, "ID", Patient::getId, 70);
        UiUtil.addColumn(table, "Name", Patient::getName, 180);
        UiUtil.addColumn(table, "Age", p -> String.valueOf(p.getAge()), 50);
        UiUtil.addColumn(table, "Gender", Patient::getGender, 80);
        UiUtil.addColumn(table, "Phone", Patient::getPhone, 120);
        UiUtil.addColumn(table, "Diagnosis", Patient::getDiagnosis, 200);
        UiUtil.addColumn(table, "Status", p -> p.isAdmitted() ? "Admitted" : "Outpatient", 100);
        UiUtil.addColumn(table, "Registered", p -> p.getRegisteredOn().toString(), 100);

        search.setPromptText("Search by name, ID or diagnosis...");
        search.textProperty().addListener((obs, oldText, newText) -> refresh());
        HBox.setHgrow(search, Priority.ALWAYS);
        HBox top = new HBox(10, new Label("Search:"), search);
        top.setPadding(new Insets(0, 0, 10, 0));

        setTop(top);
        setCenter(table);
        setBottom(buildForm());
        refresh();
    }

    private VBox buildForm() {
        gender.setPromptText("Select");
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(12, 0, 0, 0));
        grid.addRow(0, new Label("Name"), name, new Label("Age"), age, new Label("Gender"), gender);
        grid.addRow(1, new Label("Phone"), phone, new Label("Diagnosis"), diagnosis);

        Button register = new Button("Register Patient");
        register.setOnAction(e -> UiUtil.attempt(() -> {
            UiUtil.require(name.getText(), s -> !s.isBlank(), "Name cannot be empty.");
            UiUtil.require(phone.getText(), s -> s.trim().matches("\\+?[0-9]{7,15}"), "Phone must contain 7 to 15 digits.");
            UiUtil.require(gender.getValue(), g -> g != null, "Please select a gender.");
            service.registerPatient(name.getText(), UiUtil.parseInt(age.getText(), "Age"),
                    phone.getText(), gender.getValue(), diagnosis.getText());
            clearForm();
            refresh();
        }));

        Button toggle = new Button("Admit / Discharge");
        toggle.setOnAction(e -> UiUtil.withSelected(table, "patient", p -> {
            service.setAdmitted(p.getId(), !p.isAdmitted());
            refresh();
        }));

        Button delete = new Button("Delete Patient");
        delete.setOnAction(e -> UiUtil.withSelected(table, "patient", p -> {
            if (UiUtil.confirm("Delete " + p.getName() + "?")) {
                service.deletePatient(p.getId());
                refresh();
            }
        }));

        Button duplicate = new Button("Duplicate Record");
        duplicate.setOnAction(e -> UiUtil.withSelected(table, "patient", p -> {
            service.duplicatePatient(p.getId());
            refresh();
        }));

        Button clear = new Button("Clear Form");
        clear.setOnAction(e -> clearForm());

        return new VBox(8, grid, new HBox(10, register, toggle, duplicate, delete, clear));
    }

    private void clearForm() {
        name.clear();
        age.clear();
        phone.clear();
        diagnosis.clear();
        gender.setValue(null);
    }

    @Override
    public void refresh() {
        table.setItems(FXCollections.observableArrayList(service.searchPatients(search.getText().trim())));
    }
}
