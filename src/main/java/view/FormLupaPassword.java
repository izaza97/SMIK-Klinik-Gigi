package view;

import java.awt.Component;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import koneksi.Koneksi;
import utils.PasswordSecurity;

/** Account recovery based on a registered security question and answer. */
public final class FormLupaPassword {

    private FormLupaPassword() {}

    public static void tampilkan(Component parent) {
        String username = JOptionPane.showInputDialog(parent, "Masukkan username:", "Lupa Password", JOptionPane.QUESTION_MESSAGE);
        if (username == null || username.trim().isEmpty()) return;
        username = username.trim();

        try (Connection connection = Koneksi.getConnection()) {
            if (connection == null) return;
            PasswordSecurity.ensureSchemaAndMigrate(connection);
            int idUser;
            String question;
            String answerHash;
            try (PreparedStatement query = connection.prepareStatement(
                "SELECT id_user,security_question,security_answer_hash FROM pengguna WHERE username=?"
            )) {
                query.setString(1, username);
                try (ResultSet row = query.executeQuery()) {
                    if (!row.next()) {
                        JOptionPane.showMessageDialog(parent, "Akun tidak ditemukan.", "Lupa Password", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    idUser = row.getInt("id_user");
                    question = row.getString("security_question");
                    answerHash = row.getString("security_answer_hash");
                }
            }
            if (question == null || question.trim().isEmpty() || answerHash == null || answerHash.trim().isEmpty()) {
                JOptionPane.showMessageDialog(parent, "Pertanyaan keamanan belum terdaftar. Login dahulu atau hubungi admin untuk bantuan reset password.", "Lupa Password", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
            form.add(new JLabel("Pertanyaan keamanan: " + question));
            JPasswordField answer = new JPasswordField(22);
            JPasswordField newPassword = new JPasswordField(22);
            JPasswordField confirmPassword = new JPasswordField(22);
            form.add(new JLabel("Jawaban keamanan:"));
            form.add(answer);
            form.add(new JLabel("Password baru (minimal 8 karakter):"));
            form.add(newPassword);
            form.add(new JLabel("Ulangi password baru:"));
            form.add(confirmPassword);
            int choice = JOptionPane.showConfirmDialog(parent, form, "Lupa Password", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) return;
            char[] answerChars = answer.getPassword();
            boolean answerMatches = PasswordSecurity.verifyAnswer(new String(answerChars), answerHash);
            java.util.Arrays.fill(answerChars, '\0');
            if (!answerMatches) {
                JOptionPane.showMessageDialog(parent, "Jawaban keamanan tidak sesuai.", "Gagal", JOptionPane.ERROR_MESSAGE);
                return;
            }
            char[] password = newPassword.getPassword();
            char[] confirmation = confirmPassword.getPassword();
            try {
                if (password.length < 8) {
                    JOptionPane.showMessageDialog(parent, "Password baru minimal 8 karakter.", "Gagal", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (!java.util.Arrays.equals(password, confirmation)) {
                    JOptionPane.showMessageDialog(parent, "Konfirmasi password tidak sama.", "Gagal", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String encoded = PasswordSecurity.hashPassword(password);
                try (PreparedStatement update = connection.prepareStatement("UPDATE pengguna SET password=? WHERE id_user=?")) {
                    update.setString(1, encoded);
                    update.setInt(2, idUser);
                    if (update.executeUpdate() != 1) throw new java.sql.SQLException("Akun tidak dapat diperbarui.");
                }
                JOptionPane.showMessageDialog(parent, "Password berhasil diubah. Silakan login dengan password baru.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } finally {
                java.util.Arrays.fill(password, '\0');
                java.util.Arrays.fill(confirmation, '\0');
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, "Pemulihan password gagal: " + ex.getMessage(), "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }
}
