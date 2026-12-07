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

    /**
     * Menginisialisasi dan menampilkan jendela utama aplikasi JavaFX saat pertama kali dijalankan.
     *
     * @param primaryStage Stage utama yang disediakan oleh runtime JavaFX.
     */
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
     * 10 data awal log riwayat penggajian (History), serta 10 data awal arsip Riwayat Karyawan.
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

        // 6 Karyawan Tetap Aktif
        Karyawan t1 = new KaryawanTetap("T-01", "Budi Santoso", jabManagerIT, deptIT, LocalDate.of(2019, 5, 10));
        Karyawan t2 = new KaryawanTetap("T-02", "Andi Pratama", jabStaffHRD, deptHRD, LocalDate.of(2024, 3, 25));
        Karyawan t3 = new KaryawanTetap("T-03", "Citra Lestari", jabSeniorDev, deptIT, LocalDate.of(2022, 8, 5));
        Karyawan t4 = new KaryawanTetap("T-04", "Dimas Anggara", jabManagerHRD, deptHRD, LocalDate.of(2020, 1, 15));
        Karyawan t5 = new KaryawanTetap("T-05", "Eka Putri", jabFinance, deptFinance, LocalDate.of(2023, 11, 28));
        Karyawan t6 = new KaryawanTetap("T-06", "Fajar Nugroho", jabFrontend, deptIT, LocalDate.of(2026, 9, 2));

        tambahKaryawan(t1);
        tambahKaryawan(t2);
        tambahKaryawan(t3);
        tambahKaryawan(t4);
        tambahKaryawan(t5);
        tambahKaryawan(t6);

        // 4 Karyawan Freelance Aktif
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

        // ==================== 10 DATA AWAL HISTORY PEMBAYARAN GAJI ====================
        YearMonth okt2026 = YearMonth.of(2026, 10);
        YearMonth nov2026 = YearMonth.of(2026, 11);

        listRiwayatGaji.add(new RiwayatGaji("PAY-202611-010", f4, nov2026, LocalDate.of(2026, 11, 3), 1875000));
        listRiwayatGaji.add(new RiwayatGaji("PAY-202611-009", f2, nov2026, LocalDate.of(2026, 11, 1), 2400000));
        listRiwayatGaji.add(new RiwayatGaji("PAY-202611-008", f1, nov2026, LocalDate.of(2026, 11, 1), 3600000));
        listRiwayatGaji.add(new RiwayatGaji("PAY-202611-007", t6, nov2026, LocalDate.of(2026, 11, 2), t6.hitungGaji()));
        listRiwayatGaji.add(new RiwayatGaji("PAY-202611-006", t5, nov2026, LocalDate.of(2026, 11, 1), t5.hitungGaji()));
        listRiwayatGaji.add(new RiwayatGaji("PAY-202611-005", t4, nov2026, LocalDate.of(2026, 11, 1), t4.hitungGaji()));
        listRiwayatGaji.add(new RiwayatGaji("PAY-202611-004", t3, nov2026, LocalDate.of(2026, 11, 1), t3.hitungGaji()));
        listRiwayatGaji.add(new RiwayatGaji("PAY-202611-003", t2, nov2026, LocalDate.of(2026, 11, 4), t2.hitungGaji()));
        listRiwayatGaji.add(new RiwayatGaji("PAY-202611-002", t1, nov2026, LocalDate.of(2026, 11, 1), t1.hitungGaji()));
        listRiwayatGaji.add(new RiwayatGaji("PAY-202610-001", t1, okt2026, LocalDate.of(2026, 10, 1), t1.hitungGaji()));

        // ==================== 10 DATA AWAL RIWAYAT KARYAWAN (ARSIP) ====================
        listRiwayatResign.add(new RiwayatResign(
            new KaryawanTetap("T-00", "Rudi Hartono", new Jabatan("Senior Accountant", 8000000), deptFinance, LocalDate.of(2016, 4, 10)),
            LocalDate.of(2026, 10, 31), "Pensiun Normal"
        ));
        listRiwayatResign.add(new RiwayatResign(
            new KaryawanTetap("T-99", "Maya Sari", new Jabatan("Digital Marketing Specialist", 6500000), deptMarketing, LocalDate.of(2021, 6, 15)),
            LocalDate.of(2026, 9, 30), "Resign / Mengundurkan Diri"
        ));
        listRiwayatResign.add(new RiwayatResign(
            new Freelance("F-98", "Bagus Setiawan", new Jabatan("Freelance Mobile Developer", 0), deptIT, 130000, LocalDate.of(2025, 3, 1)),
            LocalDate.of(2026, 8, 31), "Kontrak Kerja Selesai"
        ));
        listRiwayatResign.add(new RiwayatResign(
            new KaryawanTetap("T-97", "Dewi Kartika", new Jabatan("Recruitment Specialist", 5500000), deptHRD, LocalDate.of(2022, 2, 14)),
            LocalDate.of(2026, 7, 20), "Resign / Mengundurkan Diri"
        ));
        listRiwayatResign.add(new RiwayatResign(
            new KaryawanTetap("T-96", "Hendra Gunawan", new Jabatan("Finance Manager", 11500000), deptFinance, LocalDate.of(2014, 1, 10)),
            LocalDate.of(2026, 6, 30), "Pensiun"
        ));
        listRiwayatResign.add(new RiwayatResign(
            new Freelance("F-95", "Nadia Putri", new Jabatan("Freelance Graphic Designer", 0), deptMarketing, 90000, LocalDate.of(2025, 11, 1)),
            LocalDate.of(2026, 5, 31), "Kontrak Kerja Selesai"
        ));
        listRiwayatResign.add(new RiwayatResign(
            new KaryawanTetap("T-94", "Reza Rahadian", new Jabatan("DevOps Engineer", 9000000), deptIT, LocalDate.of(2020, 9, 1)),
            LocalDate.of(2026, 4, 15), "Mutasi / Lainnya"
        ));
        listRiwayatResign.add(new RiwayatResign(
            new KaryawanTetap("T-93", "Sinta Dewi", new Jabatan("Tax & Audit Officer", 6200000), deptFinance, LocalDate.of(2023, 5, 8)),
            LocalDate.of(2026, 3, 31), "Resign / Mengundurkan Diri"
        ));
        listRiwayatResign.add(new RiwayatResign(
            new Freelance("F-92", "Kevin Sanjaya", new Jabatan("Freelance QA Tester", 0), deptIT, 85000, LocalDate.of(2025, 6, 10)),
            LocalDate.of(2026, 2, 28), "Kontrak Kerja Selesai"
        ));
        listRiwayatResign.add(new RiwayatResign(
            new KaryawanTetap("T-91", "Ratna Sari", new Jabatan("Brand Strategist", 7500000), deptMarketing, LocalDate.of(2019, 11, 12)),
            LocalDate.of(2026, 1, 31), "Resign / Mengundurkan Diri"
        ));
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
     * Mengecek apakah karyawan tertentu sudah menerima pencairan gaji pada periode (bulan dan tahun) tertentu.
     *
     * @param karyawan Objek Karyawan yang akan diperiksa status pembayarannya.
     * @param periode  Periode bulan dan tahun penggajian.
     * @return {@code true} jika gaji periode tersebut sudah dicatat, atau {@code false} jika belum.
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
     *
     * @param karyawan     Objek Karyawan penerima pembayaran gaji.
     * @param periode      Periode bulan dan tahun penggajian.
     * @param tanggalBayar Tanggal aktual pencairan gaji dilakukan.
     * @return Objek {@link RiwayatGaji} baru yang berhasil dicatat.
     * @throws IllegalStateException Jika gaji karyawan pada periode tersebut sudah pernah dibayarkan.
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

    /** Menampilkan halaman utama ({@link FrameUtamaFX}) pada jendela aplikasi. */
    public void bukaFrameUtama() {
        FrameUtamaFX frameUtama = new FrameUtamaFX(this);
        primaryStage.setScene(frameUtama.getScene());
    }

    /**
     * Menampilkan halaman rincian slip gaji ({@link FrameDetailFX}) untuk karyawan yang dipilih.
     *
     * @param karyawanTerpilih Objek Karyawan yang dipilih pengguna dari tabel direktori.
     */
    public void bukaFrameDetail(Karyawan karyawanTerpilih) {
        FrameDetailFX frameDetail = new FrameDetailFX(this, karyawanTerpilih);
        primaryStage.setScene(frameDetail.getScene());
    }

    /**
     * Entry point utama aplikasi JavaFX.
     *
     * @param args Argumen baris perintah.
     */
    public static void main(String[] args) {
        launch(args);
    }
}