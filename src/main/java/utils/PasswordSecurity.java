package utils;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** PBKDF2 password and security-answer storage plus migration for legacy plaintext rows. */
public final class PasswordSecurity {

    private static final String PREFIX = "pbkdf2-sha256";
    private static final int ITERATIONS = 310000;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordSecurity() {}

    public static String hashPassword(char[] password) {
        return hash(password);
    }

    public static String hashAnswer(String answer) {
        if (answer == null || answer.trim().isEmpty()) throw new IllegalArgumentException("Jawaban keamanan wajib diisi.");
        return hash(normalizeAnswer(answer).toCharArray());
    }

    public static boolean verifyPassword(char[] candidate, String encoded) {
        return verify(candidate, encoded);
    }

    public static boolean verifyAnswer(String candidate, String encoded) {
        if (candidate == null) return false;
        char[] normalized = normalizeAnswer(candidate).toCharArray();
        try {
            return verify(normalized, encoded);
        } finally {
            java.util.Arrays.fill(normalized, '\0');
        }
    }

    public static boolean isEncoded(String encoded) {
        return encoded != null && encoded.startsWith(PREFIX + "$");
    }

    private static String normalizeAnswer(String answer) {
        return answer.trim().replaceAll("\\s+", " ").toLowerCase(java.util.Locale.ROOT);
    }

    private static String hash(char[] value) {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        try {
            byte[] derived = derive(value, salt, ITERATIONS);
            return PREFIX + "$" + ITERATIONS + "$" + Base64.getEncoder().encodeToString(salt) + "$" + Base64.getEncoder().encodeToString(derived);
        } finally {
            java.util.Arrays.fill(value, '\0');
        }
    }

    private static boolean verify(char[] candidate, String encoded) {
        if (candidate == null || !isEncoded(encoded)) return false;
        try {
            String[] parts = encoded.split("\\$", -1);
            if (parts.length != 4 || !PREFIX.equals(parts[0])) return false;
            int iterations = Integer.parseInt(parts[1]);
            if (iterations < 100000 || iterations > 2000000) return false;
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expected = Base64.getDecoder().decode(parts[3]);
            byte[] actual = derive(candidate, salt, iterations);
            return MessageDigest.isEqual(expected, actual);
        } catch (Exception ex) {
            return false;
        }
    }

    private static byte[] derive(char[] value, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(value, salt, iterations, KEY_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Hash password tidak dapat dibuat.", ex);
        } finally {
            spec.clearPassword();
        }
    }

    /** Ensures the security columns exist and upgrades all existing plaintext passwords in-place. */
    public static void ensureSchemaAndMigrate(Connection connection) throws SQLException {
        ensurePasswordColumn(connection);
        ensureColumn(connection, "security_question", "ALTER TABLE pengguna ADD COLUMN security_question VARCHAR(255) DEFAULT NULL");
        ensureColumn(connection, "security_answer_hash", "ALTER TABLE pengguna ADD COLUMN security_answer_hash VARCHAR(255) DEFAULT NULL");

        try (PreparedStatement read = connection.prepareStatement("SELECT id_user,password FROM pengguna");
             ResultSet rows = read.executeQuery();
             PreparedStatement update = connection.prepareStatement("UPDATE pengguna SET password=? WHERE id_user=?")) {
            while (rows.next()) {
                String value = rows.getString("password");
                if (value == null || isEncoded(value)) continue;
                update.setString(1, hashPassword(value.toCharArray()));
                update.setInt(2, rows.getInt("id_user"));
                update.addBatch();
            }
            update.executeBatch();
        }
    }

    private static void ensurePasswordColumn(Connection connection) throws SQLException {
        if (!columnExists(connection, "password")) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("ALTER TABLE pengguna ADD COLUMN password VARCHAR(255) DEFAULT NULL");
            }
            return;
        }
        DatabaseMetaData metadata = connection.getMetaData();
        try (ResultSet columns = metadata.getColumns(connection.getCatalog(), null, "pengguna", "password")) {
            if (columns.next() && columns.getInt("COLUMN_SIZE") >= 255) return;
        }
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("ALTER TABLE pengguna MODIFY password VARCHAR(255) DEFAULT NULL");
        }
    }

    private static void ensureColumn(Connection connection, String column, String ddl) throws SQLException {
        if (columnExists(connection, column)) return;
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(ddl);
        } catch (SQLException ex) {
            if (!columnExists(connection, column)) throw ex;
        }
    }

    private static boolean columnExists(Connection connection, String column) throws SQLException {
        DatabaseMetaData metadata = connection.getMetaData();
        try (ResultSet columns = metadata.getColumns(connection.getCatalog(), null, "pengguna", column)) {
            if (columns.next()) return true;
        }
        try (ResultSet columns = metadata.getColumns(connection.getCatalog(), null, "PENGGUNA", column)) {
            return columns.next();
        }
    }
}
