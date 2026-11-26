package security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.mindrot.jbcrypt.BCrypt;


public final class PasswordUtil {
    private static final int WORK_FACTOR = 12;
    private static final String BCRYPT_PATTERN = "^\\$2a\\$\\d{2}\\$[./A-Za-z0-9]{53}$";

    private PasswordUtil() {
    }

    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password tidak boleh kosong.");
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(WORK_FACTOR));
    }

    public static String hashForStorage(String password) {
        if (isBCryptHash(password)) {
            return password;
        }
        return hashPassword(password);
    }

    public static boolean matches(String candidatePassword, String storedPassword) {
        if (candidatePassword == null || storedPassword == null) {
            return false;
        }

        if (isBCryptHash(storedPassword)) {
            try {
                return BCrypt.checkpw(candidatePassword, storedPassword);
            } catch (IllegalArgumentException ex) {
                return false;
            }
        }

        return MessageDigest.isEqual(
            candidatePassword.getBytes(StandardCharsets.UTF_8),
            storedPassword.getBytes(StandardCharsets.UTF_8)
        );
    }

    public static boolean isBCryptHash(String value) {
        return value != null && value.matches(BCRYPT_PATTERN);
    }

    public static boolean needsUpgrade(String storedPassword) {
        return storedPassword != null && !isBCryptHash(storedPassword);
    }
}
