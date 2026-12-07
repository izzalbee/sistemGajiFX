package com.mycompany.sistemgajifx.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Class model yang menyimpan log arsip karyawan yang telah berhenti, resign, atau pensiun.
 * Data otomatis dicatat saat pegawai dihapus dari daftar karyawan aktif perusahaan.
 */
public class RiwayatResign {

    /** ID unik mantan karyawan. */
    private String idKaryawan;

    /** Nama lengkap mantan karyawan. */
    private String namaKaryawan;

    /** Nama jabatan terakhir yang diemban. */
    private String jabatanTerakhir;

    /** Nama departemen terakhir tempat bekerja. */
    private String departemen;

    /** Tanggal awal masuk perusahaan. */
    private LocalDate tanggalMasuk;

    /** Tanggal resmi berhenti atau pensiun. */
    private LocalDate tanggalBerhenti;

    /** Total masa kerja dalam satuan tahun penuh. */
    private int masaKerjaTahun;

    /** Alasan atau kategori pemberhentian (misal: "Resign", "Pensiun", "Kontrak Selesai"). */
    private String keterangan;

    /** Formatter tanggal standar Indonesia. */
    private static final DateTimeFormatter FORMATTER_ID =
            DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("id-ID"));

    /**
     * Constructor untuk membentuk arsip riwayat karyawan berhenti/pensiun.
     *
     * @param karyawan        Objek Karyawan yang diberhentikan/dihapus dari daftar aktif.
     * @param tanggalBerhenti Tanggal efektif berhenti/pensiun.
     * @param keterangan      Alasan pemberhentian (Resign / Pensiun / Kontrak Selesai).
     */
    public RiwayatResign(Karyawan karyawan, LocalDate tanggalBerhenti, String keterangan) {
        this.idKaryawan = karyawan.getId();
        this.namaKaryawan = karyawan.getNama();
        this.jabatanTerakhir = karyawan.getJabatan().getNamaJabatan();
        this.departemen = karyawan.getDepartemen() != null ? karyawan.getDepartemen().getNamaDepartemen() : "-";
        this.tanggalMasuk = karyawan.getTanggalMasuk();
        this.tanggalBerhenti = tanggalBerhenti;
        this.masaKerjaTahun = karyawan.getMasaKerja();
        this.keterangan = keterangan;
    }

    /** @return ID mantan karyawan. */
    public String getIdKaryawan() { return idKaryawan; }

    /** @return Nama lengkap mantan karyawan. */
    public String getNamaKaryawan() { return namaKaryawan; }

    /** @return Jabatan terakhir karyawan. */
    public String getJabatanTerakhir() { return jabatanTerakhir; }

    /** @return Nama departemen terakhir. */
    public String getDepartemen() { return departemen; }

    /** @return Tanggal masuk terformat. */
    public String getTanggalMasukFormatted() { return tanggalMasuk.format(FORMATTER_ID); }

    /** @return Tanggal berhenti terformat. */
    public String getTanggalBerhentiFormatted() { return tanggalBerhenti.format(FORMATTER_ID); }

    /** @return Total masa kerja dalam tahun. */
    public int getMasaKerjaTahun() { return masaKerjaTahun; }

    /** @return Keterangan alasan berhenti/pensiun. */
    public String getKeterangan() { return keterangan; }
}