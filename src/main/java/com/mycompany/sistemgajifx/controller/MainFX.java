package com.mycompany.sistemgajifx.controller;

import com.mycompany.sistemgajifx.view.FrameDetailFX;
import com.mycompany.sistemgajifx.view.FrameUtamaFX;
import com.mycompany.sistemgajifx.model.*;
import javafx.application.Application;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * Class pengontrol utama (Controller) dalam arsitektur aplikasi MVC.
 * Mengelola entitas Perusahaan, daftar Departemen, daftar Karyawan aktif,
 * log Riwayat Pembayaran Gaji, log Riwayat Karyawan Berhenti/Pensiun,
 * serta navigasi antar tampilan (View).
 */
public class MainFX extends Application {
    
    /** Jendela utama aplikasi JavaFX. */
    private Stage primaryStage;

    /** Entitas korporasi utama yang menaungi seluruh departemen. */
    private Perusahaan perusahaan;

    /** Daftar departemen yang beroperasi di perusahaan. */
    private List<Departemen> listDepartemen = new ArrayList<>();
    
    /** Daftar seluruh karyawan aktif yang terdaftar di perusahaan. */
    private List<Karyawan> listKaryawan = new ArrayList<>();

    /** Daftar log riwayat pencairan gaji yang telah dibayarkan. */
    private List<RiwayatGaji> listRiwayatGaji = new ArrayList<>();

    /** Daftar log riwayat karyawan yang berhenti, resign, atau pensiun. */
    private List<RiwayatResign> listRiwayatResign = new ArrayList<>();

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Aplikasi Penggajian JavaFX - PT Maju Bersama");
        
        inisialisasiData();
        bukaFrameUtama(); 
        
        primaryStage.show();
    }

    /**
     * Menginisialisasi struktur organisasi (Perusahaan & Departemen), 10 data awal karyawan aktif,
     * serta contoh awal log riwayat penggajian dan riwayat karyawan berhenti/pensiun.
     */
    private void inisialisasiData() {
        perusahaan = new Perusahaan("PT Maju Bersama");

        Departemen deptIT = new Departemen("IT & Product");
        Departemen deptHRD = new Departemen("HRD");
        Departemen deptFinance = new Departemen("Finance");
        Departemen deptMarketing = new Departemen("Marketing");

        listDepartemen.add(deptIT);
        listDepartemen.add(deptHRD);
        listDepartemen.add(deptFinance);
        listDepartemen.add(deptMarketing);

        for (Departemen d : listDepartemen) {
            perusahaan.tambahDepartemen(d);
        }

        Jabatan jabManagerIT = new Jabatan("Manager IT", 12000000);
        Jabatan jabSeniorDev = new Jabatan("Senior Backend Programmer", 8500000);
        Jabatan jabFrontend = new Jabatan("Frontend Developer", 6500000);
        Jabatan jabStaffHRD = new Jabatan("Staff HRD", 5000000);
        Jabatan jabManagerHRD = new Jabatan("Manager HRD", 9500000);
        Jabatan jabFinance = new Jabatan("Staff Finance & Payroll", 6000000);
        Jabatan jabFreelanceProg = new Jabatan("Freelance Programmer", 0);
        Jabatan jabFreelanceUI = new Jabatan("Freelance UI/UX Designer", 0);
        Jabatan jabFreelanceContent = new Jabatan("Freelance Content Writer", 0);

        // 6 Karyawan Tetap
        tambahKaryawan(new KaryawanTetap("T-01", "Budi Santoso", jabManagerIT, deptIT, LocalDate.of(2019, 5, 10)));
        tambahKaryawan(new KaryawanTetap("T-02", "Andi Pratama", jabStaffHRD, deptHRD, LocalDate.of(2024, 3, 25)));
        tambahKaryawan(new KaryawanTetap("T-03", "Citra Lestari", jabSeniorDev, deptIT, LocalDate.of(2022, 8, 5)));
        tambahKaryawan(new KaryawanTetap("T-04", "Dimas Anggara", jabManagerHRD, deptHRD, LocalDate.of(2020, 1, 15)));
        tambahKaryawan(new KaryawanTetap("T-05", "Eka Putri", jabFinance, deptFinance, LocalDate.of(2023, 11, 28)));
        tambahKaryawan(new KaryawanTetap("T-06", "Fajar Nugroho", jabFrontend, deptIT, LocalDate.of(2026, 9, 2)));

        // 4 Karyawan Freelance (termasuk catatan jam lintas bulan November & Desember 2026)
        Freelance f1 = new Freelance("F-01", "Siti Aminah", jabFreelanceProg, deptIT, 120000, LocalDate.of(2026, 6, 12));
        f1.tambahJamKerjaHarian(LocalDate.of(2026, 11, 20), 7);
        f1.tambahJamKerjaHarian(LocalDate.of(2026, 12, 1), 8);
        f1.tambahJamKerjaHarian(LocalDate.of(2026, 12, 2), 7);

        Freelance f2 = new Freelance("F-02", "Gita Gutawa", jabFreelanceUI, deptIT, 100000, LocalDate.of(2026, 7, 20));
        f2.tambahJamKerjaHarian(LocalDate.of(2026, 12, 1), 6);
        f2.tambahJamKerjaHarian(LocalDate.of(2026, 12, 2), 8);
        f2.tambahJamKerjaHarian(LocalDate.of(2026, 12, 3), 5);

        Freelance f3 = new Freelance("F-03", "Hendra Wijaya", jabFreelanceProg, deptIT, 150000, LocalDate.of(2026, 10, 1));
        f3.tambahJamKerjaHarian(LocalDate.of(2026, 12, 2), 8);

        Freelance f4 = new Freelance("F-04", "Indah Permata", jabFreelanceContent, deptMarketing, 75000, LocalDate.of(2026, 8, 18));
        f4.tambahJamKerjaHarian(LocalDate.of(2026, 11, 15), 5);
        f4.tambahJamKerjaHarian(LocalDate.of(2026, 12, 1), 4);
        f4.tambahJamKerjaHarian(LocalDate.of(2026, 12, 4), 6);

        tambahKaryawan(f1);
        tambahKaryawan(f2);
        tambahKaryawan(f3);
        tambahKaryawan(f4);

        // Contoh awal Log Riwayat Pembayaran Gaji (Periode November 2026)
        Karyawan kBudi = listKaryawan.get(0);
        Karyawan kCitra = listKaryawan.get(2);
        listRiwayatGaji.add(new RiwayatGaji("PAY-202611-001", kBudi, YearMonth.of(2026, 11), LocalDate.of(2026, 11, 1), kBudi.hitungGaji()));
        listRiwayatGaji.add(new RiwayatGaji("PAY-202611-002", kCitra, YearMonth.of(2026, 11), LocalDate.of(2026, 11, 1), kCitra.hitungGaji()));

        // Contoh awal Log Riwayat Karyawan Berhenti / Pensiun
        Karyawan mantan1 = new KaryawanTetap("T-00", "Rudi Hartono", new Jabatan("Senior Accountant", 8000000), deptFinance, LocalDate.of(2016, 4, 10));
        listRiwayatResign.add(new RiwayatResign(mantan1, LocalDate.of(2026, 10, 31), "Pensiun Normal"));
    }

    /** @return Objek Perusahaan utama. */
    public Perusahaan getPerusahaan() { return perusahaan; }

    /** @return Daftar seluruh Departemen di perusahaan. */
    public List<Departemen> getListDepartemen() { return listDepartemen; }

    /** @return Daftar seluruh karyawan aktif. */
    public List<Karyawan> getListKaryawan() { return listKaryawan; }

    /** @return Daftar log riwayat pembayaran gaji. */
    public List<RiwayatGaji> getListRiwayatGaji() { return listRiwayatGaji; }

    /** @return Daftar log riwayat karyawan berhenti/pensiun. */
    public List<RiwayatResign> getListRiwayatResign() { return listRiwayatResign; }

    /**
     * Menambahkan karyawan baru ke daftar perusahaan dan mendaftarkannya ke dalam departemen terkait.
     * 
     * @param karyawan Objek Karyawan yang akan ditambahkan.
     */
    public void tambahKaryawan(Karyawan karyawan) {
        listKaryawan.add(karyawan);
        if (karyawan.getDepartemen() != null) {
            karyawan.getDepartemen().tambahKaryawan(karyawan);
        }
    }

    /**
     * Memperbarui penempatan departemen karyawan apabila diubah melalui form Edit.
     * 
     * @param karyawan Objek Karyawan yang diedit.
     * @param deptLama Departemen sebelumnya.
     * @param deptBaru Departemen tujuan yang baru.
     */
    public void pindahDepartemen(Karyawan karyawan, Departemen deptLama, Departemen deptBaru) {
        if (deptLama != null && deptLama != deptBaru) {
            deptLama.hapusKaryawan(karyawan);
        }
        karyawan.setDepartemen(deptBaru);
        if (deptBaru != null && !deptBaru.getDaftarKaryawan().contains(karyawan)) {
            deptBaru.tambahKaryawan(karyawan);
        }
    }

    /**
     * Memberhentikan/menghapus karyawan dari daftar aktif sekaligus mencatatnya 
     * secara otomatis ke dalam log RiwayatResign.
     * 
     * @param karyawan   Objek Karyawan yang diberhentikan.
     * @param keterangan Alasan berhenti/pensiun.
     */
    public void berhentikanKaryawan(Karyawan karyawan, String keterangan) {
        listRiwayatResign.add(0, new RiwayatResign(karyawan, LocalDate.now(), keterangan));
        listKaryawan.remove(karyawan);
        if (karyawan.getDepartemen() != null) {
            karyawan.getDepartemen().hapusKaryawan(karyawan);
        }
    }

    /**
     * Mengecek apakah karyawan tertentu sudah menerima pencairan gaji pada periode (bulan & tahun) tertentu.
     */
    public boolean sudahDibayarPeriodeIni(Karyawan karyawan, YearMonth periode) {
        for (RiwayatGaji r : listRiwayatGaji) {
            if (r.getIdKaryawan().equals(karyawan.getId()) && r.getPeriode().equals(periode)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Mencatat transaksi pencairan gaji baru ke dalam log riwayat pembayaran gaji.
     * Menolak pencatatan jika karyawan sudah pernah dibayarkan pada bulan dan tahun yang sama.
     */
    public RiwayatGaji catatPembayaranGaji(Karyawan karyawan, YearMonth periode, LocalDate tanggalBayar) {
        if (sudahDibayarPeriodeIni(karyawan, periode)) {
            throw new IllegalStateException(
                "Gaji untuk " + karyawan.getNama() + " pada periode " +
                periode.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy", java.util.Locale.forLanguageTag("id-ID"))) +
                " sudah pernah dicatat sebelumnya!"
            );
        }
        String nomorTrx = String.format("PAY-%d%02d-%03d", periode.getYear(), periode.getMonthValue(), listRiwayatGaji.size() + 1);
        RiwayatGaji logBaru = new RiwayatGaji(nomorTrx, karyawan, periode, tanggalBayar, karyawan.hitungGaji());
        listRiwayatGaji.add(0, logBaru);
        return logBaru;
    }

    /** Menampilkan halaman utama (FrameUtamaFX). */
    public void bukaFrameUtama() {
        FrameUtamaFX frameUtama = new FrameUtamaFX(this);
        primaryStage.setScene(frameUtama.getScene());
    }

    /**
     * Menampilkan halaman rincian slip gaji (FrameDetailFX).
     * @param karyawanTerpilih Karyawan yang dipilih pengguna.
     */
    public void bukaFrameDetail(Karyawan karyawanTerpilih) {
        FrameDetailFX frameDetail = new FrameDetailFX(this, karyawanTerpilih);
        primaryStage.setScene(frameDetail.getScene());
    }

    /**
     * Entry point aplikasi JavaFX.
     * @param args Argumen baris perintah.
     */
    public static void main(String[] args) {
        launch(args);
    }
}