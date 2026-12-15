package com.miashs.fluentlyenglish.utils;

import android.util.Patterns;

import java.util.Locale;

public class ValidationUtils {

    public static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isValidName(String name) {
        if (name == null) return false;
        String trimmed = name.trim();
        if (trimmed.length() < 2 || trimmed.length() > 40) return false;
        return trimmed.matches("^[\\p{L}\\s'\\-]+$");
    }

    public static boolean isValidEmail(String email) {
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches();
    }
    public static String normalizeEmail(String email) {
        if (email == null) return "";
        return email.trim().toLowerCase(Locale.ROOT);
    }
    public static boolean isValidAge(int age) {
        return age >= 5 && age <= 120;
    }

    public static boolean isStrongPassword(String pwd) {
        if (pwd == null) return false;
        int len = pwd.length();
        if (len < 8 || len > 64) return false;
        boolean hasUpper = pwd.matches(".*[A-Z].*");
        boolean hasLower = pwd.matches(".*[a-z].*");
        boolean hasDigit = pwd.matches(".*[0-9].*");
        return hasUpper && hasLower && hasDigit;
    }

    public static int passwordScore(String pwd) {
        if (pwd == null || pwd.length() < 8) return 0;
        int score = 0;
        if (pwd.matches(".*[A-Z].*")) score++;
        if (pwd.matches(".*[a-z].*")) score++;
        if (pwd.matches(".*[0-9].*")) score++;
        if (pwd.matches(".*[^A-Za-z0-9].*")) score++;
        if (pwd.length() >= 12) score++;
        if (score <= 2) return 1;
        if (score == 3) return 2;
        return 3;
    }
}