package hms.gui;

import hms.model.Bill;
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
import javafx.scene.layout.VBox;

public class BillingPane extends BorderPane implements Refreshable {
    private final HospitalService service;
    private final TableView<Bill> table = new TableView<>();
    private final ComboBox<Patient> patientBox = new ComboBox<>();
    private final TextField description = new TextField();
    private final TextField amount = new TextField();
    private final Label totals = new Label();

    public BillingPane(HospitalService service) {
        this.service = service;
        setPadding(new Insets(12));

        UiUtil.addColumn(table, "Bill ID", Bill::getId, 70);
        UiUtil.addColumn(table, "Patient", b -> service.patientName(b.getPatientId()), 170);
        UiUtil.addColumn(table, "Description", Bill::getDescription, 280);
        UiUtil.addColumn(table, "Amount", b -> String.format("$%.2f", b.getAmount()), 90);
        UiUtil.addColumn(table, "Issued", b -> b.getIssuedOn().toString(), 100);
        UiUtil.addColumn(table, "Status", b -> b.isPaid() ? "Paid" : "Pending", 90);

        totals.setStyle("-fx-font-weight: bold;");
        totals.setPadding(new Insets(0, 0, 10, 0));

        setTop(totals);
        setCenter(table);
        setBottom(buildForm());
        refresh();
    }

    private VBox buildForm() {
        patientBox.setPromptText("Select patient");
        patientBox.setPrefWidth(220);
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(12, 0, 0, 0));
        grid.addRow(0, new Label("Patient"), patientBox, new Label("Description"), description,
                new Label("Amount ($)"), amount);

        Button add = new Button("Add Charge");
        add.setOnAction(e -> UiUtil.attempt(() -> {
            UiUtil.require(description.getText(), s -> !s.isBlank(), "Description cannot be empty.");
            Patient patient = patientBox.getValue();
            service.addCharge(patient == null ? null : patient.getId(), description.getText(),
                    UiUtil.parseDouble(amount.getText(), "Amount"));
            description.clear();
            amount.clear();
            refresh();
        }));

        Button pay = new Button("Mark as Paid");
        pay.setOnAction(e -> UiUtil.withSelected(table, "bill", b -> {
            service.payBill(b.getId());
            refresh();
        }));

        return new VBox(8, grid, new HBox(10, add, pay));
    }

    @Override
    public void refresh() {
        table.setItems(FXCollections.observableArrayList(service.getBills()));
        patientBox.setItems(FXCollections.observableArrayList(service.getPatients()));
        totals.setText(String.format("Collected: $%.2f      Pending: $%.2f",
                service.revenueCollected(), service.pendingDues()));
    }
}
