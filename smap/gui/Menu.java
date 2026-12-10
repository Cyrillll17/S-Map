package smap.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.GridLayout;

/** Main menu: one button for each main function. */
class Menu extends ScreenPanel {

    final JButton mapButton = Theme.primary("Campus Map and Directions");
    final JButton directoryButton = Theme.primary("Campus Directory Search");
    final JButton serviceButton = Theme.primary("Service Request");
    final JButton logButton = Theme.primary("Request Logs");
    final JButton logoutButton = Theme.button("Log Out");

    Menu(Dashboard dashboard) {
        super(dashboard, "MENU");
        backButton.setVisible(false);
        menuButton.setVisible(false);
        JPanel grid = new JPanel(new GridLayout(6, 1, 0, 12));
        grid.setBackground(Theme.LIGHT);
        grid.setBorder(BorderFactory.createEmptyBorder(30, 300, 30, 300));
        JLabel choose = Theme.heading("Choose a feature:");
        grid.add(choose);
        grid.add(mapButton);
        grid.add(directoryButton);
        grid.add(serviceButton);
        grid.add(logButton);
        grid.add(logoutButton);
        add(grid);
        mapButton.addActionListener(e -> dashboard.showScreen(Dashboard.MAP));
        directoryButton.addActionListener(e -> dashboard.showScreen(Dashboard.DIRECTORY));
        serviceButton.addActionListener(e -> dashboard.showScreen(Dashboard.SERVICE));
        logButton.addActionListener(e -> dashboard.showScreen(Dashboard.LOG));
        logoutButton.addActionListener(e -> dashboard.logout());
    }
}
