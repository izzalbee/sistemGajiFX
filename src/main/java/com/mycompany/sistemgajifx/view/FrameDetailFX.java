package com.mycompany.sistemgajifx.view;

import com.mycompany.sistemgajifx.model.*;
import com.mycompany.sistemgajifx.controller.MainFX;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;

/**
 * Class View sekunder yang menampilkan Slip Gaji digital dan rincian perhitungan
 * untuk karyawan yang dipilih.
 */
public class FrameDetailFX {

    /** Scene JavaFX yang menampung seluruh tata letak halaman detail slip gaji. */
    private Scene scene;

    /** Referensi controller utama untuk mengakses data dan log transaksi perusahaan. */
    private MainFX mainApp;

    /** Objek karyawan yang sedang ditampilkan rincian slip gajinya. */
    private Karyawan karyawan;

    /** Warna latar belakang utama halaman (slate terang). */
    private final String COLOR_BG = "#F1F5F9";

    /** Warna aksen utama elemen interaktif (indigo). */
    private final String COLOR_PRIMARY = "#4F46E5";

    /** Warna teks utama bernuansa gelap. */
    private final String COLOR_TEXT_DARK = "#0F172A";

    /** Warna teks sekunder bernuansa abu-abu redup. */
    private final String COLOR_TEXT_MUTED = "#64748B";

    /**
     * Constructor untuk membentuk halaman detail slip gaji bagi karyawan terpilih.
     *
     * @param mainApp  Referensi controller utama {@link MainFX}.
     * @param karyawan Objek {@link Karyawan} yang akan ditampilkan detail gajinya.
     */
    public FrameDetailFX(MainFX mainApp, Karyawan karyawan) {
        this.mainApp = mainApp;
        this.karyawan = karyawan;
        buatTampilanDetail();
    }

    /**
     * Menyusun komponen antarmuka kartu slip gaji, rincian komponen pendapatan,
     * input jam kerja harian (khusus Freelance), tombol ekspor slip, serta tombol pembayaran gaji.
     */
    private void buatTampilanDetail() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + COLOR_BG + ";");

        Button btnKembali = new Button("<< Kembali ke Direktori");
        btnKembali.setStyle("-fx-background-color: transparent; -fx-text-fill: " + COLOR_PRIMARY + "; -fx-font-weight: bold; -fx-font-size: 14px; -fx-cursor: hand;");
        btnKembali.setOnAction(e -> mainApp.bukaFrameUtama());

        HBox topBar = new HBox(btnKembali);
        topBar.setPadding(new Insets(24, 40, 10, 40));
        root.setTop(topBar);

        VBox card = new VBox(18);
        card.setMaxWidth(660);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 18; -fx-padding: 32 36;");
        card.setEffect(new DropShadow(22, Color.rgb(0, 0, 0, 0.06)));

        VBox headerInfo = new VBox(6);
        Label lblNama = new Label(karyawan.getNama());
        lblNama.setFont(Font.font("Segoe UI", FontWeight.BOLD, 30));
        lblNama.setTextFill(Color.web(COLOR_TEXT_DARK));

        String namaDept = karyawan.getDepartemen() != null ? karyawan.getDepartemen().getNamaDepartemen() : "-";
        Label lblSub = new Label(karyawan.getJabatan().getNamaJabatan() + "  •  Departemen " + namaDept);
        lblSub.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 15));
        lblSub.setTextFill(Color.web(COLOR_TEXT_MUTED));

        Label lblBadgeTgl = new Label("Tanggal Masuk: " + karyawan.getTanggalMasukFormatted() + "  •  Masa Kerja: " + karyawan.getMasaKerja() + " Tahun");
        lblBadgeTgl.setStyle("-fx-background-color: #E0F2FE; -fx-text-fill: #0369A1; -fx-font-weight: 600; -fx-font-size: 13px; -fx-padding: 7 14; -fx-background-radius: 8;");
        VBox.setMargin(lblBadgeTgl, new Insets(4, 0, 0, 0));

        headerInfo.getChildren().addAll(lblNama, lblSub, lblBadgeTgl);

        Separator sep = new Separator();

        VBox totalBox = new VBox(4);
        totalBox.setStyle("-fx-background-color: #EEF2FF; -fx-background-radius: 12; -fx-padding: 18 24;");

        Label lblTotalTitle = new Label("Total Gaji:");
        lblTotalTitle.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        lblTotalTitle.setTextFill(Color.web(COLOR_PRIMARY));

        Label lblTotalNominal = new Label(formatRupiah(karyawan.hitungGaji()));
        lblTotalNominal.setFont(Font.font("Segoe UI", FontWeight.BOLD, 34));
        lblTotalNominal.setTextFill(Color.web(COLOR_PRIMARY));

        totalBox.getChildren().addAll(lblTotalTitle, lblTotalNominal);

        Button btnExport = new Button("Export Slip (.txt)");
        btnExport.setStyle("-fx-background-color: #0EA5E9; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13.5px; -fx-padding: 12 22; -fx-background-radius: 9; -fx-cursor: hand;");

        Button btnBayar = new Button("Bayarkan");
        String styleBtnBayarAktif = "-fx-background-color: #10B981; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13.5px; -fx-padding: 12 26; -fx-background-radius: 9; -fx-cursor: hand;";
        String styleBtnBayarNonaktif = "-fx-background-color: #94A3B8; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13.5px; -fx-padding: 12 22; -fx-background-radius: 9;";
        btnBayar.setStyle(styleBtnBayarAktif);

        YearMonth periodeSekarang = YearMonth.now();
        boolean sudahDibayarBulanIni = mainApp.sudahDibayarPeriodeIni(karyawan, periodeSekarang);

        if (sudahDibayarBulanIni) {
            btnBayar.setText("Sudah Dibayar");
            btnBayar.setDisable(true);
            btnBayar.setStyle(styleBtnBayarNonaktif);
        }

        VBox rincianBox = new VBox(10);
        final Label[] lblInfoFreelanceRef = new Label[1];

        if (karyawan instanceof KaryawanTetap) {
            KaryawanTetap kt = (KaryawanTetap) karyawan;
            double tunjangan = Math.max(0, kt.hitungGaji() - kt.getGajiPokok());

            Label l1 = new Label("Gaji Pokok Jabatan: " + formatRupiah(kt.getGajiPokok()));
            l1.setFont(Font.font("Segoe UI", 15));
            l1.setTextFill(Color.web(COLOR_TEXT_DARK));

            Label l2 = new Label("Tunjangan Masa Kerja (" + kt.getMasaKerja() + " Tahun): " + formatRupiah(tunjangan));
            l2.setFont(Font.font("Segoe UI", 15));
            l2.setTextFill(Color.web(COLOR_TEXT_DARK));

            rincianBox.getChildren().addAll(l1, l2);
        } else if (karyawan instanceof Freelance) {
            Freelance fl = (Freelance) karyawan;
            double tarif = fl.getTarifPerJam();

            Label l1 = new Label("Status Pegawai: Freelance / Kontrak Per Jam");
            l1.setFont(Font.font("Segoe UI", 15));
            l1.setTextFill(Color.web(COLOR_TEXT_DARK));

            Label l2 = new Label("Tarif Upah Per Jam: " + formatRupiah(tarif) + "  •  Total Jam Kerja: " + fl.getTotalJamBulanan() + " Jam (" + fl.getDaftarJamKerja().size() + " Hari)");
            l2.setFont(Font.font("Segoe UI", 15));
            l2.setTextFill(Color.web(COLOR_TEXT_DARK));
            lblInfoFreelanceRef[0] = l2;

            if (!sudahDibayarBulanIni && fl.hitungGaji() <= 0) {
                btnBayar.setDisable(true);
                btnBayar.setStyle(styleBtnBayarNonaktif);
            }

            DatePicker dpTanggalKerja = new DatePicker(LocalDate.now());
            dpTanggalKerja.setPrefWidth(165);
            dpTanggalKerja.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13.5px;");

            TextField txtTambahJam = new TextField();
            txtTambahJam.setPromptText("Jam (1-24)");
            txtTambahJam.setPrefWidth(130);
            txtTambahJam.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13.5px; -fx-padding: 8 12; -fx-background-radius: 8; -fx-border-color: #CBD5E1; -fx-border-radius: 8;");

            Button btnTambahJam = new Button("+ Tambah Jam Kerja");
            btnTambahJam.setStyle("-fx-background-color: " + COLOR_PRIMARY + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13.5px; -fx-padding: 9 18; -fx-background-radius: 8; -fx-cursor: hand;");

            btnTambahJam.setOnAction(e -> {
                try {
                    LocalDate tglKerja = dpTanggalKerja.getValue();
                    int jamBaru = Integer.parseInt(txtTambahJam.getText().trim());
                    fl.tambahJamKerjaHarian(tglKerja, jamBaru);

                    l2.setText("Tarif Upah Per Jam: " + formatRupiah(tarif) + "  •  Total Jam Kerja: " + fl.getTotalJamBulanan() + " Jam (" + fl.getDaftarJamKerja().size() + " Hari)");
                    lblTotalNominal.setText(formatRupiah(fl.hitungGaji()));
                    txtTambahJam.clear();

                    if (mainApp.sudahDibayarPeriodeIni(karyawan, YearMonth.now())) {
                        btnBayar.setText("Sudah Dibayar");
                        btnBayar.setDisable(true);
                        btnBayar.setStyle(styleBtnBayarNonaktif);
                    } else if (fl.hitungGaji() > 0) {
                        btnBayar.setText("Bayarkan");
                        btnBayar.setDisable(false);
                        btnBayar.setStyle(styleBtnBayarAktif);
                    }
                } catch (NumberFormatException ex) {
                    new Alert(Alert.AlertType.ERROR, "Masukkan angka jam kerja yang valid (1 - 24)!").show();
                } catch (IllegalArgumentException ex) {
                    Alert err = new Alert(Alert.AlertType.ERROR, ex.getMessage());
                    err.getDialogPane().setMinWidth(440);
                    err.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
                    err.show();
                }
            });

            HBox boxInputJam = new HBox(10, dpTanggalKerja, txtTambahJam, btnTambahJam);
            boxInputJam.setAlignment(Pos.CENTER_LEFT);
            VBox.setMargin(boxInputJam, new Insets(4, 0, 0, 0));

            rincianBox.getChildren().addAll(l1, l2, boxInputJam);
        }

        btnExport.setOnAction(e -> exportSlipTxt());

        btnBayar.setOnAction(e -> {
            LocalDate hariIni = LocalDate.now();
            YearMonth periode = YearMonth.from(hariIni);

            if (mainApp.sudahDibayarPeriodeIni(karyawan, periode)) {
                new Alert(Alert.AlertType.WARNING, "Gaji bulan ini sudah dibayarkan untuk " + karyawan.getNama() + ".").show();
                return;
            }

            if (karyawan instanceof Freelance && karyawan.hitungGaji() <= 0) {
                new Alert(Alert.AlertType.WARNING, "Total gaji freelance masih Rp0. Silakan tambahkan jam kerja terlebih dahulu.").show();
                return;
            }

            boolean terlambat = hariIni.getDayOfMonth() != Karyawan.TANGGAL_GAJIAN_BULANAN;
            String infoWaktu = terlambat
                    ? "PERHATIAN: Hari ini tanggal " + hariIni.getDayOfMonth() + " (bukan tanggal 1).\nTransaksi akan dicatat dengan keterangan TERLAMBAT BAYAR."
                    : "Pencairan tepat waktu pada tanggal 1 awal bulan.";

            Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
            konfirmasi.setTitle("Konfirmasi Pembayaran Gaji");
            konfirmasi.setHeaderText("Cairkan gaji " + karyawan.getNama() + " sebesar " + formatRupiah(karyawan.hitungGaji()) + "?");

            Label lblPesanPopUp = new Label(infoWaktu);
            lblPesanPopUp.setWrapText(true);
            lblPesanPopUp.setPrefWidth(480);
            lblPesanPopUp.setMinHeight(Region.USE_PREF_SIZE);
            lblPesanPopUp.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13.5px; -fx-text-fill: #1E293B; -fx-padding: 8 0;");

            konfirmasi.getDialogPane().setContent(lblPesanPopUp);
            konfirmasi.getDialogPane().setMinWidth(540);
            konfirmasi.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);

            Optional<ButtonType> hasil = konfirmasi.showAndWait();
            if (hasil.isPresent() && hasil.get() == ButtonType.OK) {
                try {
                    RiwayatGaji log = mainApp.catatPembayaranGaji(karyawan, periode, hariIni);

                    if (karyawan instanceof Freelance) {
                        Freelance fl = (Freelance) karyawan;
                        fl.resetJamKerja();
                        if (lblInfoFreelanceRef[0] != null) {
                            lblInfoFreelanceRef[0].setText("Tarif Upah Per Jam: " + formatRupiah(fl.getTarifPerJam()) + "  •  Total Jam Kerja: 0 Jam (0 Hari)");
                        }
                        lblTotalNominal.setText(formatRupiah(0));
                    }

                    btnBayar.setText("Sudah Dibayar");
                    btnBayar.setDisable(true);
                    btnBayar.setStyle(styleBtnBayarNonaktif);

                    Alert sukses = new Alert(Alert.AlertType.INFORMATION);
                    sukses.setTitle("Pembayaran Berhasil Dicatat");
                    sukses.setHeaderText("No. Transaksi: " + log.getIdTransaksi());
                    sukses.setContentText("Status Pencairan: " + log.getCatatan());
                    sukses.getDialogPane().setMinWidth(460);
                    sukses.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
                    sukses.show();
                } catch (IllegalStateException ex) {
                    new Alert(Alert.AlertType.ERROR, ex.getMessage()).show();
                }
            }
        });

        HBox actionBox = new HBox(12, btnExport, btnBayar);
        actionBox.setAlignment(Pos.CENTER_RIGHT);

        card.getChildren().addAll(headerInfo, sep, rincianBox, totalBox, actionBox);

        StackPane centerPane = new StackPane(card);
        centerPane.setAlignment(Pos.TOP_CENTER);
        centerPane.setPadding(new Insets(25, 40, 40, 40));
        root.setCenter(centerPane);

        this.scene = new Scene(root, 1320, 780);
    }

    /**
     * Mengekspor rincian slip gaji karyawan ke dalam berkas teks ({@code .txt}) melalui dialog penyimpanan berkas.
     * Untuk karyawan {@link Freelance} yang gajinya sudah dicairkan bulan ini, nominal yang dicetak
     * diambil dari riwayat pembayaran bulan berjalan.
     */
    private void exportSlipTxt() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Simpan Slip Gaji");
        fc.setInitialFileName("SlipGaji_" + karyawan.getId() + "_" + karyawan.getNama().replace(" ", "_") + ".txt");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files (*.txt)", "*.txt"));
        File file = fc.showSaveDialog(scene.getWindow());
        if (file != null) {
            try (FileWriter fw = new FileWriter(file)) {
                String namaDept = karyawan.getDepartemen() != null ? karyawan.getDepartemen().getNamaDepartemen() : "-";
                DateTimeFormatter fmtTanggal = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("id-ID"));
                DateTimeFormatter fmtPeriode = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("id-ID"));
                YearMonth periodeSekarang = YearMonth.now();
                String tanggalSlipDibuat = LocalDate.now().format(fmtTanggal);

                fw.write("====================================================\n");
                fw.write("SLIP GAJI KARYAWAN - " + mainApp.getPerusahaan().getNamaPerusahaan().toUpperCase() + "\n");
                fw.write("====================================================\n");
                fw.write("Tanggal Slip Dibuat : " + tanggalSlipDibuat + "\n");
                fw.write("Periode Gaji        : " + periodeSekarang.format(fmtPeriode) + "\n");
                fw.write("ID Pegawai          : " + karyawan.getId() + "\n");
                fw.write("Nama Lengkap        : " + karyawan.getNama() + "\n");
                fw.write("Departemen          : " + namaDept + "\n");
                fw.write("Jabatan             : " + karyawan.getJabatan().getNamaJabatan() + "\n");
                fw.write("Tanggal Masuk       : " + karyawan.getTanggalMasukFormatted() + " (" + karyawan.getMasaKerja() + " Tahun)\n");
                fw.write("----------------------------------------------------\n");
                fw.write("RINCIAN PENDAPATAN:\n");

                double totalGajiSlip = karyawan.hitungGaji();
                String statusPembayaran = "Belum Dibayarkan";

                if (karyawan instanceof KaryawanTetap) {
                    KaryawanTetap kt = (KaryawanTetap) karyawan;
                    double tunjangan = Math.max(0, kt.hitungGaji() - kt.getGajiPokok());
                    fw.write("Status Pegawai      : Karyawan Tetap\n");
                    fw.write("Gaji Pokok Jabatan  : " + formatRupiah(kt.getGajiPokok()) + "\n");
                    fw.write("Tunjangan Masa Kerja: " + formatRupiah(tunjangan) + " (" + kt.getMasaKerja() + " Tahun)\n");
                    if (mainApp.sudahDibayarPeriodeIni(karyawan, periodeSekarang)) {
                        statusPembayaran = "Sudah Dibayarkan";
                    }
                } else if (karyawan instanceof Freelance) {
                    Freelance fl = (Freelance) karyawan;
                    double tarif = fl.getTarifPerJam();

                    RiwayatGaji riwayatBulanIni = cariRiwayatGajiBulanIni(fl.getId(), periodeSekarang);
                    if (riwayatBulanIni != null) {
                        totalGajiSlip = riwayatBulanIni.getNominalDibayar();
                        statusPembayaran = "Sudah Dibayarkan (" + riwayatBulanIni.getTanggalBayarFormatted() + ")";
                        int jamTerbayar = (tarif > 0) ? (int) Math.round(totalGajiSlip / tarif) : 0;

                        fw.write("Status Pegawai      : Freelance / Kontrak Per Jam\n");
                        fw.write("Tarif Upah Per Jam  : " + formatRupiah(tarif) + "\n");
                        fw.write("Total Jam Kerja     : " + jamTerbayar + " Jam\n");
                    } else {
                        fw.write("Status Pegawai      : Freelance / Kontrak Per Jam\n");
                        fw.write("Tarif Upah Per Jam  : " + formatRupiah(tarif) + "\n");
                        fw.write("Total Jam Kerja     : " + fl.getTotalJamBulanan() + " Jam (" + fl.getDaftarJamKerja().size() + " Hari)\n");
                    }
                }

                fw.write("Status Pencairan    : " + statusPembayaran + "\n");
                fw.write("----------------------------------------------------\n");
                fw.write("Total Gaji          : " + formatRupiah(totalGajiSlip) + "\n");
                fw.write("====================================================\n");

                new Alert(Alert.AlertType.INFORMATION, "Slip gaji berhasil disimpan!").show();
            } catch (IOException ex) {
                new Alert(Alert.AlertType.ERROR, "Gagal menyimpan file: " + ex.getMessage()).show();
            }
        }
    }

    /**
     * Mencari catatan riwayat pembayaran gaji karyawan pada periode bulan tertentu.
     *
     * @param idKaryawan ID unik karyawan yang dicari.
     * @param periode    Periode bulan dan tahun penggajian.
     * @return Objek {@link RiwayatGaji} yang cocok, atau {@code null} jika belum ada catatan pembayaran.
     */
    private RiwayatGaji cariRiwayatGajiBulanIni(String idKaryawan, YearMonth periode) {
        String periodeTarget = periode.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("id-ID")));
        for (RiwayatGaji r : mainApp.getListRiwayatGaji()) {
            if (r.getIdKaryawan().equals(idKaryawan) && r.getPeriodeFormatted().equalsIgnoreCase(periodeTarget)) {
                return r;
            }
        }
        return null;
    }

    /**
     * Memformat nilai numerik menjadi string mata uang Rupiah dengan pemisah ribuan titik.
     *
     * @param nilai Nominal uang bertipe double.
     * @return String nominal terformat (contoh: {@code "Rp1.500.000"}).
     */
    private String formatRupiah(double nilai) {
        return String.format("Rp%,.0f", nilai).replace(',', '.');
    }

    /**
     * Mengambil objek Scene JavaFX dari halaman detail slip gaji ini.
     *
     * @return Objek {@link Scene} untuk ditampilkan pada Stage utama.
     */
    public Scene getScene() {
        return scene;
    }
}