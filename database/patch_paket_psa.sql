-- Tracking paket PSA sekali bayar (PSA01-PSA04).
-- Import file ini ke database db_klinik_gigi yang sudah ada sebelum memakai fitur paket.

CREATE TABLE IF NOT EXISTS `paket_perawatan` (
  `id_paket` int(11) NOT NULL AUTO_INCREMENT,
  `no_rm` varchar(10) NOT NULL,
  `kode_layanan` varchar(10) NOT NULL,
  `no_gigi` varchar(5) NOT NULL,
  `total_kunjungan` int(11) NOT NULL DEFAULT 3,
  `id_kunjungan_mulai` int(11) NOT NULL,
  `no_kuitansi` varchar(25) NOT NULL,
  `tarif_paket` int(11) NOT NULL DEFAULT 0,
  `status` enum('Aktif','Selesai') NOT NULL DEFAULT 'Aktif',
  `tanggal_mulai` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_paket`),
  KEY `idx_paket_pasien_status` (`no_rm`,`status`),
  KEY `idx_paket_gigi` (`no_gigi`),
  KEY `idx_paket_kunjungan_mulai` (`id_kunjungan_mulai`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `paket_kunjungan` (
  `id_paket` int(11) NOT NULL,
  `id_kunjungan` int(11) NOT NULL,
  `urutan_kunjungan` int(11) NOT NULL DEFAULT 1,
  `tanggal_pakai` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_paket`,`id_kunjungan`),
  KEY `idx_paket_kunjungan_kunjungan` (`id_kunjungan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
