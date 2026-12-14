package com.miashs.fluentlyenglish.utils;

import android.util.Patterns;

public class ValidationUtils {

    public static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public static boolean isValidAge(int age) {
        return age >= 5 && age <= 120;
    }

    public static boolean isStrongPassword(String pwd) {
        if (pwd == null || pwd.length() < 8) return false;
        boolean hasUpper = pwd.matches(".*[A-Z].*");
        boolean hasLower = pwd.matches(".*[a-z].*");
        boolean hasDigit = pwd.matches(".*[0-9].*");
        return hasUpper && hasLower && hasDigit;
    }
}
