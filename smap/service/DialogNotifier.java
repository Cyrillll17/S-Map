package smap.service;

import javax.swing.JOptionPane;
import java.awt.Component;

/** Notifier that shows standard Swing dialog boxes. */
public class DialogNotifier implements Notifier {

    private Component parent;

    public void setParent(Component parent) {
        this.parent = parent;
    }

    @Override
    public void info(String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void warning(String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.WARNING_MESSAGE);
    }

    @Override
    public void error(String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
    }
}
