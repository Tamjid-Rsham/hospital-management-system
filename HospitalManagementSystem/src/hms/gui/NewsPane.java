package hms.gui;

import hms.crawler.HealthNewsCrawler;
import hms.crawler.NewsItem;
import javafx.application.HostServices;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

import java.util.List;

/** Health news tab: runs the web crawler on a background thread so the GUI never freezes. */
public class NewsPane extends BorderPane {
    private static final int MAX_RESULTS = 30;

    private final HealthNewsCrawler crawler = new HealthNewsCrawler();
    private final HostServices hostServices;
    private final TextField url = new TextField("https://www.who.int/news");
    private final TextField keyword = new TextField();
    private final Button crawlButton = new Button("Crawl");
    private final ProgressIndicator progress = new ProgressIndicator();
    private final Label status = new Label("Enter a web address and press Crawl.");
    private final TableView<NewsItem> table = new TableView<>();

    public NewsPane(HostServices hostServices) {
        this.hostServices = hostServices;
        setPadding(new Insets(12));

        keyword.setPromptText("Optional keyword filter (e.g. vaccine)");
        keyword.setPrefWidth(260);
        HBox.setHgrow(url, Priority.ALWAYS);
        progress.setPrefSize(22, 22);
        progress.setVisible(false);
        crawlButton.setOnAction(e -> startCrawl());

        HBox top = new HBox(10, new Label("URL:"), url, new Label("Filter:"), keyword, crawlButton, progress);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(0, 0, 10, 0));

        UiUtil.addColumn(table, "Headline", NewsItem::title, 620);
        UiUtil.addColumn(table, "Link", NewsItem::url, 420);

        Button open = new Button("Open Selected in Browser");
        open.setOnAction(e -> UiUtil.withSelected(table, "headline", item -> hostServices.showDocument(item.url())));
        HBox bottom = new HBox(15, open, status);
        bottom.setAlignment(Pos.CENTER_LEFT);
        bottom.setPadding(new Insets(10, 0, 0, 0));

        setTop(top);
        setCenter(table);
        setBottom(bottom);
    }

    private void startCrawl() {
        String address = url.getText();
        String filter = keyword.getText().trim();

        Task<List<NewsItem>> task = new Task<>() {
            @Override
            protected List<NewsItem> call() throws Exception {
                return crawler.crawl(address, filter, MAX_RESULTS);
            }
        };
        task.setOnSucceeded(e -> {
            table.setItems(FXCollections.observableArrayList(task.getValue()));
            status.setText(task.getValue().size() + " headline(s) found.");
            setBusy(false);
        });
        task.setOnFailed(e -> {
            status.setText("Crawl failed: " + task.getException().getMessage());
            setBusy(false);
        });

        setBusy(true);
        status.setText("Crawling...");
        Thread worker = new Thread(task, "news-crawler");
        worker.setDaemon(true);
        worker.start();
    }

    private void setBusy(boolean busy) {
        crawlButton.setDisable(busy);
        progress.setVisible(busy);
    }
}
