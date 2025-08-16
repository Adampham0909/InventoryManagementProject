package utils;

import java.security.MessageDigest;
import java.util.Base64;

public final class PasswordUtil {
    private PasswordUtil() {}

    public static String sha256(String raw) {
        if (raw == null) raw = "";
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(raw.getBytes("UTF-8"));
            return Base64.getEncoder().encodeToString(hash); 
        } catch (Exception e) {
            throw new RuntimeException("Hash error", e);
        }
    }

    public static boolean match(String raw, String hashed) {
        return sha256(raw).equals(hashed);
    }
}