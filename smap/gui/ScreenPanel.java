package smap.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;

/** Base class of every screen: green header, content area, and Back / Menu buttons. */
abstract class ScreenPanel extends JPanel {

    protected final Dashboard dashboard;
    protected final JButton backButton = Theme.button("← Back");
    protected final JButton menuButton = Theme.button("Menu");

    ScreenPanel(Dashboard dashboard, String title) {
        super(new BorderLayout());
        this.dashboard = dashboard;
        setBackground(Theme.LIGHT);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.GREEN);
        header.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel titleLabel = new JLabel("S-MAP CAMPUS HELP CENTER  |  " + title + "     ");
        titleLabel.setFont(Theme.TITLE);
        titleLabel.setForeground(Color.WHITE);
        JLabel user = new JLabel("Welcome, " + dashboard.getUser().getDisplayName()
                + " (" + dashboard.getUser().getRoleLabel() + ")");
        user.setFont(Theme.BODY);
        user.setForeground(Theme.GOLD);
        header.add(titleLabel, BorderLayout.WEST);
        header.add(user, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT));
        nav.setBackground(Theme.LIGHT);
        nav.add(backButton);
        nav.add(menuButton);
        add(nav, BorderLayout.SOUTH);
        backButton.addActionListener(e -> dashboard.goBack());
        menuButton.addActionListener(e -> dashboard.goHome());
    }

    /** Called every time the screen becomes visible (used to refresh data). */
    void onShow() {
    }
}
