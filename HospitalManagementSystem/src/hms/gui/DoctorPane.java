package hms.gui;

import hms.model.Department;
import hms.model.Doctor;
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
import javafx.scene.layout.VBox;

public class DoctorPane extends BorderPane implements Refreshable {
    private final HospitalService service;
    private final TableView<Doctor> table = new TableView<>();
    private final TextField name = new TextField();
    private final TextField age = new TextField();
    private final TextField phone = new TextField();
    private final TextField fee = new TextField();
    private final ComboBox<Department> department =
            new ComboBox<>(FXCollections.observableArrayList(Department.values()));

    public DoctorPane(HospitalService service) {
        this.service = service;
        setPadding(new Insets(12));

        UiUtil.addColumn(table, "ID", Doctor::getId, 70);
        UiUtil.addColumn(table, "Name", Doctor::getName, 180);
        UiUtil.addColumn(table, "Age", d -> String.valueOf(d.getAge()), 50);
        UiUtil.addColumn(table, "Department", d -> d.getDepartment().getLabel(), 150);
        UiUtil.addColumn(table, "Fee", d -> String.format("$%.2f", d.getConsultationFee()), 90);
        UiUtil.addColumn(table, "Phone", Doctor::getPhone, 120);
        UiUtil.addColumn(table, "Availability", d -> d.isAvailable() ? "Available" : "On leave", 110);

        setCenter(table);
        setBottom(buildForm());
        refresh();
    }

    private VBox buildForm() {
        department.setPromptText("Select");
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(12, 0, 0, 0));
        grid.addRow(0, new Label("Name"), name, new Label("Age"), age, new Label("Department"), department);
        grid.addRow(1, new Label("Phone"), phone, new Label("Fee ($)"), fee);

        Button add = new Button("Add Doctor");
        add.setOnAction(e -> UiUtil.attempt(() -> {
            UiUtil.require(name.getText(), s -> !s.isBlank(), "Name cannot be empty.");
            UiUtil.require(department.getValue(), d -> d != null, "Please select a department.");
            service.addDoctor(name.getText(), UiUtil.parseInt(age.getText(), "Age"), phone.getText(),
                    department.getValue(), UiUtil.parseDouble(fee.getText(), "Fee"));
            clearForm();
            refresh();
        }));

        Button toggle = new Button("Toggle Availability");
        toggle.setOnAction(e -> UiUtil.withSelected(table, "doctor", d -> {
            service.setDoctorAvailable(d.getId(), !d.isAvailable());
            refresh();
        }));

        Button delete = new Button("Delete Doctor");
        delete.setOnAction(e -> UiUtil.withSelected(table, "doctor", d -> {
            if (UiUtil.confirm("Delete Dr. " + d.getName() + "?")) {
                service.deleteDoctor(d.getId());
                refresh();
            }
        }));

        return new VBox(8, grid, new HBox(10, add, toggle, delete));
    }

    private void clearForm() {
        name.clear();
        age.clear();
        phone.clear();
        fee.clear();
        department.setValue(null);
    }

    @Override
    public void refresh() {
        table.setItems(FXCollections.observableArrayList(service.getDoctors()));
    }
}
