package com.mycompany.sistemgajifx.controller;

import com.mycompany.sistemgajifx.view.FrameDetailFX;
import com.mycompany.sistemgajifx.view.FrameUtamaFX;
import com.mycompany.sistemgajifx.model.Freelance;
import com.mycompany.sistemgajifx.model.Jabatan;
import com.mycompany.sistemgajifx.model.Karyawan;
import com.mycompany.sistemgajifx.model.KaryawanTetap;
import com.mycompany.sistemgajifx.model.Tunjangan;
import javafx.application.Application;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Class pengontrol utama (Controller) dalam arsitektur aplikasi MVC.
 * Bertanggung jawab untuk menginisialisasi sistem, menyimpan struktur data inti (Model), 
 * mengelola operasi penambahan maupun penghapusan data pegawai, serta mengatur alur 
 * navigasi (routing) antar antarmuka pengguna (View).
 */
public class MainFX extends Application {
    
    /** Jendela atau bingkai utama aplikasi JavaFX yang menampung seluruh tampilan. */
    private Stage primaryStage;
    
    /** Struktur data koleksi yang menyimpan daftar seluruh karyawan terdaftar di perusahaan. */
    private List<Karyawan> listKaryawan = new ArrayList<>();

    /**
     * Method daur hidup (lifecycle) utama JavaFX yang dieksekusi setelah inisialisasi aplikasi.
     * Bertugas mengatur judul jendela utama, memuat data awal karyawan, dan menampilkan layar utama.
     * 
     * @param primaryStage Objek Stage utama yang disediakan oleh runtime JavaFX.
     */
    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Aplikasi Penggajian JavaFX");
        
        inisialisasiData();
        bukaFrameUtama(); 
        
        primaryStage.show();
    }

    /**
     * Mengisi 10 data awal karyawan yang bervariasi (6 Karyawan Tetap dan 4 Freelance)
     * lengkap dengan tanggal masuk perusahaan yang menentukan siklus tanggal penggajian masing-masing.
     */
    private void inisialisasiData() {
        Jabatan jabManagerIT = new Jabatan("Manager IT", 12000000);
        Jabatan jabSeniorDev = new Jabatan("Senior Backend Programmer", 8500000);
        Jabatan jabFrontend = new Jabatan("Frontend Developer", 6500000);
        Jabatan jabStaffHRD = new Jabatan("Staff HRD", 5000000);
        Jabatan jabManagerHRD = new Jabatan("Manager HRD", 9500000);
        Jabatan jabFinance = new Jabatan("Staff Finance & Payroll", 6000000);
        Jabatan jabFreelanceProg = new Jabatan("Freelance Programmer", 0);
        Jabatan jabFreelanceUI = new Jabatan("Freelance UI/UX Designer", 0);
        Jabatan jabFreelanceContent = new Jabatan("Freelance Content Writer", 0);

        // 6 Karyawan Tetap dengan variasi tanggal masuk perusahaan
        listKaryawan.add(new KaryawanTetap("T-01", "Budi Santoso", jabManagerIT, new Tunjangan(7), LocalDate.of(2019, 5, 10)));
        listKaryawan.add(new KaryawanTetap("T-02", "Andi Pratama", jabStaffHRD, new Tunjangan(2), LocalDate.of(2024, 3, 25)));
        listKaryawan.add(new KaryawanTetap("T-03", "Citra Lestari", jabSeniorDev, new Tunjangan(4), LocalDate.of(2022, 8, 5)));
        listKaryawan.add(new KaryawanTetap("T-04", "Dimas Anggara", jabManagerHRD, new Tunjangan(6), LocalDate.of(2020, 1, 15)));
        listKaryawan.add(new KaryawanTetap("T-05", "Eka Putri", jabFinance, new Tunjangan(3), LocalDate.of(2023, 11, 28)));
        listKaryawan.add(new KaryawanTetap("T-06", "Fajar Nugroho", jabFrontend, new Tunjangan(0), LocalDate.of(2026, 9, 2)));

        // 4 Karyawan Freelance dengan variasi tanggal mulai kontrak dan catatan jam kerja
        Freelance f1 = new Freelance("F-01", "Siti Aminah", jabFreelanceProg, 120000, LocalDate.of(2026, 6, 12));
        f1.tambahJamKerjaHarian(8);
        f1.tambahJamKerjaHarian(7);

        Freelance f2 = new Freelance("F-02", "Gita Gutawa", jabFreelanceUI, 100000, LocalDate.of(2026, 7, 20));
        f2.tambahJamKerjaHarian(6);
        f2.tambahJamKerjaHarian(8);
        f2.tambahJamKerjaHarian(5);

        Freelance f3 = new Freelance("F-03", "Hendra Wijaya", jabFreelanceProg, 150000, LocalDate.of(2026, 10, 1));
        f3.tambahJamKerjaHarian(8);

        Freelance f4 = new Freelance("F-04", "Indah Permata", jabFreelanceContent, 75000, LocalDate.of(2026, 8, 18));
        f4.tambahJamKerjaHarian(4);
        f4.tambahJamKerjaHarian(6);

        listKaryawan.add(f1);
        listKaryawan.add(f2);
        listKaryawan.add(f3);
        listKaryawan.add(f4);
    }

    /**
     * Mengambil seluruh data karyawan yang tersimpan di dalam memori sistem.
     * 
     * @return List yang berisi objek-objek turunan dari abstract class Karyawan.
     */
    public List<Karyawan> getListKaryawan() {
        return listKaryawan;
    }

    /**
     * Menambahkan entitas karyawan baru ke dalam daftar memori aplikasi.
     * 
     * @param karyawan Objek Karyawan (KaryawanTetap atau Freelance) yang akan disimpan.
     */
    public void tambahKaryawan(Karyawan karyawan) {
        listKaryawan.add(karyawan);
    }

    /**
     * Menghapus entitas karyawan terpilih dari daftar memori aplikasi.
     * 
     * @param karyawan Objek Karyawan yang akan dihapus dari sistem.
     */
    public void hapusKaryawan(Karyawan karyawan) {
        listKaryawan.remove(karyawan);
    }

    /**
     * Memuat dan menampilkan halaman antarmuka utama (Dashboard dan Direktori Karyawan).
     * Mengganti Scene aktif pada primaryStage dengan Scene milik FrameUtamaFX.
     */
    public void bukaFrameUtama() {
        FrameUtamaFX frameUtama = new FrameUtamaFX(this);
        primaryStage.setScene(frameUtama.getScene());
    }

    /**
     * Memuat dan menampilkan halaman rincian slip gaji untuk karyawan yang dipilih.
     * Mengganti Scene aktif pada primaryStage dengan Scene milik FrameDetailFX.
     * 
     * @param karyawanTerpilih Objek Karyawan spesifik yang akan ditampilkan rincian gajinya.
     */
    public void bukaFrameDetail(Karyawan karyawanTerpilih) {
        FrameDetailFX frameDetail = new FrameDetailFX(this, karyawanTerpilih);
        primaryStage.setScene(frameDetail.getScene());
    }

    /**
     * Method utama bawaan JavaFX untuk meluncurkan lifecycle aplikasi GUI.
     * 
     * @param args Argumen baris perintah (command line arguments).
     */
    public static void main(String[] args) {
        launch(args);
    }
}