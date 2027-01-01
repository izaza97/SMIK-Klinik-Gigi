package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;
import koneksi.Koneksi;
import utils.*;

public class FormTindakanResep extends JFrame {

    JComboBox<String> cKunj = new JComboBox<>();
    JTabbedPane tabPane = new JTabbedPane();
    JComboBox<String> cKatTind = new JComboBox<>(), cLayTind = new JComboBox<>();
    JTextField tCariTind = new JTextField(12), tGigi = new JTextField("36", 5), tKetTind =
        new JTextField(15);
    JLabel lTarifTind = new JLabel("Rp 0"), lblKetTind = new JLabel("-"), lblCountTind = new JLabel(
        ""
    );
    DefaultTableModel mT = new DefaultTableModel(
        new String[] { "Layanan", "Gigi", "Keterangan", "Tarif" },
        0
    ) {
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    JTable tbT = new JTable(mT);
    Map<String, String> mK = new HashMap<>(), mL_Tind = new HashMap<>(), ketTind = new HashMap<>();
    Map<String, Integer> hTind = new HashMap<>();
    List<String[]> listTind = new ArrayList<>();
    JComboBox<String> cKatProd = new JComboBox<>(), cLayProd = new JComboBox<>();
    JTextField tCariProd = new JTextField(12), tQty = new JTextField("1", 5);
    JLabel lHargaProd = new JLabel("Rp 0"), lSubProd = new JLabel("Subtotal: Rp 0"), lblKetProd =
        new JLabel("-"), lblCountProd = new JLabel("");
    DefaultTableModel mP = new DefaultTableModel(
        new String[] { "Produk", "Qty", "Harga", "Subtotal" },
        0
    ) {
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    JTable tbP = new JTable(mP);
    Map<String, String> mL_Prod = new HashMap<>(), ketProd = new HashMap<>();
    Map<String, Integer> hProd = new HashMap<>();
    List<String[]> listProd = new ArrayList<>();
    JComboBox<String> cDiskon = new JComboBox<>(
        new String[] { "0%", "5%", "10%", "15%", "20%", "25%", "30%", "35%", "40%", "45%", "50%" }
    );
    JTextField tDiskonKet = new JTextField(18);
    JLabel lTotalJasa = new JLabel("Jasa: Rp 0"), lTotalProduk = new JLabel(
        "Produk: Rp 0"
    ), lDiskonRp = new JLabel("Diskon 0%: -Rp 0"), lGrand = new JLabel("Grand: Rp 0");
    JLabel lblInfoRM = new JLabel("");
    JComboBox<PaketPSA> cPaketPSA = new JComboBox<>();
    DefaultListModel<PaketPSA> mPaketKunjungan = new DefaultListModel<>();
    JList<PaketPSA> lsPaketKunjungan = new JList<>(mPaketKunjungan);
    JLabel lblPaketPSA = new JLabel("Paket yang dipakai pada kunjungan ini: tidak ada");

    static class PaketPSA {
        final int id;
        final String kode, nama, gigi;
        final int jumlahPakai, totalKunjungan;
        boolean tersimpan;

        PaketPSA(int id, String kode, String nama, String gigi, int jumlahPakai, int totalKunjungan) {
            this(id, kode, nama, gigi, jumlahPakai, totalKunjungan, false);
        }

        PaketPSA(int id, String kode, String nama, String gigi, int jumlahPakai, int totalKunjungan, boolean tersimpan) {
            this.id = id;
            this.kode = kode;
            this.nama = nama;
            this.gigi = gigi;
            this.jumlahPakai = jumlahPakai;
            this.totalKunjungan = totalKunjungan;
            this.tersimpan = tersimpan;
        }

        public String toString() {
            return kode + " - " + nama + " | Gigi " + gigi + " | " + jumlahPakai + "/" + totalKunjungan + " kunjungan";
        }
    }

    private JScrollPane buatPanelScrollable(JPanel konten) {
        JScrollPane scroll = new JScrollPane(
            konten,
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    public FormTindakanResep() {
        setTitle("Tindakan & Produk");
        setSize(1220, 800);
        setLocationRelativeTo(null);
        Layar.fullscreen(this);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Tema.BG);
        setLayout(new BorderLayout());
        add(
            Tema.header(
                "Tindakan & Produk",
                "Tahap 4 | Pilih tindakan dan produk | Diskon dokter 0%-50%"
            ),
            BorderLayout.NORTH
        );
        JPanel main = new JPanel(new BorderLayout(12, 12));
        main.setBackground(Tema.BG);
        main.setBorder(BorderFactory.createEmptyBorder(12, 14, 14, 14));
        JPanel topWrap = new JPanel(new BorderLayout(6, 6));
        topWrap.setOpaque(false);
        topWrap.setBackground(Tema.BG);
        JPanel top = Tema.kartu();
        top.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 8));
        top.add(new JLabel("Kunjungan Diperiksa:"));
        cKunj.setPreferredSize(new Dimension(320, 32));
        top.add(cKunj);
        JButton bRef = new JButton("Refresh");
        Tema.secondary(bRef);
        bRef.setPreferredSize(new Dimension(110, 32));
        top.add(bRef);
        JLabel hint = new JLabel("Pilih tindakan dan produk, atur diskon, lalu SIMPAN SEMUA.");
        hint.setForeground(Tema.ABU);
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        top.add(hint);
        topWrap.add(top, BorderLayout.CENTER);
        lblInfoRM.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblInfoRM.setForeground(Tema.PRIMER_GELAP);
        JPanel panelPaket = new JPanel(new BorderLayout(6, 4));
        panelPaket.setBackground(Color.WHITE);
        JPanel barPaket = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        barPaket.setOpaque(false);
        barPaket.add(new JLabel("Paket PSA aktif pasien:"));
        cPaketPSA.setPreferredSize(new Dimension(390, 28));
        barPaket.add(cPaketPSA);
        JButton bPakaiPaket = new JButton("Pakai di kunjungan ini");
        Tema.primary(bPakaiPaket);
        JButton bHapusPaket = new JButton("Batalkan pilihan");
        Tema.secondary(bHapusPaket);
        barPaket.add(bPakaiPaket);
        barPaket.add(bHapusPaket);
        panelPaket.add(barPaket, BorderLayout.NORTH);
        lsPaketKunjungan.setVisibleRowCount(2);
        lsPaketKunjungan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane spPaket = new JScrollPane(lsPaketKunjungan);
        spPaket.setPreferredSize(new Dimension(0, 48));
        panelPaket.add(spPaket, BorderLayout.CENTER);
        lblPaketPSA.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblPaketPSA.setForeground(Tema.ABU);
        JPanel paketFooter = new JPanel(new GridLayout(2, 1, 0, 0));
        paketFooter.setBackground(Color.WHITE);
        paketFooter.add(lblInfoRM);
        paketFooter.add(lblPaketPSA);
        panelPaket.add(paketFooter, BorderLayout.SOUTH);
        topWrap.add(panelPaket, BorderLayout.SOUTH);
        main.add(topWrap, BorderLayout.NORTH);
        bPakaiPaket.addActionListener(e -> pakaiPaketTerpilih());
        bHapusPaket.addActionListener(e -> hapusPaketTerpilih());
        JPanel pTind = new JPanel(new BorderLayout(8, 8));
        pTind.setBackground(Color.WHITE);
        pTind.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel fTindTop = new JPanel(new BorderLayout(8, 8));
        fTindTop.setOpaque(false);
        JPanel flT = new JPanel(new GridLayout(7, 2, 6, 6));
        flT.setOpaque(false);
        flT.add(new JLabel("Kategori:"));
        flT.add(cKatTind);
        flT.add(new JLabel("Cari Kode/Nama:"));
        JPanel pcT = new JPanel(new BorderLayout(4, 0));
        pcT.setOpaque(false);
        pcT.add(tCariTind, BorderLayout.CENTER);
        JButton bCariT = new JButton("Cari");
        Tema.secondary(bCariT);
        bCariT.setPreferredSize(new Dimension(70, 28));
        pcT.add(bCariT, BorderLayout.EAST);
        flT.add(pcT);
        flT.add(new JLabel("Layanan:"));
        flT.add(cLayTind);
        flT.add(new JLabel("Ket Master:"));
        lblKetTind.setForeground(Tema.ABU);
        lblKetTind.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        flT.add(lblKetTind);
        flT.add(new JLabel("No Gigi (cth 36):"));
        flT.add(tGigi);
        flT.add(new JLabel("Ket/Diagnosa:"));
        flT.add(tKetTind);
        flT.add(new JLabel("Tarif:"));
        JPanel pTT = new JPanel(new BorderLayout());
        pTT.setOpaque(false);
        lTarifTind.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pTT.add(lTarifTind, BorderLayout.WEST);
        lblCountTind.setForeground(Tema.ABU);
        lblCountTind.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        pTT.add(lblCountTind, BorderLayout.EAST);
        flT.add(pTT);
        fTindTop.add(flT, BorderLayout.CENTER);
        JPanel blT = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        blT.setOpaque(false);
        JButton bAddT = new JButton("+ Tambah Tindakan");
        Tema.primary(bAddT);
        bAddT.setPreferredSize(new Dimension(180, 34));
        JButton bDelT = new JButton("Hapus");
        Tema.secondary(bDelT);
        bDelT.setPreferredSize(new Dimension(100, 34));
        blT.add(bAddT);
        blT.add(bDelT);
        fTindTop.add(blT, BorderLayout.SOUTH);
        pTind.add(fTindTop, BorderLayout.NORTH);
        Tema.styleTable(tbT);
        pTind.add(new JScrollPane(tbT), BorderLayout.CENTER);
        JPanel pProd = new JPanel(new BorderLayout(8, 8));
        pProd.setBackground(Color.WHITE);
        pProd.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel fProdTop = new JPanel(new BorderLayout(8, 8));
        fProdTop.setOpaque(false);
        JPanel flP = new JPanel(new GridLayout(6, 2, 6, 6));
        flP.setOpaque(false);
        flP.add(new JLabel("Kategori:"));
        flP.add(cKatProd);
        flP.add(new JLabel("Cari Kode/Nama:"));
        JPanel pcP = new JPanel(new BorderLayout(4, 0));
        pcP.setOpaque(false);
        pcP.add(tCariProd, BorderLayout.CENTER);
        JButton bCariP = new JButton("Cari");
        Tema.secondary(bCariP);
        bCariP.setPreferredSize(new Dimension(70, 28));
        pcP.add(bCariP, BorderLayout.EAST);
        flP.add(pcP);
        flP.add(new JLabel("Produk:"));
        flP.add(cLayProd);
        flP.add(new JLabel("Keterangan:"));
        lblKetProd.setForeground(Tema.ABU);
        lblKetProd.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        flP.add(lblKetProd);
        flP.add(new JLabel("Harga:"));
        JPanel pHP = new JPanel(new BorderLayout());
        pHP.setOpaque(false);
        lHargaProd.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pHP.add(lHargaProd, BorderLayout.WEST);
        lblCountProd.setForeground(Tema.ABU);
        lblCountProd.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        pHP.add(lblCountProd, BorderLayout.EAST);
        flP.add(pHP);
        flP.add(new JLabel("Jumlah:"));
        flP.add(tQty);
        fProdTop.add(flP, BorderLayout.CENTER);
        JPanel blP = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        blP.setOpaque(false);
        JButton bAddP = new JButton("+ Tambah Produk");
        Tema.primary(bAddP);
        bAddP.setPreferredSize(new Dimension(180, 34));
        JButton bDelP = new JButton("Hapus");
        Tema.secondary(bDelP);
        bDelP.setPreferredSize(new Dimension(100, 34));
        lSubProd.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lSubProd.setForeground(Tema.PRIMER_GELAP);
        blP.add(bAddP);
        blP.add(bDelP);
        blP.add(lSubProd);
        fProdTop.add(blP, BorderLayout.SOUTH);
        pProd.add(fProdTop, BorderLayout.NORTH);
        Tema.styleTable(tbP);
        pProd.add(new JScrollPane(tbP), BorderLayout.CENTER);
        tabPane.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabPane.add("1. Tindakan Medis", buatPanelScrollable(pTind));
        tabPane.add("2. Produk", buatPanelScrollable(pProd));
        main.add(tabPane, BorderLayout.CENTER);
        JPanel southWrap = new JPanel(new BorderLayout(8, 8));
        southWrap.setOpaque(false);
        southWrap.setBackground(Tema.BG);
        JPanel discBar = Tema.kartu();
        discBar.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 8));
        discBar.add(new JLabel("Diskon Dokter:"));
        cDiskon.setPreferredSize(new Dimension(90, 30));
        discBar.add(cDiskon);
        discBar.add(new JLabel("Alasan:"));
        tDiskonKet.setPreferredSize(new Dimension(200, 30));
        discBar.add(tDiskonKet);
        JLabel hintD = new JLabel("5% kelipatan sampai 50%, otomatis ke kasir dan invoice.");
        hintD.setForeground(Tema.ABU);
        hintD.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        discBar.add(hintD);
        southWrap.add(discBar, BorderLayout.NORTH);
        JPanel bot = Tema.kartu();
        bot.setLayout(new BorderLayout(10, 10));
        JPanel tot = new JPanel(new GridLayout(4, 1));
        tot.setOpaque(false);
        lTotalJasa.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lTotalJasa.setForeground(Tema.PRIMER_GELAP);
        lTotalProduk.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lTotalProduk.setForeground(Tema.PRIMER_GELAP);
        lDiskonRp.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lDiskonRp.setForeground(new Color(220, 38, 38));
        lGrand.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lGrand.setForeground(Tema.PRIMER_GELAP);
        tot.add(lTotalJasa);
        tot.add(lTotalProduk);
        tot.add(lDiskonRp);
        tot.add(lGrand);
        bot.add(tot, BorderLayout.WEST);
        JPanel bb = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bb.setOpaque(false);
        JButton bSave = new JButton("SIMPAN SEMUA");
        Tema.success(bSave);
        bSave.setPreferredSize(new Dimension(220, 42));
        bb.add(bSave);
        bot.add(bb, BorderLayout.EAST);
        southWrap.add(bot, BorderLayout.CENTER);
        main.add(southWrap, BorderLayout.SOUTH);
        add(main, BorderLayout.CENTER);
        bAddT.addActionListener(e -> tambahTind());
        bDelT.addActionListener(e -> {
            int i = tbT.getSelectedRow();
            if (i >= 0) {
                mT.removeRow(i);
                hitung();
            }
        });
        bAddP.addActionListener(e -> tambahProd());
        bDelP.addActionListener(e -> {
            int i = tbP.getSelectedRow();
            if (i >= 0) {
                mP.removeRow(i);
                hitung();
            }
        });
        bSave.addActionListener(e -> simpanSemua());
        bRef.addActionListener(e -> {
            loadKunj();
            loadExisting();
        });
        bCariT.addActionListener(e -> filterTind());
        tCariTind.addActionListener(e -> filterTind());
        cKatTind.addActionListener(e -> filterTind());
        cLayTind.addActionListener(e -> updateTindInfo());
        bCariP.addActionListener(e -> filterProd());
        tCariProd.addActionListener(e -> filterProd());
        cKatProd.addActionListener(e -> filterProd());
        cLayProd.addActionListener(e -> updateProdInfo());
        tQty
            .getDocument()
            .addDocumentListener(
                new javax.swing.event.DocumentListener() {
                    public void insertUpdate(javax.swing.event.DocumentEvent e) {
                        updateProdInfo();
                    }

                    public void removeUpdate(javax.swing.event.DocumentEvent e) {
                        updateProdInfo();
                    }

                    public void changedUpdate(javax.swing.event.DocumentEvent e) {
                        updateProdInfo();
                    }
                }
            );
        cDiskon.addActionListener(e -> hitung());
        cKunj.addActionListener(e -> loadExisting());
        loadKunj();
        loadAllTind();
        loadAllProd();
        hitung();
    }

    public FormTindakanResep(int idKunjungan) {
        this();
        pilihKunjungan(idKunjungan);
        if (tabPane != null) tabPane.setSelectedIndex(0);
    }

    public void pilihTabProduk() {
        try {
            if (tabPane != null) tabPane.setSelectedIndex(1);
        } catch (Exception e) {}
    }

    public void pilihKunjungan(int idKunjungan) {
        if (idKunjungan <= 0) return;
        try {
            loadKunj();
            boolean ketemu = false;
            for (int i = 0; i < cKunj.getItemCount(); i++) {
                String s = cKunj.getItemAt(i);
                if (
                    s != null &&
                    (s.startsWith(idKunjungan + " -") || s.startsWith(idKunjungan + "-"))
                ) {
                    cKunj.setSelectedIndex(i);
                    ketemu = true;
                    break;
                }
            }
            if (!ketemu) {
                try (
                    Connection k = Koneksi.getConnection();
                    PreparedStatement p = k.prepareStatement(
                        "SELECT k.id_kunjungan,p.nama FROM kunjungan k JOIN pasien p ON k.no_rm=p.no_rm WHERE k.id_kunjungan=?"
                    )
                ) {
                    p.setInt(1, idKunjungan);
                    ResultSet r = p.executeQuery();
                    if (r.next()) {
                        String s = r.getInt(1) + " - " + r.getString(2);
                        cKunj.addItem(s);
                        mK.put(s, String.valueOf(r.getInt(1)));
                        cKunj.setSelectedItem(s);
                    }
                }
            }
            loadExisting();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    String fmt(int v) {
        return String.format("%,d", v).replace(",", ".");
    }

    int getDiskonPersen() {
        try {
            String s = (String) cDiskon.getSelectedItem();
            if (s == null) return 0;
            return Integer.parseInt(s.replace("%", "").trim());
        } catch (Exception e) {
            return 0;
        }
    }

    void setDiskonPersen(int p) {
        String t = p + "%";
        for (int i = 0; i < cDiskon.getItemCount(); i++) {
            if (t.equals(cDiskon.getItemAt(i))) {
                cDiskon.setSelectedIndex(i);
                return;
            }
        }
        cDiskon.setSelectedIndex(0);
    }

    int getId() {
        String s = (String) cKunj.getSelectedItem();
        if (s == null || !mK.containsKey(s)) return -1;
        return Integer.parseInt(mK.get(s));
    }

    void loadKunj() {
        try (Connection k = Koneksi.getConnection()) {
            if (k == null) return;
            cKunj.removeAllItems();
            mK.clear();
            ResultSet r = k
                .createStatement()
                .executeQuery(
                    "SELECT k.id_kunjungan,p.nama FROM kunjungan k JOIN pasien p ON k.no_rm=p.no_rm WHERE k.status IN ('Diperiksa','Menunggu bayar') ORDER BY k.id_kunjungan DESC"
                );
            while (r.next()) {
                String s = r.getInt(1) + " - " + r.getString(2);
                cKunj.addItem(s);
                mK.put(s, String.valueOf(r.getInt(1)));
            }
            if (cKunj.getItemCount() == 0) cKunj.addItem("TIDAK ADA");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    void loadAllTind() {
        listTind.clear();
        try (Connection k = Koneksi.getConnection()) {
            if (k == null) return;
            ResultSet rs = k
                .createStatement()
                .executeQuery(
                    "SELECT kode_layanan,nama_layanan,tarif,kategori,keterangan FROM layanan WHERE kategori IS NULL OR kategori NOT IN ('Produk','Obat') ORDER BY kategori,kode_layanan"
                );
            while (rs.next()) listTind.add(
                new String[] {
                    rs.getString(1),
                    rs.getString(2),
                    String.valueOf(rs.getInt(3)),
                    rs.getString(4) == null ? "Umum" : rs.getString(4),
                    rs.getString(5) == null ? "" : rs.getString(5)
                }
            );
            cKatTind.removeAllItems();
            cKatTind.addItem("SEMUA");
            Set<String> s = new LinkedHashSet<>();
            for (String[] r : listTind) s.add(r[3]);
            for (String x : s) cKatTind.addItem(x);
            filterTind();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    void filterTind() {
        if (listTind == null) return;
        String kat = (String) cKatTind.getSelectedItem();
        if (kat == null) kat = "SEMUA";
        String key = tCariTind.getText().trim().toLowerCase();
        cLayTind.removeAllItems();
        mL_Tind.clear();
        hTind.clear();
        ketTind.clear();
        int tot = 0;
        for (String[] r : listTind) {
            String kode = r[0], nama = r[1], tarifS = r[2], kk = r[3], ket = r[4];
            if (!kat.equals("SEMUA") && !kat.equals(kk)) continue;
            if (
                !key.isEmpty() &&
                !(kode.toLowerCase().contains(key) ||
                    nama.toLowerCase().contains(key) ||
                    ket.toLowerCase().contains(key))
            ) continue;
            String disp = kode + " - " + nama;
            cLayTind.addItem(disp);
            mL_Tind.put(disp, kode);
            try {
                hTind.put(disp, Integer.parseInt(tarifS));
            } catch (Exception ex) {
                hTind.put(disp, 0);
            }
            ketTind.put(disp, ket);
            tot++;
        }
        lblCountTind.setText(tot + " tindakan");
        if (cLayTind.getItemCount() > 0) updateTindInfo();
    }

    void updateTindInfo() {
        String s = (String) cLayTind.getSelectedItem();
        if (s != null && hTind.containsKey(s)) {
            lTarifTind.setText("Rp " + fmt(hTind.get(s)));
            String ket = ketTind.get(s);
            if (ket == null || ket.isEmpty()) ket = "-";
            lblKetTind.setText(ket);
            lblKetTind.setToolTipText(ket);
        }
    }

    void tambahTind() {
        String s = (String) cLayTind.getSelectedItem();
        if (s == null || !hTind.containsKey(s)) {
            JOptionPane.showMessageDialog(this, "Pilih layanan valid!");
            return;
        }
        if (tGigi.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Isi gigi cth 36!");
            return;
        }
        String kodeDipilih = mL_Tind.get(s);
        if (isPaketPSA(kodeDipilih)) {
            String gigiDipilih = tGigi.getText().trim();
            for (int i = 0; i < mT.getRowCount(); i++) {
                String existingDisplay = mT.getValueAt(i, 0).toString();
                String existingCode = mL_Tind.get(existingDisplay);
                if (existingCode == null) existingCode = existingDisplay.split(" - ")[0];
                if (isPaketPSA(existingCode) && gigiDipilih.equals(mT.getValueAt(i, 1).toString())) {
                    JOptionPane.showMessageDialog(this, "Paket PSA untuk gigi " + gigiDipilih + " sudah ada di daftar tindakan.");
                    return;
                }
            }
        }
        try (Connection k = Koneksi.getConnection()) {
            if (k != null && isPaketPSA(kodeDipilih) && adaPaketAktif(k, getId(), tGigi.getText().trim())) {
                JOptionPane.showMessageDialog(this, "Gigi ini masih memiliki paket PSA aktif. Pilih paket tersebut di bagian Paket PSA aktif pasien agar tidak ditagih ulang.");
                return;
            }
        } catch (Exception ex) {
            // Save will show a clear database patch error if package tracking is not installed yet.
        }
        mT.addRow(
            new Object[] { s, tGigi.getText().trim(), tKetTind.getText().trim(), hTind.get(s) }
        );
        hitung();
    }

    void loadAllProd() {
        listProd.clear();
        try (Connection k = Koneksi.getConnection()) {
            if (k == null) return;
            ResultSet rs = k
                .createStatement()
                .executeQuery(
                    "SELECT kode_layanan,nama_layanan,tarif,kategori,keterangan FROM layanan WHERE kategori IN ('Produk','Obat') ORDER BY kategori,kode_layanan"
                );
            while (rs.next()) listProd.add(
                new String[] {
                    rs.getString(1),
                    rs.getString(2),
                    String.valueOf(rs.getInt(3)),
                    rs.getString(4) == null ? "Produk" : rs.getString(4),
                    rs.getString(5) == null ? "" : rs.getString(5)
                }
            );
            cKatProd.removeAllItems();
            cKatProd.addItem("SEMUA");
            Set<String> s = new LinkedHashSet<>();
            for (String[] r : listProd) s.add(r[3]);
            for (String x : s) cKatProd.addItem(x);
            filterProd();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    void filterProd() {
        if (listProd == null) return;
        String kat = (String) cKatProd.getSelectedItem();
        if (kat == null) kat = "SEMUA";
        String key = tCariProd.getText().trim().toLowerCase();
        cLayProd.removeAllItems();
        mL_Prod.clear();
        hProd.clear();
        ketProd.clear();
        int tot = 0;
        for (String[] r : listProd) {
            String kode = r[0], nama = r[1], tarifS = r[2], kk = r[3], ket = r[4];
            if (!kat.equals("SEMUA") && !kat.equals(kk)) continue;
            if (
                !key.isEmpty() &&
                !(kode.toLowerCase().contains(key) ||
                    nama.toLowerCase().contains(key) ||
                    ket.toLowerCase().contains(key))
            ) continue;
            String disp = kode + " - " + nama;
            cLayProd.addItem(disp);
            mL_Prod.put(disp, kode);
            try {
                hProd.put(disp, Integer.parseInt(tarifS));
            } catch (Exception ex) {
                hProd.put(disp, 0);
            }
            ketProd.put(disp, ket);
            tot++;
        }
        lblCountProd.setText(tot + " produk");
        if (cLayProd.getItemCount() > 0) updateProdInfo();
    }

    void updateProdInfo() {
        String s = (String) cLayProd.getSelectedItem();
        if (s == null || !hProd.containsKey(s)) return;
        int hr = hProd.get(s);
        lHargaProd.setText("Rp " + fmt(hr));
        String ket = ketProd.get(s);
        if (ket == null || ket.isEmpty()) ket = "-";
        lblKetProd.setText(ket);
        lblKetProd.setToolTipText(ket);
        int qty = 1;
        try {
            qty = Integer.parseInt(tQty.getText().trim());
        } catch (Exception e) {
            qty = 1;
        }
        if (qty < 1) qty = 1;
        lSubProd.setText("Subtotal: Rp " + fmt(hr * qty));
    }

    void tambahProd() {
        String s = (String) cLayProd.getSelectedItem();
        if (s == null || !hProd.containsKey(s)) {
            JOptionPane.showMessageDialog(this, "Pilih produk valid!");
            return;
        }
        int qty = 1;
        try {
            qty = Integer.parseInt(tQty.getText().trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Qty angka!");
            return;
        }
        if (qty < 1) {
            JOptionPane.showMessageDialog(this, "Qty min 1!");
            return;
        }
        int hr = hProd.get(s);
        mP.addRow(new Object[] { s, qty, hr, hr * qty });
        hitung();
    }

    void hitung() {
        int tj = 0;
        for (int i = 0; i < mT.getRowCount(); i++) tj += Integer.parseInt(
            mT.getValueAt(i, 3).toString()
        );
        int tp = 0;
        for (int i = 0; i < mP.getRowCount(); i++) tp += Integer.parseInt(
            mP.getValueAt(i, 3).toString()
        );
        int sub = tj + tp;
        int persen = getDiskonPersen();
        int diskonRp = sub * persen / 100;
        int grand = sub - diskonRp;
        lTotalJasa.setText("Jasa: Rp " + fmt(tj));
        lTotalProduk.setText("Produk: Rp " + fmt(tp));
        lDiskonRp.setText("Diskon " + persen + "%: -Rp " + fmt(diskonRp));
        lGrand.setText("Grand (setelah diskon): Rp " + fmt(grand));
    }

    void loadExisting() {
        int id = getId();
        if (id == -1) {
            mT.setRowCount(0);
            mP.setRowCount(0);
            mPaketKunjungan.clear();
            cPaketPSA.removeAllItems();
            refreshLabelPaket();
            setDiskonPersen(0);
            tDiskonKet.setText("");
            lblInfoRM.setText("");
            hitung();
            return;
        }
        try (Connection k = Koneksi.getConnection()) {
            if (k == null) return;
            mT.setRowCount(0);
            try {
                PreparedStatement pt = k.prepareStatement(
                    "SELECT l.kode_layanan,l.nama_layanan,t.no_gigi,t.keterangan,t.tarif FROM tindakan_kunjungan t JOIN layanan l ON t.kode_layanan=l.kode_layanan WHERE t.id_kunjungan=? AND (l.kategori IS NULL OR l.kategori NOT IN ('Produk','Obat'))"
                );
                pt.setInt(1, id);
                ResultSet r = pt.executeQuery();
                while (r.next()) mT.addRow(
                    new Object[] {
                        r.getString(1) + " - " + r.getString(2),
                        r.getString(3),
                        r.getString(4) == null ? "" : r.getString(4),
                        r.getInt(5)
                    }
                );
            } catch (Exception ex) {
                PreparedStatement pt2 = k.prepareStatement(
                    "SELECT l.kode_layanan,l.nama_layanan,t.no_gigi,t.tarif FROM tindakan_kunjungan t JOIN layanan l ON t.kode_layanan=l.kode_layanan WHERE t.id_kunjungan=? AND (l.kategori IS NULL OR l.kategori NOT IN ('Produk','Obat'))"
                );
                pt2.setInt(1, id);
                ResultSet r2 = pt2.executeQuery();
                while (r2.next()) mT.addRow(
                    new Object[] {
                        r2.getString(1) + " - " + r2.getString(2),
                        r2.getString(3),
                        "",
                        r2.getInt(4)
                    }
                );
            }
            mP.setRowCount(0);
            try {
                PreparedStatement ps = k.prepareStatement(
                    "SELECT l.kode_layanan,l.nama_layanan,t.jumlah,t.tarif,t.tarif*t.jumlah FROM tindakan_kunjungan t JOIN layanan l ON t.kode_layanan=l.kode_layanan WHERE t.id_kunjungan=? AND l.kategori IN ('Produk','Obat')"
                );
                ps.setInt(1, id);
                ResultSet q = ps.executeQuery();
                while (q.next()) mP.addRow(
                    new Object[] {
                        q.getString(1) + " - " + q.getString(2),
                        q.getInt(3),
                        q.getInt(4),
                        q.getInt(5)
                    }
                );
            } catch (Exception ex) {
                PreparedStatement ps2 = k.prepareStatement(
                    "SELECT l.kode_layanan,l.nama_layanan,t.tarif FROM tindakan_kunjungan t JOIN layanan l ON t.kode_layanan=l.kode_layanan WHERE t.id_kunjungan=? AND l.kategori IN ('Produk','Obat')"
                );
                ps2.setInt(1, id);
                ResultSet q2 = ps2.executeQuery();
                while (q2.next()) mP.addRow(
                    new Object[] {
                        q2.getString(1) + " - " + q2.getString(2),
                        1,
                        q2.getInt(3),
                        q2.getInt(3)
                    }
                );
            }
            try {
                PreparedStatement pd = k.prepareStatement(
                    "SELECT diskon_persen,diskon_ket FROM kunjungan WHERE id_kunjungan=?"
                );
                pd.setInt(1, id);
                ResultSet rd = pd.executeQuery();
                if (rd.next()) {
                    int dp = 0;
                    try {
                        dp = rd.getInt(1);
                    } catch (Exception e2) {
                        dp = 0;
                    }
                    String dk = rd.getString(2);
                    if (dk == null) dk = "";
                    setDiskonPersen(dp);
                    tDiskonKet.setText(dk);
                } else {
                    setDiskonPersen(0);
                    tDiskonKet.setText("");
                }
            } catch (Exception ex) {
                setDiskonPersen(0);
                tDiskonKet.setText("");
            }
            try {
                PreparedStatement pi = k.prepareStatement(
                    "SELECT pa.no_rm,pa.nama,r.subjektif,r.kode_diagnosis,d.nama_diagnosis FROM kunjungan kj JOIN pasien pa ON kj.no_rm=pa.no_rm LEFT JOIN rekam_medis r ON r.id_kunjungan=kj.id_kunjungan LEFT JOIN diagnosis d ON r.kode_diagnosis=d.kode_diagnosis WHERE kj.id_kunjungan=?"
                );
                pi.setInt(1, id);
                ResultSet ri = pi.executeQuery();
                if (ri.next()) {
                    String sRm = ri.getString(3) == null
                        ? ""
                        : ri.getString(3).replaceAll("\\n", " ");
                    if (sRm.length() > 80) sRm = sRm.substring(0, 80) + "...";
                    String dg =
                        (ri.getString(4) == null ? "-" : ri.getString(4)) +
                        " - " +
                        (ri.getString(5) == null ? "" : ri.getString(5));
                    lblInfoRM.setText(
                        "Dari RM: " +
                        ri.getString(1) +
                        " - " +
                        ri.getString(2) +
                        " | S: " +
                        sRm +
                        " | Dx: " +
                        dg
                    );
                    lblInfoRM.setToolTipText(lblInfoRM.getText());
                } else {
                    lblInfoRM.setText("");
                }
            } catch (Exception ex) {
                lblInfoRM.setText("");
            }
            loadPaketTerpakai(k, id);
            loadPaketAktif(k, id);
            hitung();
        } catch (Exception e) {}
    }

    boolean isPaketPSA(String kode) {
        return "PSA01".equals(kode) || "PSA02".equals(kode) || "PSA03".equals(kode) || "PSA04".equals(kode);
    }

    int hitungTotalModel() {
        int totalJasa = 0;
        for (int i = 0; i < mT.getRowCount(); i++) totalJasa += Integer.parseInt(mT.getValueAt(i, 3).toString());
        int totalProduk = 0;
        for (int i = 0; i < mP.getRowCount(); i++) totalProduk += Integer.parseInt(mP.getValueAt(i, 3).toString());
        int sub = totalJasa + totalProduk;
        return sub - sub * getDiskonPersen() / 100;
    }

    void refreshLabelPaket() {
        if (mPaketKunjungan.isEmpty()) {
            lblPaketPSA.setText("Paket yang dipakai pada kunjungan ini: tidak ada");
            return;
        }
        StringBuilder sb = new StringBuilder("Dipakai pada kunjungan ini: ");
        for (int i = 0; i < mPaketKunjungan.size(); i++) {
            if (i > 0) sb.append("; ");
            PaketPSA x = mPaketKunjungan.get(i);
            sb.append(x.kode).append(" gigi ").append(x.gigi).append(" (kunjungan ")
                .append(x.jumlahPakai).append("/").append(x.totalKunjungan).append(")");
        }
        lblPaketPSA.setText(sb.toString());
    }

    void pakaiPaketTerpilih() {
        PaketPSA p = (PaketPSA) cPaketPSA.getSelectedItem();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Pasien ini tidak memiliki paket PSA aktif dengan sisa kunjungan.");
            return;
        }
        for (int i = 0; i < mPaketKunjungan.size(); i++) {
            if (mPaketKunjungan.get(i).id == p.id) {
                JOptionPane.showMessageDialog(this, "Paket ini sudah dipilih untuk kunjungan ini.");
                return;
            }
        }
        if (p.jumlahPakai >= p.totalKunjungan) {
            JOptionPane.showMessageDialog(this, "Jatah kunjungan paket ini sudah habis.");
            return;
        }
        mPaketKunjungan.addElement(new PaketPSA(p.id, p.kode, p.nama, p.gigi, p.jumlahPakai + 1, p.totalKunjungan));
        refreshLabelPaket();
        loadPaketAktifUntukKunjungan();
    }

    void hapusPaketTerpilih() {
        int index = lsPaketKunjungan.getSelectedIndex();
        if (index < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pemakaian paket yang akan dibatalkan.");
            return;
        }
        if (mPaketKunjungan.get(index).tersimpan) {
            JOptionPane.showMessageDialog(this, "Pemakaian paket yang sudah disimpan tidak dapat dibatalkan dari form ini agar riwayat kunjungan tetap utuh.");
            return;
        }
        mPaketKunjungan.remove(index);
        refreshLabelPaket();
        loadPaketAktifUntukKunjungan();
    }

    void loadPaketAktifUntukKunjungan() {
        int id = getId();
        if (id < 0) return;
        try (Connection k = Koneksi.getConnection()) {
            if (k != null) loadPaketAktif(k, id);
        } catch (Exception ex) {}
    }

    void loadPaketTerpakai(Connection k, int idKunjungan) {
        mPaketKunjungan.clear();
        try (PreparedStatement p = k.prepareStatement(
            "SELECT pp.id_paket,pp.kode_layanan,l.nama_layanan,pp.no_gigi,pp.total_kunjungan,pk.urutan_kunjungan FROM paket_kunjungan pk JOIN paket_perawatan pp ON pp.id_paket=pk.id_paket JOIN layanan l ON l.kode_layanan=pp.kode_layanan WHERE pk.id_kunjungan=? ORDER BY pp.id_paket"
        )) {
            p.setInt(1, idKunjungan);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) mPaketKunjungan.addElement(new PaketPSA(
                    r.getInt(1), r.getString(2), r.getString(3), r.getString(4), r.getInt(6), r.getInt(5), true
                ));
            }
            refreshLabelPaket();
        } catch (Exception ex) {
            lblPaketPSA.setText("Fitur paket belum siap. Jalankan database/patch_paket_psa.sql.");
        }
    }

    void loadPaketAktif(Connection k, int idKunjungan) {
        cPaketPSA.removeAllItems();
        try (PreparedStatement p = k.prepareStatement(
            "SELECT pp.id_paket,pp.kode_layanan,l.nama_layanan,pp.no_gigi,pp.total_kunjungan,(SELECT COUNT(*) FROM paket_kunjungan px WHERE px.id_paket=pp.id_paket) FROM paket_perawatan pp JOIN layanan l ON l.kode_layanan=pp.kode_layanan JOIN kunjungan kj ON kj.no_rm=pp.no_rm WHERE kj.id_kunjungan=? AND pp.status='Aktif' ORDER BY pp.id_paket"
        )) {
            p.setInt(1, idKunjungan);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    int packageId = r.getInt(1), used = r.getInt(6), total = r.getInt(5);
                    boolean selectedHere = false;
                    for (int i = 0; i < mPaketKunjungan.size(); i++) if (mPaketKunjungan.get(i).id == packageId) selectedHere = true;
                    if (!selectedHere && used < total) cPaketPSA.addItem(new PaketPSA(
                        packageId, r.getString(2), r.getString(3), r.getString(4), used, total
                    ));
                }
            }
        } catch (Exception ex) {
            cPaketPSA.removeAllItems();
            if (lblPaketPSA.getText().indexOf("patch_paket_psa.sql") < 0) lblPaketPSA.setText("Fitur paket belum siap. Jalankan database/patch_paket_psa.sql.");
        }
    }

    boolean adaPaketAktif(Connection k, int idKunjungan, String gigi) throws SQLException {
        try (PreparedStatement p = k.prepareStatement(
            "SELECT COUNT(*) FROM paket_perawatan pp JOIN kunjungan kj ON kj.no_rm=pp.no_rm WHERE kj.id_kunjungan=? AND pp.no_gigi=? AND pp.status='Aktif'"
        )) {
            p.setInt(1, idKunjungan);
            p.setString(2, gigi);
            try (ResultSet r = p.executeQuery()) {
                return r.next() && r.getInt(1) > 0;
            }
        }
    }

    void simpanPaketKunjungan(Connection k, int idKunjungan) throws SQLException {
        Set<Integer> dipilih = new HashSet<>();
        for (int i = 0; i < mPaketKunjungan.size(); i++) dipilih.add(mPaketKunjungan.get(i).id);
        Set<Integer> sudahTersimpan = new HashSet<>();
        try (PreparedStatement p = k.prepareStatement("SELECT id_paket FROM paket_kunjungan WHERE id_kunjungan=?")) {
            p.setInt(1, idKunjungan);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) sudahTersimpan.add(r.getInt(1));
            }
        }
        if (!dipilih.containsAll(sudahTersimpan)) {
            throw new SQLException("Pemakaian paket yang sudah tersimpan tidak dapat dihapus agar riwayat perawatan tetap utuh.");
        }
        String noRm;
        try (PreparedStatement p = k.prepareStatement("SELECT no_rm FROM kunjungan WHERE id_kunjungan=?")) {
            p.setInt(1, idKunjungan);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) throw new SQLException("Data kunjungan tidak ditemukan.");
                noRm = r.getString(1);
            }
        }
        Set<Integer> perluUpdate = new HashSet<>();
        for (Integer packageId : dipilih) {
            if (sudahTersimpan.contains(packageId)) continue;
            int total;
            try (PreparedStatement p = k.prepareStatement("SELECT no_rm,total_kunjungan,status FROM paket_perawatan WHERE id_paket=? FOR UPDATE")) {
                p.setInt(1, packageId);
                try (ResultSet r = p.executeQuery()) {
                    if (!r.next()) throw new SQLException("Paket PSA tidak ditemukan.");
                    if (!noRm.equals(r.getString(1))) throw new SQLException("Paket ini milik pasien lain.");
                    total = r.getInt(2);
                    if (!"Aktif".equals(r.getString(3))) throw new SQLException("Paket ini sudah selesai.");
                }
            }
            int used;
            try (PreparedStatement p = k.prepareStatement("SELECT COUNT(*) FROM paket_kunjungan WHERE id_paket=?")) {
                p.setInt(1, packageId);
                try (ResultSet r = p.executeQuery()) { used = r.next() ? r.getInt(1) : 0; }
            }
            if (used >= total) throw new SQLException("Jatah kunjungan paket sudah habis.");
            try (PreparedStatement p = k.prepareStatement("INSERT INTO paket_kunjungan(id_paket,id_kunjungan,urutan_kunjungan) VALUES(?,?,?)")) {
                p.setInt(1, packageId);
                p.setInt(2, idKunjungan);
                p.setInt(3, used + 1);
                p.executeUpdate();
            }
            perluUpdate.add(packageId);
        }
        for (Integer packageId : perluUpdate) {
            try (PreparedStatement p = k.prepareStatement(
                "UPDATE paket_perawatan SET status=IF((SELECT COUNT(*) FROM paket_kunjungan WHERE id_paket=?)>=total_kunjungan,'Selesai','Aktif') WHERE id_paket=?"
            )) {
                p.setInt(1, packageId);
                p.setInt(2, packageId);
                p.executeUpdate();
            }
        }
    }

    void simpanSemua() {
        int id = getId();
        if (id == -1) {
            JOptionPane.showMessageDialog(this, "Tidak ada kunjungan!");
            return;
        }
        if (mT.getRowCount() == 0 && mP.getRowCount() == 0 && mPaketKunjungan.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tindakan, Produk, dan pemakaian paket kosong! Isi salah satu.");
            return;
        }
        int persen = getDiskonPersen();
        String dket = tDiskonKet.getText().trim();
        try (Connection k = Koneksi.getConnection()) {
            if (k == null) return;
            k.setAutoCommit(false);
            Set<String> paketGigiDalamTagihan = new HashSet<>();
            for (int i = 0; i < mT.getRowCount(); i++) {
                String disp = mT.getValueAt(i, 0).toString();
                String kode = mL_Tind.get(disp);
                if (kode == null) kode = disp.split(" - ")[0];
                String gigi = mT.getValueAt(i, 1).toString();
                if (isPaketPSA(kode)) {
                    if (!paketGigiDalamTagihan.add(gigi)) throw new SQLException("Hanya satu paket PSA yang dapat ditagihkan untuk gigi " + gigi + " dalam satu kunjungan.");
                    if (adaPaketAktif(k, id, gigi)) {
                        throw new SQLException("Gigi " + gigi + " masih memiliki paket PSA aktif. Gunakan paket tersebut, jangan masukkan biaya paket lagi.");
                    }
                }
            }
            k
                .prepareStatement(
                    "DELETE t FROM tindakan_kunjungan t JOIN layanan l ON t.kode_layanan=l.kode_layanan WHERE t.id_kunjungan=" +
                    id +
                    " AND (l.kategori IS NULL OR l.kategori NOT IN ('Produk','Obat'))"
                )
                .executeUpdate();
            for (int i = 0; i < mT.getRowCount(); i++) {
                String disp = mT.getValueAt(i, 0).toString();
                String kode = mL_Tind.get(disp);
                if (kode == null) kode = disp.split(" - ")[0];
                String gigi = mT.getValueAt(i, 1).toString();
                String ket = mT.getValueAt(i, 2).toString();
                int tarif = Integer.parseInt(mT.getValueAt(i, 3).toString());
                try {
                    PreparedStatement p = k.prepareStatement(
                        "INSERT INTO tindakan_kunjungan(id_kunjungan,kode_layanan,no_gigi,tarif,jumlah,keterangan) VALUES(?,?,?,?,1,?)"
                    );
                    p.setInt(1, id);
                    p.setString(2, kode);
                    p.setString(3, gigi);
                    p.setInt(4, tarif);
                    p.setString(5, ket);
                    p.executeUpdate();
                } catch (Exception ex) {
                    PreparedStatement p2 = k.prepareStatement(
                        "INSERT INTO tindakan_kunjungan(id_kunjungan,kode_layanan,no_gigi,tarif) VALUES(?,?,?,?)"
                    );
                    p2.setInt(1, id);
                    p2.setString(2, kode);
                    p2.setString(3, gigi);
                    p2.setInt(4, tarif);
                    p2.executeUpdate();
                }
            }
            k
                .prepareStatement(
                    "DELETE t FROM tindakan_kunjungan t JOIN layanan l ON t.kode_layanan=l.kode_layanan WHERE t.id_kunjungan=" +
                    id +
                    " AND l.kategori IN ('Produk','Obat')"
                )
                .executeUpdate();
            for (int i = 0; i < mP.getRowCount(); i++) {
                String disp = mP.getValueAt(i, 0).toString();
                String kode = mL_Prod.get(disp);
                if (kode == null) kode = disp.split(" - ")[0];
                int qty = Integer.parseInt(mP.getValueAt(i, 1).toString());
                int hr = Integer.parseInt(mP.getValueAt(i, 2).toString());
                try {
                    PreparedStatement p = k.prepareStatement(
                        "INSERT INTO tindakan_kunjungan(id_kunjungan,kode_layanan,no_gigi,tarif,jumlah,keterangan) VALUES(?,?,?,?,?,?)"
                    );
                    p.setInt(1, id);
                    p.setString(2, kode);
                    p.setString(3, "-");
                    p.setInt(4, hr);
                    p.setInt(5, qty);
                    p.setString(6, "");
                    p.executeUpdate();
                } catch (Exception ex) {
                    PreparedStatement p2 = k.prepareStatement(
                        "INSERT INTO tindakan_kunjungan(id_kunjungan,kode_layanan,no_gigi,tarif,jumlah) VALUES(?,?,?,?,?)"
                    );
                    p2.setInt(1, id);
                    p2.setString(2, kode);
                    p2.setString(3, "-");
                    p2.setInt(4, hr);
                    p2.setInt(5, qty);
                    p2.executeUpdate();
                }
            }
            simpanPaketKunjungan(k, id);
            int totalTagihan = hitungTotalModel();
            boolean paketGratis = !mPaketKunjungan.isEmpty() && totalTagihan == 0;
            String statusKunjungan = paketGratis ? "Selesai" : "Menunggu bayar";
            try {
                PreparedStatement up = k.prepareStatement(
                    "UPDATE kunjungan SET diskon_persen=?, diskon_ket=?, status=? WHERE id_kunjungan=?"
                );
                up.setInt(1, persen);
                up.setString(2, dket);
                up.setString(3, statusKunjungan);
                up.setInt(4, id);
                up.executeUpdate();
            } catch (Exception ex) {
                PreparedStatement up = k.prepareStatement("UPDATE kunjungan SET status=? WHERE id_kunjungan=?");
                up.setString(1, statusKunjungan);
                up.setInt(2, id);
                up.executeUpdate();
            }
            k.commit();
            for (int i = 0; i < mPaketKunjungan.size(); i++) mPaketKunjungan.get(i).tersimpan = true;
            if (paketGratis) {
                JOptionPane.showMessageDialog(this, "Pemakaian paket tersimpan. Tidak ada biaya tambahan, kunjungan ditandai selesai tanpa pembayaran ulang.");
                loadKunj();
            } else {
                JOptionPane.showMessageDialog(this, "Tersimpan! " + lGrand.getText() + " (Diskon " + persen + "%)");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan tindakan/paket: " + e.getMessage() + "\nPastikan database sudah menjalankan database/patch_paket_psa.sql.");
        }
    }

}
