package smap.service;

import smap.model.UserAccount;

/**
 * Login checking.
 *
 * LIMITATION: the demonstration accounts are hard-coded in parallel arrays and the
 * passwords are stored as plain text. This is acceptable only for a classroom
 * prototype; it is NOT a production-ready authentication system.
 */
public class AuthService {

    private static final String[] USERNAMES = {"louie01", "ana02", "mark03", "staff01"};
    private static final String[] PASSWORDS = {"Louie123", "Ana123", "Mark123", "Staff123"};
    private static final String[] NAMES = {"Louie", "Ana", "Mark", "Registrar Desk"};
    private static final UserAccount.Role[] ROLES = {
            UserAccount.Role.STUDENT, UserAccount.Role.STUDENT,
            UserAccount.Role.STUDENT, UserAccount.Role.OFFICE_STAFF};

    /** Result of a login attempt. */
    public static final class LoginResult {
        private final UserAccount account;
        private final String message;

        private LoginResult(UserAccount account, String message) {
            this.account = account;
            this.message = message;
        }

        public boolean isSuccess() { return account != null; }
        public UserAccount getAccount() { return account; }
        public String getMessage() { return message; }
    }

    /**
     * Checks required fields first, then performs a sequential search over the
     * stored accounts. O(n) for n accounts.
     */
    public LoginResult authenticate(String username, String password) {
        String user = username == null ? "" : username.trim();
        String pass = password == null ? "" : password;
        if (user.isEmpty() && pass.isEmpty()) {
            return new LoginResult(null, "Please enter your username and password.");
        }
        if (user.isEmpty()) {
            return new LoginResult(null, "Please enter your username.");
        }
        if (pass.isEmpty()) {
            return new LoginResult(null, "Please enter your password.");
        }
        for (int i = 0; i < USERNAMES.length; i++) {
            if (USERNAMES[i].equals(user) && PASSWORDS[i].equals(pass)) {
                return new LoginResult(new UserAccount(USERNAMES[i], NAMES[i], ROLES[i]),
                        "Welcome, " + NAMES[i] + "!");
            }
        }
        return new LoginResult(null, "Incorrect username or password.");
    }

    public int accountCount() {
        return USERNAMES.length;
    }
}
