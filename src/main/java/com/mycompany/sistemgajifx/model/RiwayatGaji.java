package com.mycompany.sistemgajifx.model;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Class model untuk mencatat riwayat transaksi pembayaran gaji karyawan
 * beserta status ketepatan waktu pencairan (Tepat Waktu vs Terlambat Bayar).
 */
public class RiwayatGaji {

    /** Nomor referensi unik transaksi pembayaran gaji. */
    private String idTransaksi;

    /** ID unik karyawan penerima gaji. */
    private String idKaryawan;

    /** Nama lengkap karyawan pada saat gaji dicairkan. */
    private String namaKaryawan;

    /** Nama jabatan karyawan pada saat transaksi dicatat. */
    private String jabatan;

    /** Kategori status kepegawaian ("Karyawan Tetap" atau "Freelance"). */
    private String statusPegawai;

    /** Periode bulan dan tahun penggajian. */
    private YearMonth periode;

    /** Tanggal aktual pencairan gaji dilakukan. */
    private LocalDate tanggalBayar;

    /** Jumlah nominal gaji bersih yang dibayarkan (dalam Rupiah). */
    private double nominalDibayar;

    /** Keterangan status ketepatan waktu pembayaran gaji. */
    private String catatan;

    /**
     * Constructor untuk membentuk catatan riwayat pembayaran gaji baru.
     * Status ketepatan waktu otomatis dievaluasi berdasarkan tanggal pencairan terhadap tanggal gajian seragam.
     *
     * @param idTransaksi    Nomor referensi unik transaksi pembayaran.
     * @param karyawan       Objek Karyawan yang menerima pencairan gaji.
     * @param periode        Periode bulan dan tahun penggajian.
     * @param tanggalBayar   Tanggal aktual pembayaran dilakukan.
     * @param nominalDibayar Nominal total gaji yang dibayarkan (dalam Rupiah).
     */
    public RiwayatGaji(String idTransaksi, Karyawan karyawan, YearMonth periode, LocalDate tanggalBayar, double nominalDibayar) {
        this.idTransaksi = idTransaksi;
        this.idKaryawan = karyawan.getId();
        this.namaKaryawan = karyawan.getNama();
        this.jabatan = karyawan.getJabatan().getNamaJabatan();
        this.statusPegawai = (karyawan instanceof KaryawanTetap) ? "Karyawan Tetap" : "Freelance";
        this.periode = periode;
        this.tanggalBayar = tanggalBayar;
        this.nominalDibayar = nominalDibayar;
        this.catatan = (tanggalBayar.getDayOfMonth() == Karyawan.TANGGAL_GAJIAN_BULANAN)
                ? "Tepat Waktu"
                : "Terlambat Bayar (Tgl " + tanggalBayar.getDayOfMonth() + ")";
    }

    /** @return Nomor referensi unik transaksi. */
    public String getIdTransaksi() { return idTransaksi; }

    /** @return ID unik karyawan penerima gaji. */
    public String getIdKaryawan() { return idKaryawan; }

    /** @return Nama lengkap karyawan. */
    public String getNamaKaryawan() { return namaKaryawan; }

    /** @return Nama jabatan karyawan saat pembayaran. */
    public String getJabatan() { return jabatan; }

    /** @return Status kepegawaian ("Karyawan Tetap" atau "Freelance"). */
    public String getStatusPegawai() { return statusPegawai; }

    /** @return Objek YearMonth periode penggajian. */
    public YearMonth getPeriode() { return periode; }

    /** @return Objek LocalDate tanggal pencairan gaji. */
    public LocalDate getTanggalBayar() { return tanggalBayar; }

    /** @return Nominal gaji yang dibayarkan (dalam Rupiah). */
    public double getNominalDibayar() { return nominalDibayar; }

    /** @return Catatan ketepatan waktu pencairan gaji. */
    public String getCatatan() { return catatan; }

    /**
     * Mengambil teks periode penggajian yang sudah diformat dalam bahasa Indonesia (contoh: "Desember 2026").
     *
     * @return String nama bulan dan tahun periode gaji.
     */
    public String getPeriodeFormatted() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("id-ID"));
        return periode.format(fmt);
    }

    /**
     * Mengambil teks tanggal pencairan gaji yang sudah diformat dalam bahasa Indonesia (contoh: "01 Desember 2026").
     *
     * @return String tanggal pembayaran terformat.
     */
    public String getTanggalBayarFormatted() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("id-ID"));
        return tanggalBayar.format(fmt);
    }
}