package com.mycompany.sistemgajifx.model;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Class turunan (Subclass) yang merepresentasikan Pegawai Lepas (Part-time / Freelance).
 * Mendukung pencatatan jam kerja berbasis tanggal (1x per hari) serta kalkulasi jam kerja per bulan.
 */
public class Freelance extends Karyawan {
    
    /** Peta koleksi yang mencatat pasangan Tanggal Kerja (key) dan Jumlah Jam Kerja (value). */
    private Map<LocalDate, Integer> jamKerjaHarian;
    
    /** Tarif upah yang dibayarkan per satu jam pengerjaan. */
    private double tarifPerJam;

    /** Formatter standar tanggal dalam format Indonesia. */
    private static final DateTimeFormatter FORMATTER_ID = 
            DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("id-ID"));

    /**
     * Constructor untuk membentuk entitas pekerja lepas (Freelance).
     *
     * @param id           ID identifikasi unik (misal: "F-01").
     * @param nama         Nama lengkap pegawai lepas.
     * @param jabatan      Objek Jabatan posisi kerja.
     * @param departemen   Objek Departemen unit kerja.
     * @param tarifPerJam  Tarif upah per jam pengerjaan (dalam Rupiah).
     * @param tanggalMasuk Tanggal mulai kontrak kerja pegawai lepas.
     */
    public Freelance(String id, String nama, Jabatan jabatan, Departemen departemen, double tarifPerJam, LocalDate tanggalMasuk) {
        super(id, nama, jabatan, departemen, tanggalMasuk);
        this.tarifPerJam = tarifPerJam;
        this.jamKerjaHarian = new TreeMap<>();
    }

    /**
     * Mencatat jumlah jam kerja harian pada tanggal tertentu (maksimal 1 kali input per tanggal).
     *
     * @param tanggal Tanggal pelaksanaan kerja (tidak boleh sebelum tanggal masuk atau melebihi hari ini).
     * @param jam     Durasi jam kerja pada tanggal tersebut (antara 1 hingga 24 jam).
     * @throws IllegalArgumentException Jika tanggal kosong, di luar rentang masa kerja, duplikat, atau jam tidak valid.
     */
    public void tambahJamKerjaHarian(LocalDate tanggal, int jam) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal kerja wajib dipilih!");
        }
        if (tanggal.isBefore(getTanggalMasuk())) {
            throw new IllegalArgumentException("Tanggal kerja tidak boleh sebelum tanggal masuk (" + getTanggalMasukFormatted() + ")!");
        }
        if (tanggal.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Tanggal kerja tidak boleh melebihi tanggal hari ini!");
        }
        if (jam <= 0 || jam > 24) {
            throw new IllegalArgumentException("Jumlah jam kerja harian harus antara 1 hingga 24 jam!");
        }
        if (jamKerjaHarian.containsKey(tanggal)) {
            throw new IllegalArgumentException("Jam kerja untuk tanggal " + tanggal.format(FORMATTER_ID) + " sudah pernah diinput!");
        }
        jamKerjaHarian.put(tanggal, jam);
    }

    /**
     * Mengosongkan seluruh catatan jam kerja setelah gaji dicairkan
     * agar akumulasi periode berikutnya dimulai dari 0.
     */
    public void resetJamKerja() {
        jamKerjaHarian.clear();
    }

    /**
     * Mengambil seluruh catatan tanggal dan jam kerja dalam bentuk Map read-only.
     *
     * @return Map tidak dapat dimodifikasi berisi pasangan tanggal kerja dan jumlah jam.
     */
    public Map<LocalDate, Integer> getDaftarJamKerja() {
        return Collections.unmodifiableMap(jamKerjaHarian);
    }

    /**
     * Mengambil catatan jam kerja yang difilter khusus untuk periode bulan tertentu.
     *
     * @param periode Periode bulan dan tahun yang difilter (atau {@code null} untuk seluruh periode).
     * @return Map berisi catatan tanggal dan jam kerja pada periode terpilih.
     */
    public Map<LocalDate, Integer> getDaftarJamKerjaByBulan(YearMonth periode) {
        if (periode == null) return getDaftarJamKerja();
        Map<LocalDate, Integer> hasil = new TreeMap<>();
        for (Map.Entry<LocalDate, Integer> entry : jamKerjaHarian.entrySet()) {
            if (YearMonth.from(entry.getKey()).equals(periode)) {
                hasil.put(entry.getKey(), entry.getValue());
            }
        }
        return hasil;
    }

    /**
     * Menghitung akumulasi jam kerja khusus pada periode bulan tertentu.
     *
     * @param periode Periode bulan dan tahun yang dihitung (atau {@code null} untuk keseluruhan jam).
     * @return Total jam kerja pada periode tersebut.
     */
    public int getTotalJamByBulan(YearMonth periode) {
        int total = 0;
        for (int jam : getDaftarJamKerjaByBulan(periode).values()) {
            total += jam;
        }
        return total;
    }

    /**
     * Menghitung nominal upah khusus pada periode bulan tertentu.
     *
     * @param periode Periode bulan dan tahun yang dihitung (atau {@code null} untuk keseluruhan).
     * @return Total nominal upah pada periode tersebut (dalam Rupiah).
     */
    public double hitungGajiByBulan(YearMonth periode) {
        return getTotalJamByBulan(periode) * tarifPerJam;
    }

    /**
     * Mengambil total keseluruhan jam kerja yang tercatat saat ini.
     *
     * @return Total jam kerja aktif.
     */
    public int getTotalJamBulanan() {
        return getTotalJamByBulan(null);
    }

    /**
     * Mengambil nominal tarif upah per jam.
     *
     * @return Tarif upah per jam (dalam Rupiah).
     */
    public double getTarifPerJam() { return tarifPerJam; }

    /**
     * Memperbarui nominal tarif upah per jam.
     *
     * @param tarifPerJam Tarif upah per jam yang baru (dalam Rupiah).
     */
    public void setTarifPerJam(double tarifPerJam) { this.tarifPerJam = tarifPerJam; }

    /**
     * Menghitung total upah akhir pegawai freelance berdasarkan akumulasi jam kerja dikalikan tarif per jam.
     *
     * @return Total nominal upah yang diterima (bertipe double).
     */
    @Override
    public double hitungGaji() {
        return getTotalJamBulanan() * tarifPerJam;
    }

    /**
     * Mengembalikan representasi teks ringkasan data pegawai freelance beserta tarif dan total gajinya.
     *
     * @return String deskripsi lengkap pegawai freelance.
     */
    @Override
    public String toString() {
        return super.toString() + String.format(" | Tarif/Jam: Rp%.0f | Total Jam: %d jam (%d hari) | Total Gaji Akhir: Rp%.0f", 
                tarifPerJam, getTotalJamBulanan(), jamKerjaHarian.size(), hitungGaji());
    }
}