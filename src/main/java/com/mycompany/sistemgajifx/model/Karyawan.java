package com.mycompany.sistemgajifx.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Class abstract yang merepresentasikan entitas dasar Karyawan.
 * Class ini mengimplementasikan interface Penggajian serta mendefinisikan atribut umum
 * termasuk tanggal bergabung (tanggal masuk) yang menentukan jadwal pembayaran gaji.
 */
public abstract class Karyawan implements Penggajian {
    
    /** Nomor identitas unik pegawai. */
    private String id;
    
    /** Nama lengkap pegawai. */
    private String nama;
    
    /** Referensi jabatan yang diemban oleh pegawai. */
    private Jabatan jabatan;

    /** Tanggal resmi karyawan mulai masuk dan bergabung dengan perusahaan. */
    private LocalDate tanggalMasuk;

    /** Formatter standar tanggal dalam format Indonesia (contoh: "15 Januari 2024"). */
    private static final DateTimeFormatter FORMATTER_ID = 
            DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("id-ID"));

    /**
     * Constructor untuk membentuk entitas Karyawan lengkap dengan tanggal masuk.
     *
     * @param id           Nomor ID unik pegawai.
     * @param nama         Nama lengkap pegawai.
     * @param jabatan      Objek Jabatan yang mendefinisikan posisi dan gaji pokok dasar.
     * @param tanggalMasuk Tanggal karyawan mulai masuk ke perusahaan.
     */
    public Karyawan(String id, String nama, Jabatan jabatan, LocalDate tanggalMasuk) {
        this.id = id;
        this.nama = nama;
        this.jabatan = jabatan;
        this.tanggalMasuk = tanggalMasuk;
    }

    /** 
     * Mengambil nomor ID pegawai.
     * 
     * @return ID unik pegawai dalam format String.
     */
    public String getId() { 
        return id; 
    }
    
    /** 
     * Mengambil nama pegawai.
     * 
     * @return Nama lengkap pegawai.
     */
    public String getNama() {
        return nama; 
    }
    
    /** 
     * Mengambil objek jabatan yang terkait dengan pegawai ini.
     * 
     * @return Objek Jabatan pegawai.
     */
    public Jabatan getJabatan() {
        return jabatan; 
    }
    
    /** 
     * Mengambil nominal gaji pokok dari jabatan yang diemban.
     * 
     * @return Nominal gaji pokok (double).
     */
    public double getGajiPokok() { 
        return jabatan.getGajiPokok(); 
    }

    /**
     * Mengambil tanggal masuk karyawan ke perusahaan.
     * 
     * @return Objek LocalDate yang merepresentasikan tanggal masuk.
     */
    public LocalDate getTanggalMasuk() {
        return tanggalMasuk;
    }

    /**
     * Mengambil tanggal masuk karyawan dalam format teks bahasa Indonesia yang rapi.
     * 
     * @return String tanggal terformat (contoh: "12 Maret 2023").
     */
    public String getTanggalMasukFormatted() {
        return tanggalMasuk.format(FORMATTER_ID);
    }

    /**
     * Menghitung tanggal pemberian gaji berikutnya secara otomatis berdasarkan tanggal masuk karyawan.
     * Siklus pembayaran mengikuti tanggal masuk setiap bulannya: jika tanggal gajian pada bulan berjalan
     * belum terlewati, maka gajian jatuh pada bulan ini; jika sudah terlewati, jatuh pada bulan berikutnya.
     * 
     * @return Objek LocalDate jadwal pembayaran gaji berikutnya.
     */
    public LocalDate getTanggalGajianBerikutnya() {
        LocalDate hariIni = LocalDate.now();
        int hariGajian = Math.min(tanggalMasuk.getDayOfMonth(), hariIni.lengthOfMonth());
        LocalDate kandidatBulanIni = hariIni.withDayOfMonth(hariGajian);

        if (!kandidatBulanIni.isBefore(hariIni)) {
            return kandidatBulanIni;
        } else {
            LocalDate bulanDepan = hariIni.plusMonths(1);
            int hariGajianBulanDepan = Math.min(tanggalMasuk.getDayOfMonth(), bulanDepan.lengthOfMonth());
            return bulanDepan.withDayOfMonth(hariGajianBulanDepan);
        }
    }

    /**
     * Mengambil tanggal pemberian gaji berikutnya dalam format teks bahasa Indonesia.
     * 
     * @return String jadwal gajian berikutnya (contoh: "12 Desember 2026").
     */
    public String getTanggalGajianFormatted() {
        return getTanggalGajianBerikutnya().format(FORMATTER_ID);
    }

    /**
     * Menghasilkan representasi teks dari objek Karyawan beserta tanggal masuk dan jadwal gajian.
     * 
     * @return String yang berisi nama, jabatan, gaji pokok, tanggal masuk, dan jadwal gajian.
     */
    @Override
    public String toString() {
        return String.format("%s (%s) | Masuk: %s | Jadwal Gaji: %s | Gaji Pokok: Rp%.0f", 
                nama, jabatan.getNamaJabatan(), getTanggalMasukFormatted(), 
                getTanggalGajianFormatted(), getGajiPokok());
    }
}