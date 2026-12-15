package com.miashs.fluentlyenglish.utils;

import android.util.Base64;
import android.util.Log;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordUtils {

    private static final String TAG = "PasswordUtils";

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String PREFIX = "pbkdf2_sha256";

    private static final int ITERATIONS = 100_000;
    private static final int SALT_LENGTH = 16;   // 128-bit
    private static final int KEY_LENGTH = 256;   // 256-bit

    private PasswordUtils() {  }

    public static String generateSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);
        return Base64.encodeToString(salt, Base64.NO_WRAP);
    }

    public static String hashPassword(String password, String saltB64) throws Exception {
        if (password == null || saltB64 == null) {
            throw new IllegalArgumentException("Password and salt must not be null");
        }

        byte[] salt;
        try {
            salt = Base64.decode(saltB64, Base64.NO_WRAP);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid salt format", e);
        }

        if (salt.length < 8) {
            throw new IllegalArgumentException("Salt too short");
        }

        PBEKeySpec spec = null;
        try {
            spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            byte[] hash = factory.generateSecret(spec).getEncoded();
            String hashB64 = Base64.encodeToString(hash, Base64.NO_WRAP);
            return PREFIX + "$" + ITERATIONS + "$" + saltB64 + "$" + hashB64;
        } finally {
            if (spec != null) spec.clearPassword();
        }
    }

    public static boolean verifyPassword(String password, String storedHash, String saltB64) {
        if (password == null || storedHash == null) return false;

        try {
            if (storedHash.startsWith(PREFIX + "$")) {
                String[] parts = storedHash.split("\\$");
                if (parts.length != 4) return false;

                int iterations = Integer.parseInt(parts[1]);
                String salt = parts[2];
                String expectedHashB64 = parts[3];

                String computedHashB64 = deriveHash(password, salt, iterations);

                return MessageDigest.isEqual(
                        computedHashB64.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                        expectedHashB64.getBytes(java.nio.charset.StandardCharsets.UTF_8));

            } else {

                if (saltB64 == null) return false;
                String computed = deriveHash(password, saltB64, ITERATIONS);
                return MessageDigest.isEqual(
                        computed.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                        storedHash.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            Log.e(TAG, "verifyPassword failed", e);
            return false;
        }
    }

    private static String deriveHash(String password, String saltB64, int iterations) throws Exception {
        byte[] salt = Base64.decode(saltB64, Base64.NO_WRAP);
        PBEKeySpec spec = null;
        try {
            spec = new PBEKeySpec(password.toCharArray(), salt, iterations, KEY_LENGTH);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            byte[] hash = factory.generateSecret(spec).getEncoded();
            return Base64.encodeToString(hash, Base64.NO_WRAP);
        } finally {
            if (spec != null) spec.clearPassword();
        }
    }

    public static boolean needsUpgrade(String storedHash) {
        if (storedHash == null) return false;
        if (!storedHash.startsWith(PREFIX + "$")) return true;
        try {
            String[] parts = storedHash.split("\\$");
            int storedIterations = Integer.parseInt(parts[1]);
            return storedIterations < ITERATIONS;
        } catch (Exception e) {
            return true;
        }
    }
}