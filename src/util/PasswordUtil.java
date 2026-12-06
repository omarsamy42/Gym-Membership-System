package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

/*
  Password hashing with a random salt. Owner: Kareem Amr.
  Stored format is "salt:hash" (both in hex), so it fits in the same passwordHash field.
 */
public final class PasswordUtil {
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {}

    /* Makes a new salt every call, so the same password gives a different result each time. */
    public static String hash(String password) {
        byte[] saltBytes = new byte[16];
        RANDOM.nextBytes(saltBytes);
        String salt = HexFormat.of().formatHex(saltBytes);
        return salt + ":" + sha256(salt + password);
    }

    /* True if the password matches the stored value. */
    public static boolean verify(String password, String storedHash) {
        if (password == null || storedHash == null) return false;

        String expected;
        String actual;
        int colon = storedHash.indexOf(':');
        if (colon < 0) {
            expected = storedHash;
            actual = sha256(password);
        } else {
            String salt = storedHash.substring(0, colon);
            expected = storedHash.substring(colon + 1);
            actual = sha256(salt + password);
        }
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                actual.getBytes(StandardCharsets.UTF_8));
    }

    /* True for hashes saved before salting was added. */
    public static boolean isOldFormat(String storedHash) {
        return storedHash != null && !storedHash.contains(":");
    }

    private static String sha256(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
