package hms.gui;

import hms.exception.HospitalException;
import hms.model.Appointment;
import hms.model.Doctor;
import hms.model.Patient;
import hms.service.HospitalService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalTime;

public class AppointmentPane extends BorderPane implements Refreshable {
    private final HospitalService service;
    private final TableView<Appointment> table = new TableView<>();
    private final ComboBox<Patient> patientBox = new ComboBox<>();
    private final ComboBox<Doctor> doctorBox = new ComboBox<>();
    private final DatePicker datePicker = new DatePicker(LocalDate.now().plusDays(1));
    private final ComboBox<String> timeBox = new ComboBox<>(timeSlots());
    private final TextField reason = new TextField();

    public AppointmentPane(HospitalService service) {
        this.service = service;
        setPadding(new Insets(12));

        UiUtil.addColumn(table, "ID", Appointment::getId, 70);
        UiUtil.addColumn(table, "Patient", a -> service.patientName(a.getPatientId()), 160);
        UiUtil.addColumn(table, "Doctor", a -> "Dr. " + service.doctorName(a.getDoctorId()), 160);
        UiUtil.addColumn(table, "Date", a -> a.getDate().toString(), 100);
        UiUtil.addColumn(table, "Time", a -> a.getTime().toString(), 70);
        UiUtil.addColumn(table, "Status", a -> a.getStatus().name(), 100);
        UiUtil.addColumn(table, "Reason", Appointment::getReason, 220);

        setCenter(table);
        setBottom(buildForm());
        refresh();
    }

    private static ObservableList<String> timeSlots() {
        ObservableList<String> slots = FXCollections.observableArrayList();
        for (int hour = 9; hour < 17; hour++) {
            slots.add(String.format("%02d:00", hour));
            slots.add(String.format("%02d:30", hour));
        }
        return slots;
    }

    private VBox buildForm() {
        patientBox.setPromptText("Select patient");
        doctorBox.setPromptText("Select doctor");
        timeBox.setPromptText("Time");
        patientBox.setPrefWidth(220);
        doctorBox.setPrefWidth(280);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(12, 0, 0, 0));
        grid.addRow(0, new Label("Patient"), patientBox, new Label("Doctor"), doctorBox);
        grid.addRow(1, new Label("Date"), datePicker, new Label("Time"), timeBox);
        grid.addRow(2, new Label("Reason"), reason);

        Button book = new Button("Book Appointment");
        book.setOnAction(e -> UiUtil.attempt(() -> {
            Patient patient = patientBox.getValue();
            Doctor doctor = doctorBox.getValue();
            if (patient == null || doctor == null || timeBox.getValue() == null) {
                throw new HospitalException("Select a patient, doctor, date and time.");
            }
            service.bookAppointment(patient.getId(), doctor.getId(), datePicker.getValue(),
                    LocalTime.parse(timeBox.getValue()), reason.getText());
            reason.clear();
            refresh();
        }));

        Button complete = new Button("Mark Completed (creates bill)");
        complete.setOnAction(e -> UiUtil.withSelected(table, "appointment", a -> {
            service.completeAppointment(a.getId());
            refresh();
        }));

        Button cancel = new Button("Cancel Appointment");
        cancel.setOnAction(e -> UiUtil.withSelected(table, "appointment", a -> {
            service.cancelAppointment(a.getId());
            refresh();
        }));

        return new VBox(8, grid, new HBox(10, book, complete, cancel));
    }

    @Override
    public void refresh() {
        table.setItems(FXCollections.observableArrayList(service.getAppointments()));
        patientBox.setItems(FXCollections.observableArrayList(service.getPatients()));
        doctorBox.setItems(FXCollections.observableArrayList(service.getDoctors()));
    }
}
