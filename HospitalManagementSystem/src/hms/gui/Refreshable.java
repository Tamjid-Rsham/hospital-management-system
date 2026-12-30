package hms.gui;

/** Implemented by every pane that must reload its data when its tab is opened. */
public interface Refreshable {
    void refresh();
}
