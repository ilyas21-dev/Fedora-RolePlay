package com.sampmobile.launcher.fedora.api;

public interface AuthApi {
    /**
     * Authenticate a player over HTTPS. Implementations must not persist the password and must
     * erase the supplied character array after creating the request.
     */
    void authenticatePlayer(String username, char[] password, ApiCallback<PlayerSession> callback);

    /**
     * Authenticate an administrator over HTTPS. The backend decides whether the account is an
     * administrator and issues a short-lived session; client-side flags never grant this role.
     */
    void authenticateAdministrator(String username, char[] password, ApiCallback<AdminSession> callback);
}
