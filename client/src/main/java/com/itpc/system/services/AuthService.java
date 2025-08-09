package com.itpc.system.services;

import com.itpc.system.exceptions.AuthException;
import com.itpc.system.utils.ApiClient;
import com.itpc.system.utils.CryptoUtils;
import org.json.JSONObject;

import java.util.concurrent.ExecutionException;

public class AuthService {
    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private int loginAttempts = 0;
    private boolean accountLocked = false;

    public boolean login(String username, String password) throws AuthException {
        if (accountLocked) {
            throw new AuthException("Cuenta temporalmente bloqueada. Intente más tarde.");
        }

        if (loginAttempts >= MAX_LOGIN_ATTEMPTS) {
            accountLocked = true;
            throw new AuthException("Demasiados intentos fallidos. Cuenta bloqueada temporalmente.");
        }

        try {
            String encryptedPassword = CryptoUtils.encrypt(password);
            var response = ApiClient.authenticate(username, encryptedPassword).get();

            if (response.statusCode() == 200) {
                JSONObject jsonResponse = new JSONObject(response.body());
                String token = jsonResponse.getString("token");
                ApiClient.setAuthToken(token);
                loginAttempts = 0;
                return true;
            } else if (response.statusCode() == 401) {
                loginAttempts++;
                int remainingAttempts = MAX_LOGIN_ATTEMPTS - loginAttempts;
                throw new AuthException("Credenciales inválidas. Intentos restantes: " + remainingAttempts);
            } else {
                throw new AuthException("Error del servidor: " + response.body());
            }
        } catch (InterruptedException | ExecutionException e) {
            throw new AuthException("Error de conexión: " + e.getMessage());
        }
    }

    public void recoverPassword(String email) throws AuthException {
        try {
            var response = ApiClient.requestPasswordRecovery(email).get();

            if (response.statusCode() != 200) {
                JSONObject errorResponse = new JSONObject(response.body());
                throw new AuthException(errorResponse.getString("message"));
            }
        } catch (InterruptedException | ExecutionException e) {
            throw new AuthException("Error al solicitar recuperación: " + e.getMessage());
        }
    }

    public boolean checkServerConnection() {
        try {
            return ApiClient.checkServerAvailability();
        } catch (Exception e) {
            return false;
        }
    }

    public void resetLoginAttempts() {
        loginAttempts = 0;
        accountLocked = false;
    }
}