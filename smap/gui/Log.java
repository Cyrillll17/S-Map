package smap.gui;

import smap.ds.DynamicArray;
import smap.model.Request;
import smap.service.RequestService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;

/**
 * Request Logs screen. refreshTableData() runs every time the screen is shown
 * (Dashboard calls onShow), which fixes the stale-table failure found in the Prelim.
 * Students see only their own requests; office staff see every request and can
 * serve the request at the front of the queue.
 */
class Log extends ScreenPanel {

    final DefaultTableModel pendingModel = new DefaultTableModel(
            new Object[]{"Position", "Ticket", "Department", "Student", "Details", "Submitted"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    final DefaultTableModel servedModel = new DefaultTableModel(
            new Object[]{"Ticket", "Department", "Student", "Details", "Served"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    final JLabel summaryLabel = new JLabel(" ");
    final JButton serveButton = Theme.primary("Serve Next Request");

    Log(Dashboard dashboard) {
        super(dashboard, "REQUEST LOGS");
        JTable pending = new JTable(pendingModel);
        JTable served = new JTable(servedModel);
        pending.setRowHeight(22);
        served.setRowHeight(22);
        pending.getColumnModel().getColumn(0).setMaxWidth(70);
        pending.getColumnModel().getColumn(1).setMaxWidth(80);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Theme.LIGHT);
        top.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));
        summaryLabel.setFont(Theme.HEADING);
        top.add(summaryLabel, BorderLayout.CENTER);
        top.add(serveButton, BorderLayout.EAST);

        JPanel tables = new JPanel(new GridLayout(2, 1, 0, 8));
        tables.setBackground(Theme.LIGHT);
        tables.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        JPanel p1 = new JPanel(new BorderLayout());
        p1.setBorder(BorderFactory.createTitledBorder("Pending requests (FIFO queue order, front first)"));
        p1.add(new JScrollPane(pending));
        JPanel p2 = new JPanel(new BorderLayout());
        p2.setBorder(BorderFactory.createTitledBorder("Served requests (this session)"));
        p2.add(new JScrollPane(served));
        tables.add(p1);
        tables.add(p2);

        JPanel body = new JPanel(new BorderLayout());
        body.add(top, BorderLayout.NORTH);
        body.add(tables, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        serveButton.setEnabled(dashboard.getUser().isStaff());
        if (!dashboard.getUser().isStaff()) {
            serveButton.setToolTipText("Only office staff can serve requests.");
        }
        serveButton.addActionListener(e -> serveNext());
    }

    /** Rebuilds both tables from the current queue and served history. O(n). */
    void refreshTableData() {
        RequestService requests = dashboard.getContext().requests;
        boolean staff = dashboard.getUser().isStaff();
        String me = dashboard.getUser().getUsername();
        pendingModel.setRowCount(0);
        DynamicArray<Request> pending = requests.pendingInOrder();
        for (int i = 0; i < pending.size(); i++) {
            Request r = pending.get(i);
            if (staff || r.getUsername().equals(me)) {
                pendingModel.addRow(new Object[]{i + 1, r.getTicketNo(), r.getCategory(),
                        r.getStudentName(), r.getDetails(), r.getSubmittedText()});
            }
        }
        servedModel.setRowCount(0);
        for (Request r : requests.servedHistory()) {
            if (staff || r.getUsername().equals(me)) {
                servedModel.addRow(new Object[]{r.getTicketNo(), r.getCategory(), r.getStudentName(),
                        r.getDetails(), r.getServedAt().format(java.time.format.DateTimeFormatter.ofPattern("h:mm:ss a"))});
            }
        }
        Request next = requests.peekNext();
        summaryLabel.setText("Pending: " + requests.pendingCount() + "   |   Next in line: "
                + (next == null ? "none" : next.getTicketNo() + (staff ? " (" + next.getStudentName()
                + ", " + next.getCategory() + ")" : ""))
                + (staff ? "" : "   |   Showing your requests only"));
    }

    void serveNext() {
        RequestService.Result result = dashboard.getContext().requests.serveNext(dashboard.getUser());
        if (result.isSuccess()) {
            dashboard.getContext().notifier.info("Request Served", result.getMessage());
        } else {
            dashboard.getContext().notifier.warning("Cannot Serve", result.getMessage());
        }
        refreshTableData();
    }

    @Override
    void onShow() {
        refreshTableData();
    }
}
