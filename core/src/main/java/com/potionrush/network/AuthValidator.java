package com.potionrush.network;

public final class AuthValidator {

    public static final int MIN_LENGTH = 4;
    public static final int MAX_USERNAME_LENGTH = 50;
    public static final int MAX_PASSWORD_LENGTH = 100;

    private AuthValidator() {
    }

    public static String validateUsername(String username) {
        return validateField("Username", username, MAX_USERNAME_LENGTH);
    }

    public static String validatePassword(String password) {
        return validateField("Password", password, MAX_PASSWORD_LENGTH);
    }

    public static String validateCredentials(String username, String password) {
        String usernameError = validateUsername(username);
        if (usernameError != null) {
            return usernameError;
        }
        return validatePassword(password);
    }

    private static String validateField(String fieldName, String value, int maxLength) {
        if (value == null || value.length() < MIN_LENGTH) {
            return fieldName + " must be at least " + MIN_LENGTH + " characters.";
        }
        if (value.length() > maxLength) {
            return fieldName + " must be at most " + maxLength + " characters.";
        }
        for (int i = 0; i < value.length(); i++) {
            if (Character.isWhitespace(value.charAt(i))) {
                return fieldName + " cannot contain spaces.";
            }
        }
        return null;
    }
}
