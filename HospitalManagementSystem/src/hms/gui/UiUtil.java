package hms.gui;

import hms.exception.HospitalException;
import hms.util.Validator;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import java.util.function.Function;

/** Small helpers shared by all GUI panes. */
public final class UiUtil {

    @FunctionalInterface
    public interface Action {
        void run() throws HospitalException;
    }

    @FunctionalInterface
    public interface ItemAction<T> {
        void run(T item) throws HospitalException;
    }

    private UiUtil() {
    }

    /** Runs an action and shows any validation or business error in a dialog. */
    public static void attempt(Action action) {
        try {
            action.run();
        } catch (HospitalException | IllegalArgumentException e) {
            error(e.getMessage());
        }
    }

    /** Runs an action on the selected table row, or asks the user to select one. */
    public static <T> void withSelected(TableView<T> table, String what, ItemAction<T> action) {
        T item = table.getSelectionModel().getSelectedItem();
        if (item == null) {
            error("Please select a " + what + " from the table first.");
            return;
        }
        attempt(() -> action.run(item));
    }

    public static <S> void addColumn(TableView<S> table, String title, Function<S, String> getter, double width) {
        TableColumn<S, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(getter.apply(cell.getValue())));
        column.setPrefWidth(width);
        table.getColumns().add(column);
    }

    /** Checks a value with a lambda rule and throws a readable error if it fails. */
    public static <T> void require(T value, Validator<T> rule, String message) throws HospitalException {
        if (!rule.isValid(value)) {
            throw new HospitalException(message);
        }
    }

    public static int parseInt(String text, String field) throws HospitalException {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new HospitalException(field + " must be a whole number.");
        }
    }

    public static double parseDouble(String text, String field) throws HospitalException {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new HospitalException(field + " must be a number.");
        }
    }

    public static void error(String message) {
        show(Alert.AlertType.ERROR, "Error", message);
    }

    public static void info(String message) {
        show(Alert.AlertType.INFORMATION, "Information", message);
    }

    public static boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        return alert.showAndWait().filter(button -> button == ButtonType.YES).isPresent();
    }

    private static void show(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type, message);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    /** A coloured statistic card used on the dashboard. */
    public static VBox card(String caption, Label value) {
        value.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #1a5276;");
        Label captionLabel = new Label(caption);
        captionLabel.setStyle("-fx-text-fill: #566573;");
        VBox box = new VBox(4, value, captionLabel);
        box.setPadding(new Insets(14));
        box.setPrefWidth(210);
        box.setStyle("-fx-background-color: #eaf2f8; -fx-background-radius: 8;");
        return box;
    }
}
