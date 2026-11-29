package com.mycompany.sistemgajifx.model;

/**
 * Interface kontrak penggajian yang mendefinisikan standar perhitungan gaji akhir.
 * Setiap entitas yang mengimplementasikan interface ini wajib menyediakan rumus kalkulasi gaji.
 */
public interface Penggajian {

    /**
     * Menghitung total gaji akhir (Take-Home Pay) yang diterima.
     *
     * @return Total nominal gaji akhir bertipe double.
     */
    double hitungGaji();
}