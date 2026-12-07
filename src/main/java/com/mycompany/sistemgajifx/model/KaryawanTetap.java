package com.mycompany.sistemgajifx.model;

import java.time.LocalDate;

/**
 * Class turunan (Subclass) yang merepresentasikan Pegawai Berstatus Tetap (Full-time).
 * Menghitung masa kerja otomatis dari tanggal masuk untuk menentukan besaran Tunjangan.
 */
public class KaryawanTetap extends Karyawan {
    
    /** Komponen tunjangan loyalitas berbasis masa kerja otomatis. */
    private Tunjangan tunjangan;

    /**
     * Constructor untuk membentuk identitas Karyawan Tetap.
     *
     * @param id           ID identifikasi unik (misal: "T-01").
     * @param nama         Nama lengkap pegawai.
     * @param jabatan      Objek Jabatan posisi struktural.
     * @param departemen   Objek Departemen unit kerja.
     * @param tanggalMasuk Tanggal resmi karyawan mulai bekerja.
     */
    public KaryawanTetap(String id, String nama, Jabatan jabatan, Departemen departemen, LocalDate tanggalMasuk) {
        super(id, nama, jabatan, departemen, tanggalMasuk);
        this.tunjangan = new Tunjangan(getMasaKerja());
    }

    /** @return Objek Tunjangan dengan masa kerja terkini. */
    public Tunjangan getTunjangan() { 
        tunjangan.setMasaKerja(getMasaKerja());
        return tunjangan; 
    }

    /** @param tunjangan Objek Tunjangan baru. */
    public void setTunjangan(Tunjangan tunjangan) { this.tunjangan = tunjangan; }

    @Override
    public double hitungGaji() {
        return getGajiPokok() + getTunjangan().hitungNominal();
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Tunjangan: Rp%.0f | Total Gaji Akhir: Rp%.0f", 
                getTunjangan().hitungNominal(), hitungGaji());
    }
}