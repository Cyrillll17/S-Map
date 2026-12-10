package smap.gui;

import smap.service.AuthService;
import smap.service.Notifier;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Login window. Calls AuthService; the credential check is not written in the button event. */
public class Login extends JFrame {

    private final AppContext context;
    final JTextField usernameField = new JTextField(18);
    final JPasswordField passwordField = new JPasswordField(18);
    final JButton loginButton = Theme.primary("Log In");
    final JLabel statusLabel = new JLabel(" ");
    private Dashboard openedDashboard;

    public Login(AppContext context) {
        super("S-Map Campus Help Center - Login");
        this.context = context;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.LIGHT);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.GREEN);
        header.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel title = new JLabel("S-MAP CAMPUS HELP CENTER", SwingConstants.CENTER);
        title.setFont(Theme.TITLE);
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Campus Navigation and Service Request Management", SwingConstants.CENTER);
        sub.setFont(Theme.SMALL);
        sub.setForeground(Theme.GOLD);
        header.add(title, BorderLayout.CENTER);
        header.add(sub, BorderLayout.SOUTH);
        root.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.LIGHT);
        form.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 4, 6, 4);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0; c.gridy = 0;
        form.add(Theme.heading("STUDENT / STAFF LOGIN"), c);
        c.gridy++;
        form.add(Theme.label("Username:"), c);
        c.gridy++;
        form.add(usernameField, c);
        c.gridy++;
        form.add(Theme.label("Password:"), c);
        c.gridy++;
        form.add(passwordField, c);
        c.gridy++;
        c.fill = GridBagConstraints.HORIZONTAL;
        form.add(loginButton, c);
        c.gridy++;
        statusLabel.setFont(Theme.SMALL);
        statusLabel.setForeground(Theme.ROUTE);
        form.add(statusLabel, c);
        root.add(form, BorderLayout.CENTER);

        setContentPane(root);
        loginButton.addActionListener(e -> attemptLogin());
        passwordField.addActionListener(e -> attemptLogin());
        getRootPane().setDefaultButton(loginButton);
        setSize(420, 380);
        setLocationRelativeTo(null);
    }

    /** Reads the fields and asks AuthService to check them. */
    void attemptLogin() {
        AuthService.LoginResult result = context.auth.authenticate(
                usernameField.getText(), new String(passwordField.getPassword()));
        Notifier notifier = context.notifier;
        if (!result.isSuccess()) {
            statusLabel.setText(result.getMessage());
            notifier.error("Login Failed", result.getMessage());
            passwordField.setText("");
            return;
        }
        statusLabel.setText(" ");
        openedDashboard = new Dashboard(context, result.getAccount());
        openedDashboard.setVisible(context.showWindows);
        dispose();
    }

    Dashboard getOpenedDashboard() {
        return openedDashboard;
    }
}
