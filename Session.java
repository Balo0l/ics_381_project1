package org.example.horse_race_database_system;

/**
 * Session class to track the current user's role (Admin or Guest).
 *
 * This is a lightweight static helper — you don’t need to instantiate it.
 * Just call Session.login(Session.Role.ADMIN) or Session.login(Session.Role.GUEST)
 * after login, and Session.isAdmin()/isGuest() anywhere in your app.
 */
public final class Session {

    /** Enum for user roles */
    public enum Role {
        ADMIN,
        GUEST
    }

    /** The currently logged-in role (null if not logged in) */
    private static Role currentRole;

    // Private constructor so nobody instantiates this class
    private Session() {}

    /** Log in with a given role */
    public static void login(Role role) {
        currentRole = role;
    }

    /** Log out / clear session */
    public static void logout() {
        currentRole = null;
    }

    /** Returns the current role (can be null if not logged in) */
    public static Role getCurrentRole() {
        return currentRole;
    }

    /** Checks if current user is admin */
    public static boolean isAdmin() {
        return currentRole == Role.ADMIN;
    }

    /** Checks if current user is guest */
    public static boolean isGuest() {
        return currentRole == Role.GUEST;
    }

    /** Checks if anyone is logged in */
    public static boolean isLoggedIn() {
        return currentRole != null;
    }
}