package smap.gui;

import smap.model.DirectoryEntry;
import smap.service.RequestService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Service Request screen. The button only collects input and calls RequestService.submit(). */
class Service extends ScreenPanel {

    final JComboBox<String> departmentBox = new JComboBox<>();
    final JTextField studentField = new JTextField(24);
    final JTextArea detailsArea = new JTextArea(6, 40);
    final JLabel counterLabel = new JLabel("0 / " + RequestService.MAX_DETAILS);
    final JLabel officeLabel = new JLabel(" ");
    final JButton submitButton = Theme.primary("Submit Request");
    final JButton clearButton = Theme.button("Clear");
    final JButton routeButton = Theme.button("Show Route to Office");

    Service(Dashboard dashboard) {
        super(dashboard, "SERVICE REQUEST");
        departmentBox.addItem(RequestService.PLACEHOLDER);
        for (String c : RequestService.CATEGORIES) {
            departmentBox.addItem(c);
        }
        studentField.setText(dashboard.getUser().getDisplayName());
        studentField.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setFont(Theme.BODY);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.LIGHT);
        form.setBorder(BorderFactory.createEmptyBorder(16, 120, 16, 120));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.WEST; c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1; c.insets = new Insets(5, 5, 5, 5);
        form.add(Theme.label("Department:"), c); c.gridy++;
        form.add(departmentBox, c); c.gridy++;
        officeLabel.setFont(Theme.SMALL);
        form.add(officeLabel, c); c.gridy++;
        form.add(Theme.label("Student name (from login):"), c); c.gridy++;
        form.add(studentField, c); c.gridy++;
        form.add(Theme.label("Request details (" + RequestService.MIN_DETAILS + " to "
                + RequestService.MAX_DETAILS + " characters):"), c); c.gridy++;
        form.add(new JScrollPane(detailsArea), c); c.gridy++;
        counterLabel.setFont(Theme.SMALL);
        form.add(counterLabel, c); c.gridy++;
        JPanel buttons = new JPanel(new java.awt.GridLayout(1, 3, 8, 0));
        buttons.setOpaque(false);
        buttons.add(submitButton);
        buttons.add(clearButton);
        buttons.add(routeButton);
        form.add(buttons, c);
        add(form);

        if (dashboard.getUser().isStaff()) {
            submitButton.setEnabled(false);
            officeLabel.setText("Office staff accounts view and serve requests in Request Logs.");
        }
        departmentBox.addActionListener(e -> updateOfficeLabel());
        submitButton.addActionListener(e -> submit());
        clearButton.addActionListener(e -> clearForm());
        routeButton.addActionListener(e -> routeToOffice());
        detailsArea.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateCounter(); }
            public void removeUpdate(DocumentEvent e) { updateCounter(); }
            public void changedUpdate(DocumentEvent e) { updateCounter(); }
        });
        routeButton.setEnabled(false);
    }

    private void updateCounter() {
        counterLabel.setText(detailsArea.getText().trim().length() + " / " + RequestService.MAX_DETAILS);
    }

    private DirectoryEntry selectedOffice() {
        return dashboard.getContext().campus.officeForCategory((String) departmentBox.getSelectedItem());
    }

    private void updateOfficeLabel() {
        DirectoryEntry office = selectedOffice();
        routeButton.setEnabled(office != null);
        if (dashboard.getUser().isStaff()) {
            return;
        }
        officeLabel.setText(office == null ? " "
                : "Handled by: " + office.getName() + ", " + office.getFloor() + ", " + office.getBuildingName());
    }

    void submit() {
        RequestService.Result result = dashboard.getContext().requests.submit(
                dashboard.getUser(), (String) departmentBox.getSelectedItem(), detailsArea.getText());
        if (!result.isSuccess()) {
            dashboard.getContext().notifier.warning("Request Not Submitted", result.getMessage());
            return;
        }
        DirectoryEntry office = selectedOffice();
        String where = office == null ? "" : "\nPlease proceed to " + office.getName() + " ("
                + office.getFloor() + ", " + office.getBuildingName() + ") when called.";
        dashboard.getContext().notifier.info("Request Submitted", result.getMessage() + where);
        detailsArea.setText("");
    }

    void clearForm() {
        departmentBox.setSelectedIndex(0);
        detailsArea.setText("");
    }

    void routeToOffice() {
        DirectoryEntry office = selectedOffice();
        if (office != null) {
            dashboard.openMapTo(office.getLocationId());
        }
    }
}
