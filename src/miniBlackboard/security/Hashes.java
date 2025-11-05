package miniBlackboard.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;

public class Hashes {
    private Hashes() {
    }

    public static String sha256(char[] password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = new String(password).getBytes(StandardCharsets.UTF_8);
            byte[] digest = md.digest(bytes);
            Arrays.fill(bytes, (byte) 0);
            return toHex(digest);
        }
        catch (Exception e) {
            throw new IllegalStateException("Hashing failed", e);
        }
    }
    public static boolean verify(char[] attempt, String expectedHex){
        return sha256(attempt).equalsIgnoreCase(expectedHex);
    }

    private static String toHex ( byte[] data){
        StringBuilder sb = new StringBuilder(data.length * 2);
        for (byte b: data) sb.append(String.format("%02x", b));
        return sb.toString();
        }
    }
