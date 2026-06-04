package com.github.ferencewithu.galaxy_mob_web.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

public class TokenUtil {

    private static final String SECRET = "galaxy_mob_secret";

    public static String generate(Long userId, Integer userRole) {
        String payload = userId + ":" + userRole;
        String sig = sha256(payload + ":" + SECRET);
        return Base64.getEncoder().encodeToString(payload.getBytes(StandardCharsets.UTF_8)) + "." + sig;
    }

    public static long resolveUserId(String token) {
        return Long.parseLong(parsePayload(token)[0]);
    }

    public static int resolveUserRole(String token) {
        return Integer.parseInt(parsePayload(token)[1]);
    }

    private static String[] parsePayload(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 2) throw new IllegalArgumentException("Invalid token");
        String payload = new String(Base64.getDecoder().decode(parts[0]), StandardCharsets.UTF_8);
        String expectedSig = sha256(payload + ":" + SECRET);
        if (!expectedSig.equals(parts[1])) throw new IllegalArgumentException("Invalid token signature");
        return payload.split(":");
    }

    private static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
