package com.miashs.fluentlyenglish.utils;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

public class LanguageManager {

    // Get current application language
    public static String getCurrentLanguage() {
        LocaleListCompat locales = AppCompatDelegate.getApplicationLocales();

        if (!locales.isEmpty() && locales.get(0) != null) {
            return locales.get(0).getLanguage();
        }

        LocaleListCompat defaultLocales = LocaleListCompat.getDefault();
        if (!defaultLocales.isEmpty() && defaultLocales.get(0) != null) {
            return defaultLocales.get(0).getLanguage();
        }

        return "en";
    }

    // Change application language
    public static void setLanguage(String language) {
        AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(language)
        );
    }

    // Switch between Arabic and English
    public static void toggleLanguage() {
        String currentLanguage = getCurrentLanguage();

        if ("en".equals(currentLanguage)) {
            setLanguage("ar");
        } else {
            setLanguage("en");
        }
    }
}