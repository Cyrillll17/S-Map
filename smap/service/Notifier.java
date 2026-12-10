package smap.service;

/**
 * Shows messages to the user. The GUI uses DialogNotifier (JOptionPane);
 * automated GUI tests use a recording notifier so no dialog blocks the test.
 */
public interface Notifier {
    void info(String title, String message);
    void warning(String title, String message);
    void error(String title, String message);
}
