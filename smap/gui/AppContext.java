package smap.gui;

import smap.service.AuthService;
import smap.service.CampusService;
import smap.service.Notifier;
import smap.service.RequestService;

/** Holds the shared services for one running copy of the application. */
public class AppContext {
    public final AuthService auth;
    public final CampusService campus;
    public final RequestService requests;
    public final Notifier notifier;
    public boolean showWindows = true;

    public AppContext(AuthService auth, CampusService campus, RequestService requests, Notifier notifier) {
        this.auth = auth;
        this.campus = campus;
        this.requests = requests;
        this.notifier = notifier;
    }
}
