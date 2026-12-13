package com.kosanpro.util;

import com.kosanpro.model.Pengguna;

/**
 * Menyimpan sesi pengguna yang sedang login.
 */
public final class SessionManager {
    private static Pengguna currentUser;

    private SessionManager() {
    }

    public static void setCurrentUser(Pengguna user) {
        currentUser = user;
    }

    public static Pengguna getCurrentUser() {
        return currentUser;
    }

    public static boolean isPemilik() {
        return currentUser != null && currentUser.isPemilik();
    }

    public static void clear() {
        currentUser = null;
    }
}
