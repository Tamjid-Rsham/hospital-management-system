package hms.gui;

import hms.model.Department;
import hms.service.HospitalService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

import java.util.Map;

public class DashboardPane extends BorderPane implements Refreshable {
    private final HospitalService service;
    private final Label patients = new Label();
    private final Label admitted = new Label();
    private final Label doctors = new Label();
    private final Label today = new Label();
    private final Label revenue = new Label();
    private final Label pending = new Label();
    private final ListView<String> upcoming = new ListView<>();
    private final BarChart<String, Number> chart = new BarChart<>(new CategoryAxis(), new NumberAxis());

    public DashboardPane(HospitalService service) {
        this.service = service;
        setPadding(new Insets(12));

        TilePane cards = new TilePane(12, 12,
                UiUtil.card("Total Patients", patients),
                UiUtil.card("Admitted Patients", admitted),
                UiUtil.card("Doctors", doctors),
                UiUtil.card("Today's Appointments", today),
                UiUtil.card("Revenue Collected", revenue),
                UiUtil.card("Pending Dues", pending));
        cards.setPrefColumns(3);
        cards.setPadding(new Insets(0, 0, 12, 0));

        chart.setTitle("Appointments by Department");
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setPrefWidth(520);
        HBox.setHgrow(chart, Priority.ALWAYS);

        VBox upcomingBox = new VBox(6, new Label("Upcoming Appointments"), upcoming);
        upcomingBox.setPrefWidth(420);
        VBox.setVgrow(upcoming, Priority.ALWAYS);

        Button export = new Button("Export Report to Text File");
        export.setOnAction(e -> UiUtil.attempt(() ->
                UiUtil.info("Report saved to:\n" + service.exportReport())));
        HBox bottom = new HBox(export);
        bottom.setPadding(new Insets(12, 0, 0, 0));

        setTop(cards);
        setCenter(new HBox(12, chart, upcomingBox));
        setBottom(bottom);
        refresh();
    }

    @Override
    public void refresh() {
        patients.setText(String.valueOf(service.getPatients().size()));
        admitted.setText(String.valueOf(service.countAdmitted()));
        doctors.setText(String.valueOf(service.getDoctors().size()));
        today.setText(String.valueOf(service.todaysAppointments()));
        revenue.setText(String.format("$%.2f", service.revenueCollected()));
        pending.setText(String.format("$%.2f", service.pendingDues()));
        upcoming.setItems(FXCollections.observableArrayList(service.upcomingAppointmentSummaries(10)));

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (Map.Entry<Department, Long> entry : service.appointmentsByDepartment().entrySet()) {
            series.getData().add(new XYChart.Data<String, Number>(entry.getKey().getLabel(), entry.getValue()));
        }
        chart.getData().clear();
        chart.getData().add(series);
    }
}
