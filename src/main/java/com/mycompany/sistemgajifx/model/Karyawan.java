package com.mycompany.sistemgajifx.model;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Class abstract yang merepresentasikan entitas dasar Karyawan.
 * Mengimplementasikan interface Penggajian, menyimpan relasi ke Jabatan dan Departemen,
 * serta menghitung masa kerja otomatis dari tanggal masuk perusahaan.
 */
public abstract class Karyawan implements Penggajian {
    
    /** Tanggal penggajian seragam perusahaan setiap bulannya. */
    public static final int TANGGAL_GAJIAN_BULANAN = 1;

    /** Nomor identitas unik pegawai. */
    private String id;
    
    /** Nama lengkap pegawai. */
    private String nama;
    
    /** Referensi jabatan yang diemban oleh pegawai. */
    private Jabatan jabatan;

    /** Referensi departemen tempat pegawai bernaung. */
    private Departemen departemen;

    /** Tanggal resmi karyawan mulai masuk dan bergabung dengan perusahaan. */
    private LocalDate tanggalMasuk;

    /** Formatter standar tanggal dalam format Indonesia. */
    private static final DateTimeFormatter FORMATTER_ID = 
            DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("id-ID"));

    /**
     * Constructor untuk membentuk entitas Karyawan lengkap dengan departemen dan tanggal masuk.
     *
     * @param id           Nomor ID unik pegawai.
     * @param nama         Nama lengkap pegawai.
     * @param jabatan      Objek Jabatan yang mendefinisikan posisi dan gaji pokok dasar.
     * @param departemen   Objek Departemen tempat karyawan ditugaskan.
     * @param tanggalMasuk Tanggal karyawan mulai masuk ke perusahaan.
     */
    public Karyawan(String id, String nama, Jabatan jabatan, Departemen departemen, LocalDate tanggalMasuk) {
        this.id = id;
        this.nama = nama;
        this.jabatan = jabatan;
        this.departemen = departemen;
        this.tanggalMasuk = tanggalMasuk;
    }

    /** @return ID unik pegawai. */
    public String getId() { return id; }

    /** @return Nama lengkap pegawai. */
    public String getNama() { return nama; }

    /** @param nama Nama baru pegawai. */
    public void setNama(String nama) { this.nama = nama; }

    /** @return Objek Jabatan pegawai. */
    public Jabatan getJabatan() { return jabatan; }

    /** @param jabatan Objek Jabatan baru pegawai. */
    public void setJabatan(Jabatan jabatan) { this.jabatan = jabatan; }

    /** @return Objek Departemen pegawai. */
    public Departemen getDepartemen() { return departemen; }

    /** @param departemen Objek Departemen baru pegawai. */
    public void setDepartemen(Departemen departemen) { this.departemen = departemen; }

    /** @return Nominal gaji pokok jabatan. */
    public double getGajiPokok() { return jabatan.getGajiPokok(); }

    /** @return Objek LocalDate tanggal masuk. */
    public LocalDate getTanggalMasuk() { return tanggalMasuk; }

    /** @param tanggalMasuk Tanggal masuk baru pegawai. */
    public void setTanggalMasuk(LocalDate tanggalMasuk) { this.tanggalMasuk = tanggalMasuk; }

    /** @return String tanggal masuk terformat dalam bahasa Indonesia. */
    public String getTanggalMasukFormatted() { return tanggalMasuk.format(FORMATTER_ID); }

    /**
     * Menghitung durasi masa kerja karyawan secara otomatis (dalam tahun penuh)
     * dari tanggal masuk hingga tanggal hari ini.
     * 
     * @return Jumlah tahun masa kerja karyawan.
     */
    public int getMasaKerja() {
        if (tanggalMasuk == null || tanggalMasuk.isAfter(LocalDate.now())) {
            return 0;
        }
        return Period.between(tanggalMasuk, LocalDate.now()).getYears();
    }

    /**
     * Mengambil informasi jadwal pembayaran gaji bulanan yang berlaku seragam.
     * 
     * @return String keterangan jadwal penggajian bulanan.
     */
    public static String getJadwalGajianSeragam() {
        return "Setiap awal bulan (tanggal " + TANGGAL_GAJIAN_BULANAN + ")";
    }

    @Override
    public String toString() {
        String namaDept = (departemen != null) ? departemen.getNamaDepartemen() : "-";
        return String.format("%s (%s - %s) | Masuk: %s (%d thn) | Gaji Pokok: Rp%.0f", 
                nama, jabatan.getNamaJabatan(), namaDept, getTanggalMasukFormatted(), 
                getMasaKerja(), getGajiPokok());
    }
}