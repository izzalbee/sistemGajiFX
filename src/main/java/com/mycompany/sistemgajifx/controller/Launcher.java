package com.mycompany.sistemgajifx.controller;

/**
 * Class pemancing (Launcher) untuk menjalankan aplikasi JavaFX.
 * Class ini digunakan untuk mem-bypass aturan ketat Java Module System 
 * sehingga pustaka JavaFX dapat dimuat dengan lancar tanpa error inisialisasi.
 */
public class Launcher {

    /**
     * Method utama (entry point) alternatif yang memanggil method {@code main} pada {@link MainFX}.
     *
     * @param args Argumen baris perintah yang diteruskan ke aplikasi utama.
     */
    public static void main(String[] args) {
        // Memanggil fungsi main dari class MainFX secara tidak langsung
        MainFX.main(args);
    }
}