package hms.gui;

import hms.service.HospitalService;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        HospitalService service = new HospitalService();

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().addAll(
                new Tab("Dashboard", new DashboardPane(service)),
                new Tab("Patients", new PatientPane(service)),
                new Tab("Doctors", new DoctorPane(service)),
                new Tab("Appointments", new AppointmentPane(service)),
                new Tab("Billing", new BillingPane(service)),
                new Tab("Health News", new NewsPane(getHostServices())));

        // Reload the data of a pane every time its tab is opened.
        tabs.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab != null && newTab.getContent() instanceof Refreshable pane) {
                pane.refresh();
            }
        });

        Label header = new Label("Hospital Management System");
        header.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: white;");
        HBox top = new HBox(header);
        top.setPadding(new Insets(12, 16, 12, 16));
        top.setStyle("-fx-background-color: #1a5276;");

        BorderPane root = new BorderPane(tabs);
        root.setTop(top);

        stage.setTitle("Hospital Management System");
        stage.setScene(new Scene(root, 1150, 720));
        stage.show();
    }
}
