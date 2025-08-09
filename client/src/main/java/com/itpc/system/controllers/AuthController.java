package com.itpc.system.controllers;

import com.itpc.system.services.AuthService;
import com.itpc.system.views.LoginView;
import com.itpc.system.views.MainView;

public class AuthController {
    private final AuthService authService;
    
    public AuthController() {
        this.authService = new AuthService();
    }
    
    public boolean login(String username, String password) throws Exception {
        return authService.authenticate(username, password);
    }
    
    public void recoverPassword(String email) throws Exception {
        authService.requestPasswordRecovery(email);
    }
    
    public void showMainView() {
        new MainView().setVisible(true);
    }
}