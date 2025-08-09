package com.itpc.system.utils;

public class Validator {
    public static boolean validateEmail(String email) {
        return email != null && email.matches("^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,4}$");
    }

    public static boolean validatePassword(String password) {
        return password != null && password.length() >= 8;
    }

    // Otros métodos de validación...
}