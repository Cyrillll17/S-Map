package smap.gui;

import smap.ds.HistoryStack;
import smap.model.UserAccount;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import java.awt.CardLayout;

/**
 * Main window. Holds the screens in a CardLayout and keeps the navigation
 * history in the group's HistoryStack (push when a new screen opens, pop on Back).
 */
public class Dashboard extends JFrame {

    static final String MENU = "MENU";
    static final String MAP = "MAP";
    static final String DIRECTORY = "DIRECTORY";
    static final String SERVICE = "SERVICE";
    static final String LOG = "LOG";

    private final AppContext context;
    private final UserAccount user;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final HistoryStack<String> history = new HistoryStack<>();
    private String current;

    final Menu menu;
    final Map map;
    final Directory directory;
    final Service service;
    final Log log;

    public Dashboard(AppContext context, UserAccount user) {
        super("S-Map Campus Help Center");
        this.context = context;
        this.user = user;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        menu = new Menu(this);
        map = new Map(this);
        directory = new Directory(this);
        service = new Service(this);
        log = new Log(this);
        cards.add(menu, MENU);
        cards.add(map, MAP);
        cards.add(directory, DIRECTORY);
        cards.add(service, SERVICE);
        cards.add(log, LOG);
        setContentPane(cards);
        setSize(1100, 720);
        setLocationRelativeTo(null);
        switchTo(MENU);
    }

    /** Opens a screen and remembers the previous one (stack push). */
    void showScreen(String name) {
        if (current != null && !current.equals(name)) {
            history.push(current);
        }
        switchTo(name);
    }

    /** Returns to the previous screen (stack pop). Empty history -> Menu. */
    void goBack() {
        if (history.isEmpty()) {
            switchTo(MENU);
            return;
        }
        switchTo(history.pop());
    }

    /** Goes to the Menu and clears the history. */
    void goHome() {
        history.clear();
        switchTo(MENU);
    }

    private void switchTo(String name) {
        current = name;
        cardLayout.show(cards, name);
        screen(name).onShow();   // every screen refreshes its data when shown (fixes the stale log table)
    }

    private ScreenPanel screen(String name) {
        switch (name) {
            case MAP: return map;
            case DIRECTORY: return directory;
            case SERVICE: return service;
            case LOG: return log;
            default: return menu;
        }
    }

    /** Opens the map with a destination already selected (used by Directory and Service). */
    void openMapTo(String locationId) {
        showScreen(MAP);
        map.selectDestination(locationId);
    }

    void logout() {
        dispose();
        Login login = new Login(context);
        login.setVisible(context.showWindows);
    }

    String getCurrentScreen() { return current; }
    HistoryStack<String> getHistory() { return history; }
    AppContext getContext() { return context; }
    UserAccount getUser() { return user; }
}
