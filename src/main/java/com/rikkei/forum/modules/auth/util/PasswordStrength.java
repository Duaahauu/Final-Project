package com.rikkei.forum.modules.auth.util;

public enum PasswordStrength {
    WEAK, FAIR, STRONG, VERY_STRONG;

    public static PasswordStrength evaluate(String password) {
        int score = 0;
        if (password.chars().anyMatch(Character::isUpperCase)) score++;
        if (password.chars().anyMatch(Character::isDigit)) score++;
        if (password.chars().anyMatch(c -> !Character.isLetterOrDigit(c))) score++;

        return switch (score) {
            case 1 -> FAIR;
            case 2 -> STRONG;
            case 3 -> VERY_STRONG;
            default -> WEAK;
        };
    }
}
