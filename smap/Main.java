package smap;

import smap.gui.AppContext;
import smap.gui.Login;
import smap.service.AuthService;
import smap.service.CampusService;
import smap.service.DialogNotifier;
import smap.service.RequestService;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Starts S-Map. Usage: java -cp out smap.Main [dataFolder] */
public class Main {

    public static void main(String[] args) {
        Path dataFolder = Paths.get(args.length > 0 ? args[0] : "data");
        SwingUtilities.invokeLater(() -> {
            try {
                CampusService campus = CampusService.load(dataFolder);
                DialogNotifier notifier = new DialogNotifier();
                AppContext context = new AppContext(new AuthService(), campus, new RequestService(), notifier);
                for (String warning : campus.getLoadWarnings()) {
                    System.err.println("Data warning: " + warning);
                }
                new Login(context).setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "S-Map could not load the campus data:\n" + ex.getMessage(),
                        "Startup Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
