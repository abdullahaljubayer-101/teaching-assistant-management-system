package tams.store;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

// The database never holds a real password, only a hash that can't be turned back into it.
class PasswordHash {

    private static final int ITERATIONS = 120_000;
    private static final int KEY_BITS = 256;

    static String create(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        return Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(hash(password, salt));
    }

    static boolean matches(String password, String saved) {
        String[] parts = saved.split(":");
        byte[] salt = Base64.getDecoder().decode(parts[0]);

        return MessageDigest.isEqual(hash(password, salt), Base64.getDecoder().decode(parts[1]));
    }

    private static byte[] hash(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
