package by.bsuir.coursework.server.security;

import java.security.MessageDigest;
import java.security.SecureRandom;

public final class Passwords {
    private static final SecureRandom rnd = new SecureRandom();

    private Passwords() {}

    public static String randomSalt() {
        byte[] b = new byte[16];
        rnd.nextBytes(b);
        return toHex(b);
    }

    public static String hash(String password, String saltHex) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(fromHex(saltHex));
            md.update(password.getBytes("UTF-8"));
            return toHex(md.digest());
        } catch (Exception e) {
            throw new RuntimeException("Hash error: " + e.getMessage(), e);
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte x : bytes) sb.append(String.format("%02x", x));
        return sb.toString();
    }

    private static byte[] fromHex(String hex) {
        int len = hex.length();
        byte[] out = new byte[len/2];
        for (int i = 0; i < len; i += 2) {
            out[i/2] = (byte) Integer.parseInt(hex.substring(i, i+2), 16);
        }
        return out;
    }
}
