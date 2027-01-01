package view;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import koneksi.Koneksi;
import model.Session;
import utils.Tema;
import utils.KlinikLogo;
import utils.Layar;
import utils.PasswordSecurity;

public class FormLogin extends JFrame {

    JTextField txtUser = new JTextField(18);
    JPasswordField txtPass = new JPasswordField(18);

    public FormLogin() {
        setTitle("Praktek drg. Ardiles Marpaung - Login");
        setSize(900, 540);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        Layar.fullscreen(this);
        Color splashNavy = new Color(28, 48, 74);
        Color splashAccent = new Color(83, 176, 190);
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBackground(splashNavy);
        left.setBorder(BorderFactory.createEmptyBorder(42, 30, 42, 30));
        left.setPreferredSize(new Dimension(400, 540));

        JLabel logo = new JLabel(KlinikLogo.iconCircle(136));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel clinicName = new JLabel(
            "<html><div style='text-align:center'>Praktek Dokter Gigi<br>drg. Ardiles Marpaung</div></html>",
            SwingConstants.CENTER
        );
        clinicName.setFont(new Font("Segoe UI", Font.BOLD, 22));
        clinicName.setForeground(Color.WHITE);
        clinicName.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPanel divider = new JPanel();
        divider.setBackground(splashAccent);
        divider.setPreferredSize(new Dimension(244, 2));
        divider.setMinimumSize(new Dimension(244, 2));
        divider.setMaximumSize(new Dimension(244, 2));
        divider.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel description = new JLabel(
            "<html><div style='text-align:center'>Sistem Informasi Pelayanan Pasien<br>dan Rekam Medis Elektronik<br>dengan Odontogram Digital</div></html>",
            SwingConstants.CENTER
        );
        description.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        description.setForeground(new Color(216, 224, 234));
        description.setAlignmentX(Component.CENTER_ALIGNMENT);

        left.add(Box.createVerticalGlue());
        left.add(logo);
        left.add(Box.createVerticalStrut(34));
        left.add(clinicName);
        left.add(Box.createVerticalStrut(22));
        left.add(divider);
        left.add(Box.createVerticalStrut(18));
        left.add(description);
        left.add(Box.createVerticalGlue());
        add(left, BorderLayout.WEST);
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 10, 8, 10);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0;
        g.gridwidth = 2;
        JLabel w = new JLabel("Selamat Datang", SwingConstants.CENTER);
        w.setFont(new Font("Segoe UI", Font.BOLD, 22));
        w.setForeground(Tema.TEKS);
        g.gridy = 0;
        right.add(w, g);
        g.gridwidth = 1;
        g.gridy = 1;
        g.gridx = 0;
        right.add(new JLabel("Username"), g);
        g.gridx = 1;
        right.add(txtUser, g);
        g.gridx = 0;
        g.gridy = 2;
        right.add(new JLabel("Password"), g);
        g.gridx = 1;
        right.add(txtPass, g);
        JButton b = new JButton("LOGIN");
        Tema.primary(b);
        b.setPreferredSize(new Dimension(200, 42));
        g.gridx = 0;
        g.gridy = 3;
        g.gridwidth = 2;
        right.add(b, g);
        JButton forgot = new JButton("Lupa password?");
        forgot.setBorderPainted(false);
        forgot.setContentAreaFilled(false);
        forgot.setForeground(Tema.PRIMER_GELAP);
        forgot.setCursor(new Cursor(Cursor.HAND_CURSOR));
        g.gridy = 4;
        right.add(forgot, g);
        add(right, BorderLayout.CENTER);
        b.addActionListener(e -> login());
        txtPass.addActionListener(e -> login());
        forgot.addActionListener(e -> FormLupaPassword.tampilkan(this));
        getRootPane().setDefaultButton(b);
    }

    void login() {
        char[] enteredPassword = txtPass.getPassword();
        try (Connection c = Koneksi.getConnection()) {
            if (c == null) return;
            PasswordSecurity.ensureSchemaAndMigrate(c);
            try (PreparedStatement ps = c.prepareStatement("SELECT * FROM pengguna WHERE username=?")) {
                ps.setString(1, txtUser.getText().trim());
                try (ResultSet r = ps.executeQuery()) {
                    if (!r.next() || !PasswordSecurity.verifyPassword(enteredPassword, r.getString("password"))) {
                        JOptionPane.showMessageDialog(this, "Username/password salah!", "Gagal", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    int id = r.getInt("id_user");
                    String nama = r.getString("nama_lengkap");
                    String username = r.getString("username");
                    String peran = r.getString("peran");
                    String idDokter = r.getString("id_dokter");
                    if (!pastikanPertanyaanKeamanan(c, id)) return;
                    Session.id_user = id;
                    Session.nama = nama;
                    Session.username = username;
                    Session.peran = peran;
                    Session.id_dokter = idDokter;
                }
            }
            new FormUtama().setVisible(true);
            dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Login gagal: " + e.getMessage(), "Gagal", JOptionPane.ERROR_MESSAGE);
        } finally {
            java.util.Arrays.fill(enteredPassword, '\0');
        }
    }

    boolean pastikanPertanyaanKeamanan(Connection connection, int idUser) throws Exception {
        try (PreparedStatement p = connection.prepareStatement(
            "SELECT security_question,security_answer_hash FROM pengguna WHERE id_user=?"
        )) {
            p.setInt(1, idUser);
            try (ResultSet r = p.executeQuery()) {
                if (r.next()) {
                    String question = r.getString(1), answerHash = r.getString(2);
                    if (question != null && !question.trim().isEmpty() && answerHash != null && !answerHash.trim().isEmpty()) return true;
                }
            }
        }
        JTextField question = new JTextField(28);
        JPasswordField answer = new JPasswordField(28);
        JPanel form = new JPanel(new java.awt.GridLayout(0, 1, 5, 5));
        form.add(new JLabel("Buat pertanyaan keamanan untuk pemulihan akun:"));
        form.add(question);
        form.add(new JLabel("Jawaban keamanan:"));
        form.add(answer);
        int choice = JOptionPane.showConfirmDialog(
            this,
            form,
            "Daftarkan Pertanyaan Keamanan",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        if (choice != JOptionPane.OK_OPTION) return false;
        char[] answerChars = answer.getPassword();
        try {
            if (question.getText().trim().isEmpty() || new String(answerChars).trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pertanyaan dan jawaban keamanan wajib diisi.");
                return false;
            }
            try (PreparedStatement p = connection.prepareStatement(
                "UPDATE pengguna SET security_question=?,security_answer_hash=? WHERE id_user=? AND (security_question IS NULL OR security_question='' OR security_answer_hash IS NULL OR security_answer_hash='')"
            )) {
                p.setString(1, question.getText().trim());
                p.setString(2, PasswordSecurity.hashAnswer(new String(answerChars)));
                p.setInt(3, idUser);
                if (p.executeUpdate() != 1) throw new java.sql.SQLException("Profil keamanan tidak dapat disimpan. Silakan coba login lagi.");
            }
            return true;
        } finally {
            java.util.Arrays.fill(answerChars, '\0');
        }
    }
}
