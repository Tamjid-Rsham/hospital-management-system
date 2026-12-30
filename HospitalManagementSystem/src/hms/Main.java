package hms;

import hms.gui.MainApp;
import javafx.application.Application;

/** Entry point. Kept separate from MainApp so the app starts correctly from the command line. */
public class Main {
    public static void main(String[] args) {
        Application.launch(MainApp.class, args);
    }
}
