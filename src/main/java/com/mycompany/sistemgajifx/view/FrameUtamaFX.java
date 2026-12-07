package com.mycompany.sistemgajifx.view;

import com.mycompany.sistemgajifx.model.*;
import com.mycompany.sistemgajifx.controller.MainFX;

import java.net.URL;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Class View utama aplikasi JavaFX yang menyediakan 4 modul navigasi dengan indikator halaman aktif:
 * 1. Dashboard (KPI Perusahaan dan Rekap Anggaran per Departemen)
 * 2. Employee (Direktori CRUD dengan Search, Filter, dan Sorting)
 * 3. History (Log Riwayat Pembayaran Gaji)
 * 4. Riwayat Karyawan (Log Riwayat Karyawan Berhenti / Pensiun)
 */
public class FrameUtamaFX {
    
    /** Scene JavaFX utama yang menampung sidebar dan area konten dinamis. */
    private Scene scene;

    /** Referensi controller utama untuk akses data dan navigasi antar halaman. */
    private MainFX mainApp;

    /** Menyimpan referensi karyawan yang sedang dipilih pada tabel direktori. */
    private Karyawan karyawanTerpilih;

    /** Kontainer tata letak utama yang membagi area kiri (sidebar) dan tengah (konten). */
    private BorderPane rootLayout;

    /** Menyimpan tombol menu navigasi yang sedang aktif untuk pengaturan gaya visual. */
    private Button tombolAktif;
    
    /** Warna latar belakang kanvas utama (slate terang). */
    private final String COLOR_BG = "#F1F5F9"; 

    /** Warna latar belakang sidebar navigasi (indigo). */
    private final String COLOR_SIDEBAR = "#4F46E5"; 

    /** Warna aksen utama tombol aksi (biru). */
    private final String COLOR_PRIMARY = "#3B82F6"; 

    /** Warna teks utama bernuansa gelap. */
    private final String COLOR_TEXT_DARK = "#0F172A"; 

    /** Warna teks sekunder bernuansa abu-abu redup. */
    private final String COLOR_TEXT_MUTED = "#64748B"; 

    /**
     * Constructor untuk membentuk antarmuka utama aplikasi penggajian.
     *
     * @param mainApp Referensi controller utama {@link MainFX}.
     */
    public FrameUtamaFX(MainFX mainApp) {
        this.mainApp = mainApp;
        buatTampilanUtama();
    }

    /**
     * Menginisialisasi struktur {@link BorderPane}, memuat sidebar navigasi,
     * menampilkan halaman default Dashboard, dan melampirkan stylesheet CSS.
     */
    private void buatTampilanUtama() {
        rootLayout = new BorderPane();
        rootLayout.setStyle("-fx-background-color: " + COLOR_BG + ";");
        rootLayout.setLeft(buatSidebar());
        rootLayout.setCenter(buatHalamanDashboard());

        this.scene = new Scene(rootLayout, 1320, 780);
        URL cssUrl = getClass().getResource("/style.css");
        if (cssUrl == null) {
            cssUrl = getClass().getResource("style.css");
        }
        if (cssUrl != null) {
            this.scene.getStylesheets().add(cssUrl.toExternalForm());
        }
    }

    /**
     * Membentuk panel navigasi samping (sidebar) beserta logo aplikasi dan tombol perpindahan halaman.
     *
     * @return Kontainer {@link VBox} berisi menu navigasi sidebar.
     */
    private VBox buatSidebar() {
        VBox sidebar = new VBox(12);
        sidebar.setPrefWidth(250);
        sidebar.setStyle("-fx-background-color: " + COLOR_SIDEBAR + "; -fx-padding: 32 18;");
        
        DropShadow shadow = new DropShadow(25, Color.rgb(0, 0, 0, 0.12));
        shadow.setOffsetX(5);
        sidebar.setEffect(shadow);

        Label lblLogo1 = new Label("Pay");
        lblLogo1.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        lblLogo1.setTextFill(Color.WHITE); 
        
        Label lblLogo2 = new Label("Roll.");
        lblLogo2.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        lblLogo2.setTextFill(Color.web("#A5B4FC")); 
        
        HBox logoBox = new HBox(lblLogo1, lblLogo2);
        logoBox.setAlignment(Pos.CENTER_LEFT);
        VBox.setMargin(logoBox, new Insets(0, 0, 32, 8));

        Button btnDashboard = buatTombolMenu("Dashboard");
        Button btnDataKaryawan = buatTombolMenu("Employee");
        Button btnRiwayatGaji = buatTombolMenu("History");
        Button btnRiwayatResign = buatTombolMenu("Riwayat Karyawan");

        setMenuAktif(btnDashboard);

        btnDashboard.setOnAction(e -> {
            setMenuAktif(btnDashboard);
            rootLayout.setCenter(buatHalamanDashboard());
        });
        btnDataKaryawan.setOnAction(e -> {
            setMenuAktif(btnDataKaryawan);
            rootLayout.setCenter(buatHalamanDataKaryawan());
        });
        btnRiwayatGaji.setOnAction(e -> {
            setMenuAktif(btnRiwayatGaji);
            rootLayout.setCenter(buatHalamanRiwayatGaji());
        });
        btnRiwayatResign.setOnAction(e -> {
            setMenuAktif(btnRiwayatResign);
            rootLayout.setCenter(buatHalamanRiwayatResign());
        });

        sidebar.getChildren().addAll(logoBox, btnDashboard, btnDataKaryawan, btnRiwayatGaji, btnRiwayatResign);
        return sidebar;
    }

    /**
     * Memperbarui indikator visual tombol navigasi yang sedang aktif pada sidebar.
     *
     * @param btnBaru Tombol menu yang baru diklik pengguna.
     */
    private void setMenuAktif(Button btnBaru) {
        if (tombolAktif != null) {
            tombolAktif.getStyleClass().setAll("nav-btn");
        }
        tombolAktif = btnBaru;
        tombolAktif.getStyleClass().setAll("nav-btn-active");
    }

    /**
     * Membuat komponen tombol menu standar untuk sidebar navigasi.
     *
     * @param teks Label teks yang ditampilkan pada tombol menu.
     * @return Objek {@link Button} dengan kelas gaya {@code nav-btn}.
     */
    private Button buatTombolMenu(String teks) {
        Button btn = new Button(teks);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.getStyleClass().add("nav-btn");
        return btn;
    }

    /**
     * Menyusun tampilan halaman Dashboard yang berisi kartu ringkasan KPI perusahaan
     * dan tabel rekapitulasi anggaran gaji per departemen.
     *
     * @return Kontainer {@link VBox} halaman Dashboard.
     */
    private VBox buatHalamanDashboard() {
        VBox layout = new VBox(24);
        layout.setPadding(new Insets(35, 42, 35, 42));

        VBox headerText = new VBox(5);
        Label lblCompany = new Label(mainApp.getPerusahaan().getNamaPerusahaan().toUpperCase());
        lblCompany.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        lblCompany.setTextFill(Color.web(COLOR_PRIMARY));

        Label lblWelcome = new Label("Dashboard");
        lblWelcome.setFont(Font.font("Segoe UI", FontWeight.BOLD, 34));
        lblWelcome.setTextFill(Color.web(COLOR_TEXT_DARK)); 
        
        headerText.getChildren().addAll(lblCompany, lblWelcome);

        HBox gridKartu = new HBox(20);
        
        int totalKaryawan = mainApp.getListKaryawan().size();
        long totalTetap = mainApp.getListKaryawan().stream().filter(k -> k instanceof KaryawanTetap).count();
        long totalFreelance = mainApp.getListKaryawan().stream().filter(k -> k instanceof Freelance).count();
        double totalPengeluaran = mainApp.getPerusahaan().hitungTotalGajiPerusahaan();
        String formatPengeluaran = String.format("Rp%,.0f", totalPengeluaran).replace(',', '.');

        VBox card1 = buatKartuBerwarna("Total Pegawai Aktif", String.valueOf(totalKaryawan), "#3B82F6", "#2563EB");
        VBox card2 = buatKartuBerwarna("Karyawan Tetap", String.valueOf(totalTetap), "#10B981", "#059669");
        VBox card3 = buatKartuBerwarna("Freelance", String.valueOf(totalFreelance), "#F59E0B", "#D97706");
        VBox card4 = buatKartuBerwarna("Total Anggaran Bulanan", formatPengeluaran, "#4F46E5", "#312E81");

        HBox.setHgrow(card1, Priority.ALWAYS);
        HBox.setHgrow(card2, Priority.ALWAYS);
        HBox.setHgrow(card3, Priority.ALWAYS);
        HBox.setHgrow(card4, Priority.ALWAYS);
        card4.setMinWidth(290);

        gridKartu.getChildren().addAll(card1, card2, card3, card4);

        VBox deptBox = new VBox(14);
        deptBox.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-padding: 24;");
        deptBox.setEffect(new DropShadow(18, Color.rgb(0, 0, 0, 0.04)));
        deptBox.setMaxHeight(Region.USE_PREF_SIZE);

        Label lblJudulDept = new Label("Rekap Anggaran");
        lblJudulDept.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        lblJudulDept.setTextFill(Color.web(COLOR_TEXT_DARK));

        TableView<Departemen> tabelDept = new TableView<>();
        tabelDept.getStyleClass().add("modern-table");
        tabelDept.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Departemen, String> colNamaDept = new TableColumn<>("Nama Departemen");
        colNamaDept.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNamaDepartemen()));

        TableColumn<Departemen, Number> colJmlAnggota = new TableColumn<>("Jumlah Pegawai");
        colJmlAnggota.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getDaftarKaryawan().size()));
        colJmlAnggota.setCellFactory(col -> new TableCell<Departemen, Number>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : item.intValue() + " Orang");
            }
        });

        TableColumn<Departemen, Number> colAnggaranDept = new TableColumn<>("Total Gaji Departemen");
        colAnggaranDept.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().hitungTotalGajiDepartemen()));
        colAnggaranDept.setCellFactory(col -> new TableCell<Departemen, Number>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("Rp%,.0f", item.doubleValue()).replace(',', '.'));
                    setStyle("-fx-font-weight: bold; -fx-text-fill: #0F172A;");
                }
            }
        });

        tabelDept.getColumns().addAll(colNamaDept, colJmlAnggota, colAnggaranDept);
        tabelDept.setItems(FXCollections.observableArrayList(mainApp.getPerusahaan().getDaftarDepartemen()));

        tabelDept.setFixedCellSize(50);
        tabelDept.prefHeightProperty().bind(
            Bindings.max(1, Bindings.size(tabelDept.getItems())).multiply(50).add(64)
        );
        tabelDept.minHeightProperty().bind(tabelDept.prefHeightProperty());
        tabelDept.maxHeightProperty().bind(tabelDept.prefHeightProperty());

        deptBox.getChildren().addAll(lblJudulDept, tabelDept);

        layout.getChildren().addAll(headerText, gridKartu, deptBox);
        return layout;
    }

    /**
     * Membentuk komponen kartu ringkasan statistik dengan latar gradasi warna.
     *
     * @param judul      Judul metrik KPI pada kartu.
     * @param angka      Nilai statistik utama yang ditampilkan.
     * @param colorStart Kode warna hex awal gradasi.
     * @param colorEnd   Kode warna hex akhir gradasi.
     * @return Kontainer {@link VBox} kartu statistik.
     */
    private VBox buatKartuBerwarna(String judul, String angka, String colorStart, String colorEnd) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setPrefHeight(135);
        
        String gradientStyle = String.format("-fx-background-color: linear-gradient(to bottom right, %s, %s); -fx-background-radius: 16; -fx-padding: 24;", colorStart, colorEnd);
        card.setStyle(gradientStyle);
        
        DropShadow shadow = new DropShadow(18, Color.rgb(0, 0, 0, 0.12));
        shadow.setOffsetY(8);
        card.setEffect(shadow);

        Label lblJudul = new Label(judul);
        lblJudul.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14.5));
        lblJudul.setTextFill(Color.WHITE);
        lblJudul.setOpacity(0.92);

        Label lblAngka = new Label(angka);
        lblAngka.setFont(Font.font("Segoe UI", FontWeight.BOLD, 34));
        lblAngka.setTextFill(Color.WHITE);

        card.getChildren().addAll(lblJudul, lblAngka);
        return card;
    }

    /**
     * Menyusun tampilan halaman Direktori Karyawan Aktif lengkap dengan fitur pencarian,
     * filter status/departemen, pengurutan data, serta tombol aksi CRUD.
     *
     * @return Kontainer {@link VBox} halaman Employee.
     */
    private VBox buatHalamanDataKaryawan() {
        VBox layout = new VBox(18);
        layout.setPadding(new Insets(35, 42, 35, 42));

        HBox headerBox = new HBox();
        headerBox.setAlignment(Pos.CENTER_LEFT);

        VBox textHeader = new VBox(5);
        Label lblJudul = new Label("Karyawan Aktif");
        lblJudul.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        lblJudul.setTextFill(Color.web(COLOR_TEXT_DARK));
        Label lblSubJudul = new Label("Kelola data, edit, atau proses pemberhentian pegawai.");
        lblSubJudul.setFont(Font.font("Segoe UI", 14));
        lblSubJudul.setTextFill(Color.web(COLOR_TEXT_MUTED));
        textHeader.getChildren().addAll(lblJudul, lblSubJudul);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnTambah = new Button("+ Tambah Pegawai");
        btnTambah.setStyle("-fx-background-color: #10B981; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI'; -fx-font-size: 13.5px; -fx-padding: 11 22; -fx-background-radius: 9; -fx-cursor: hand;");

        headerBox.getChildren().addAll(textHeader, spacer, btnTambah);

        HBox controlBar = new HBox(10);
        controlBar.setAlignment(Pos.CENTER_LEFT);
        controlBar.setStyle("-fx-background-color: white; -fx-padding: 14 16; -fx-background-radius: 12;");
        controlBar.setEffect(new DropShadow(12, Color.rgb(0, 0, 0, 0.03)));

        TextField txtSearch = new TextField();
        txtSearch.setPromptText("Cari ID, Nama, Posisi, Dept...");
        txtSearch.setPrefWidth(215);
        txtSearch.setMinWidth(190);
        txtSearch.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13px; -fx-padding: 8 12; -fx-background-radius: 8; -fx-border-color: #CBD5E1; -fx-border-radius: 8;");

        ComboBox<String> cmbFilterTipe = new ComboBox<>();
        cmbFilterTipe.getItems().addAll("Semua Tipe", "Karyawan Tetap", "Freelance");
        cmbFilterTipe.setValue("Semua Tipe");
        cmbFilterTipe.setMinWidth(145);
        cmbFilterTipe.setPrefWidth(150);
        cmbFilterTipe.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13px; -fx-padding: 3 6;");

        ComboBox<String> cmbFilterDept = new ComboBox<>();
        cmbFilterDept.getItems().add("Semua Departemen");
        for (Departemen d : mainApp.getListDepartemen()) {
            cmbFilterDept.getItems().add(d.getNamaDepartemen());
        }
        cmbFilterDept.setValue("Semua Departemen");
        cmbFilterDept.setMinWidth(175);
        cmbFilterDept.setPrefWidth(180);
        cmbFilterDept.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13px; -fx-padding: 3 6;");

        ComboBox<String> cmbUrutkan = new ComboBox<>();
        cmbUrutkan.getItems().addAll(
            "Urutkan: Default",
            "Nama (A - Z)",
            "Nama (Z - A)",
            "Gaji Tertinggi",
            "Gaji Terendah",
            "Masa Kerja Terlama",
            "Masa Kerja Terbaru"
        );
        cmbUrutkan.setValue("Urutkan: Default");
        cmbUrutkan.setMinWidth(175);
        cmbUrutkan.setPrefWidth(180);
        cmbUrutkan.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13px; -fx-padding: 3 6;");

        Label lblInfoHasil = new Label();
        lblInfoHasil.setMinWidth(Region.USE_PREF_SIZE);
        lblInfoHasil.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 12.5));
        lblInfoHasil.setTextFill(Color.web(COLOR_TEXT_MUTED));

        Region barSpacer = new Region();
        HBox.setHgrow(barSpacer, Priority.ALWAYS);

        controlBar.getChildren().addAll(txtSearch, cmbFilterTipe, cmbFilterDept, cmbUrutkan, barSpacer, lblInfoHasil);

        VBox tableContainer = new VBox();
        tableContainer.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-padding: 16;");
        tableContainer.setEffect(new DropShadow(18, Color.rgb(0, 0, 0, 0.04)));

        TableView<Karyawan> tabel = new TableView<>();
        tabel.getStyleClass().add("modern-table");
        tabel.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        tabel.setPlaceholder(new Label("Tidak ada data karyawan yang sesuai dengan pencarian."));
        
        TableColumn<Karyawan, String> colId = new TableColumn<>("ID");
        colId.setPrefWidth(75);
        colId.setMinWidth(70);
        colId.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getId()));

        TableColumn<Karyawan, String> colNama = new TableColumn<>("Nama Lengkap");
        colNama.setPrefWidth(215);
        colNama.setMinWidth(195);
        colNama.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNama()));

        TableColumn<Karyawan, String> colDept = new TableColumn<>("Departemen");
        colDept.setPrefWidth(155);
        colDept.setMinWidth(145);
        colDept.setCellValueFactory(data -> new SimpleStringProperty(
            data.getValue().getDepartemen() != null ? data.getValue().getDepartemen().getNamaDepartemen() : "-"
        ));

        TableColumn<Karyawan, String> colJabatan = new TableColumn<>("Posisi");
        colJabatan.setPrefWidth(275);
        colJabatan.setMinWidth(260);
        colJabatan.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getJabatan().getNamaJabatan()));

        TableColumn<Karyawan, String> colTipe = new TableColumn<>("Status");
        colTipe.setPrefWidth(120);
        colTipe.setMinWidth(115);
        colTipe.setCellValueFactory(data -> new SimpleStringProperty(
            data.getValue() instanceof KaryawanTetap ? "Tetap" : "Freelance"
        ));
        colTipe.setCellFactory(col -> new TableCell<Karyawan, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label badge = new Label(item);
                    if ("Tetap".equals(item)) {
                        badge.setStyle("-fx-background-color: #DCFCE7; -fx-text-fill: #15803D; -fx-font-weight: bold; -fx-font-size: 12px; -fx-padding: 4 12; -fx-background-radius: 20;");
                    } else {
                        badge.setStyle("-fx-background-color: #FEF3C7; -fx-text-fill: #B45309; -fx-font-weight: bold; -fx-font-size: 12px; -fx-padding: 4 12; -fx-background-radius: 20;");
                    }
                    setGraphic(badge);
                    setText(null);
                }
            }
        });

        TableColumn<Karyawan, LocalDate> colTglMasuk = new TableColumn<>("Tgl Masuk");
        colTglMasuk.setPrefWidth(165);
        colTglMasuk.setMinWidth(155);
        colTglMasuk.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getTanggalMasuk()));
        colTglMasuk.setCellFactory(col -> new TableCell<Karyawan, LocalDate>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || getTableRow() == null || getTableRow().getItem() == null) setText(null);
                else setText(getTableRow().getItem().getTanggalMasukFormatted());
            }
        });

        TableColumn<Karyawan, Number> colMasaKerja = new TableColumn<>("Masa Kerja");
        colMasaKerja.setPrefWidth(110);
        colMasaKerja.setMinWidth(105);
        colMasaKerja.setMaxWidth(120);
        colMasaKerja.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getMasaKerja()));
        colMasaKerja.setCellFactory(col -> new TableCell<Karyawan, Number>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : item.intValue() + " Tahun");
            }
        });

        TableColumn<Karyawan, Number> colGaji = new TableColumn<>("Estimasi Gaji");
        colGaji.setPrefWidth(155);
        colGaji.setMinWidth(145);
        colGaji.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().hitungGaji()));
        colGaji.setCellFactory(col -> new TableCell<Karyawan, Number>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("Rp%,.0f", item.doubleValue()).replace(',', '.'));
                    setStyle("-fx-font-weight: bold; -fx-text-fill: #0F172A;");
                }
            }
        });

        tabel.getColumns().addAll(colId, colNama, colDept, colJabatan, colTipe, colTglMasuk, colMasaKerja, colGaji);

        ObservableList<Karyawan> masterData = FXCollections.observableArrayList(mainApp.getListKaryawan());
        FilteredList<Karyawan> filteredData = new FilteredList<>(masterData, p -> true);
        SortedList<Karyawan> sortedData = new SortedList<>(filteredData);

        sortedData.comparatorProperty().bind(tabel.comparatorProperty());
        tabel.setItems(sortedData);

        Runnable updateFilter = () -> {
            String keyword = txtSearch.getText() == null ? "" : txtSearch.getText().toLowerCase().trim();
            String tipeDipilih = cmbFilterTipe.getValue();
            String deptDipilih = cmbFilterDept.getValue();

            filteredData.setPredicate(karyawan -> {
                if ("Karyawan Tetap".equals(tipeDipilih) && !(karyawan instanceof KaryawanTetap)) return false;
                if ("Freelance".equals(tipeDipilih) && !(karyawan instanceof Freelance)) return false;

                String namaDept = karyawan.getDepartemen() != null ? karyawan.getDepartemen().getNamaDepartemen() : "-";
                if (!"Semua Departemen".equals(deptDipilih) && !namaDept.equals(deptDipilih)) return false;

                if (keyword.isEmpty()) return true;

                return karyawan.getId().toLowerCase().contains(keyword)
                    || karyawan.getNama().toLowerCase().contains(keyword)
                    || karyawan.getJabatan().getNamaJabatan().toLowerCase().contains(keyword)
                    || namaDept.toLowerCase().contains(keyword)
                    || karyawan.getTanggalMasukFormatted().toLowerCase().contains(keyword);
            });

            lblInfoHasil.setText("Menampilkan " + sortedData.size() + " dari " + masterData.size() + " pegawai");
        };

        updateFilter.run();

        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> updateFilter.run());
        cmbFilterTipe.setOnAction(e -> updateFilter.run());
        cmbFilterDept.setOnAction(e -> updateFilter.run());

        cmbUrutkan.setOnAction(e -> {
            String pilihan = cmbUrutkan.getValue();
            tabel.getSortOrder().clear();
            sortedData.comparatorProperty().unbind();

            switch (pilihan) {
                case "Nama (A - Z)":
                    sortedData.setComparator(Comparator.comparing(Karyawan::getNama, String.CASE_INSENSITIVE_ORDER));
                    break;
                case "Nama (Z - A)":
                    sortedData.setComparator(Comparator.comparing(Karyawan::getNama, String.CASE_INSENSITIVE_ORDER).reversed());
                    break;
                case "Gaji Tertinggi":
                    sortedData.setComparator(Comparator.comparingDouble(Karyawan::hitungGaji).reversed());
                    break;
                case "Gaji Terendah":
                    sortedData.setComparator(Comparator.comparingDouble(Karyawan::hitungGaji));
                    break;
                case "Masa Kerja Terlama":
                    sortedData.setComparator(Comparator.comparing(Karyawan::getTanggalMasuk));
                    break;
                case "Masa Kerja Terbaru":
                    sortedData.setComparator(Comparator.comparing(Karyawan::getTanggalMasuk).reversed());
                    break;
                default:
                    sortedData.setComparator(null);
                    sortedData.comparatorProperty().bind(tabel.comparatorProperty());
                    break;
            }
        });

        VBox.setVgrow(tabel, Priority.ALWAYS);
        tableContainer.getChildren().add(tabel);
        VBox.setVgrow(tableContainer, Priority.ALWAYS);

        Button btnBerhentikan = new Button("Berhentikan / Hapus");
        btnBerhentikan.setStyle("-fx-background-color: #EF4444; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI'; -fx-font-size: 13.5px; -fx-padding: 12 22; -fx-background-radius: 9; -fx-cursor: hand;");
        btnBerhentikan.setDisable(true);

        Button btnEdit = new Button("Edit Data Pegawai");
        btnEdit.setStyle("-fx-background-color: #F59E0B; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI'; -fx-font-size: 13.5px; -fx-padding: 12 22; -fx-background-radius: 9; -fx-cursor: hand;");
        btnEdit.setDisable(true);

        Button btnLihatDetail = new Button("Lihat Detail");
        btnLihatDetail.setStyle("-fx-background-color: " + COLOR_SIDEBAR + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI'; -fx-font-size: 13.5px; -fx-padding: 12 26; -fx-background-radius: 9; -fx-cursor: hand;");
        btnLihatDetail.setDisable(true);

        tabel.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            karyawanTerpilih = newSel;
            boolean kosong = (newSel == null);
            btnLihatDetail.setDisable(kosong);
            btnEdit.setDisable(kosong);
            btnBerhentikan.setDisable(kosong);
        });

        btnTambah.setOnAction(e -> tampilkanFormPegawai(null, masterData, tabel, updateFilter));
        btnEdit.setOnAction(e -> {
            if (karyawanTerpilih != null) {
                tampilkanFormPegawai(karyawanTerpilih, masterData, tabel, updateFilter);
            }
        });
        btnLihatDetail.setOnAction(e -> mainApp.bukaFrameDetail(karyawanTerpilih));

        btnBerhentikan.setOnAction(e -> {
            if (karyawanTerpilih != null) {
                List<String> opsiAlasan = Arrays.asList("Resign / Mengundurkan Diri", "Pensiun", "Kontrak Kerja Selesai", "Mutasi / Lainnya");
                ChoiceDialog<String> dialogAlasan = new ChoiceDialog<>("Resign / Mengundurkan Diri", opsiAlasan);
                dialogAlasan.setTitle("Pemberhentian / Arsip Karyawan");
                dialogAlasan.setHeaderText("Hapus " + karyawanTerpilih.getNama() + " dari daftar aktif?");
                dialogAlasan.setContentText("Data akan dipindahkan ke Riwayat Karyawan.\nPilih alasan pemberhentian:");

                Optional<String> hasil = dialogAlasan.showAndWait();
                hasil.ifPresent(alasan -> {
                    mainApp.berhentikanKaryawan(karyawanTerpilih, alasan);
                    masterData.remove(karyawanTerpilih);
                    updateFilter.run();
                });
            }
        });

        HBox bottomBox = new HBox(12, btnBerhentikan, btnEdit, btnLihatDetail);
        bottomBox.setAlignment(Pos.CENTER_RIGHT);

        layout.getChildren().addAll(headerBox, controlBar, tableContainer, bottomBox);
        return layout;
    }

    /**
     * Menyusun tampilan halaman History Pembayaran Gaji yang menampilkan log transaksi pencairan gaji.
     *
     * @return Kontainer {@link VBox} halaman History.
     */
    private VBox buatHalamanRiwayatGaji() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(35, 42, 35, 42));

        VBox textHeader = new VBox(5);
        Label lblJudul = new Label("History Pembayaran Gaji");
        lblJudul.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        lblJudul.setTextFill(Color.web(COLOR_TEXT_DARK));
        Label lblSubJudul = new Label("Catatan historis seluruh transaksi gaji yang telah dicairkan kepada karyawan.");
        lblSubJudul.setFont(Font.font("Segoe UI", 14));
        lblSubJudul.setTextFill(Color.web(COLOR_TEXT_MUTED));
        textHeader.getChildren().addAll(lblJudul, lblSubJudul);

        VBox tableContainer = new VBox();
        tableContainer.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-padding: 16;");
        tableContainer.setEffect(new DropShadow(18, Color.rgb(0, 0, 0, 0.04)));
        tableContainer.setMaxHeight(Region.USE_PREF_SIZE);

        TableView<RiwayatGaji> tabel = new TableView<>();
        tabel.getStyleClass().add("modern-table");
        tabel.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        tabel.setPlaceholder(new Label("Belum ada riwayat pembayaran gaji tercatat."));

        TableColumn<RiwayatGaji, String> colTrx = new TableColumn<>("No. Transaksi");
        colTrx.setPrefWidth(175);
        colTrx.setMinWidth(165);
        colTrx.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getIdTransaksi()));

        TableColumn<RiwayatGaji, String> colNama = new TableColumn<>("Nama Pegawai");
        colNama.setPrefWidth(255);
        colNama.setMinWidth(235);
        colNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNamaKaryawan() + " (" + d.getValue().getIdKaryawan() + ")"));

        TableColumn<RiwayatGaji, String> colJabatan = new TableColumn<>("Jabatan & Status");
        colJabatan.setPrefWidth(340);
        colJabatan.setMinWidth(320);
        colJabatan.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getJabatan() + " • " + d.getValue().getStatusPegawai()));

        TableColumn<RiwayatGaji, String> colPeriode = new TableColumn<>("Periode Gaji");
        colPeriode.setPrefWidth(175);
        colPeriode.setMinWidth(165);
        colPeriode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPeriodeFormatted()));

        TableColumn<RiwayatGaji, String> colTglBayar = new TableColumn<>("Tanggal Cair");
        colTglBayar.setPrefWidth(190);
        colTglBayar.setMinWidth(180);
        colTglBayar.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTanggalBayarFormatted()));

        TableColumn<RiwayatGaji, Number> colNominal = new TableColumn<>("Nominal Dibayarkan");
        colNominal.setPrefWidth(185);
        colNominal.setMinWidth(175);
        colNominal.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getNominalDibayar()));
        colNominal.setCellFactory(col -> new TableCell<RiwayatGaji, Number>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("Rp%,.0f", item.doubleValue()).replace(',', '.'));
                    setStyle("-fx-font-weight: bold; -fx-text-fill: #15803D;");
                }
            }
        });

        TableColumn<RiwayatGaji, String> colCatatan = new TableColumn<>("Catatan");
        colCatatan.setPrefWidth(225);
        colCatatan.setMinWidth(215);
        colCatatan.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCatatan()));
        colCatatan.setCellFactory(col -> new TableCell<RiwayatGaji, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label badge = new Label(item);
                    if (item.startsWith("Tepat Waktu")) {
                        badge.setStyle("-fx-background-color: #DCFCE7; -fx-text-fill: #15803D; -fx-font-weight: bold; -fx-font-size: 12px; -fx-padding: 4 12; -fx-background-radius: 20;");
                    } else {
                        badge.setStyle("-fx-background-color: #FEE2E2; -fx-text-fill: #B91C1C; -fx-font-weight: bold; -fx-font-size: 12px; -fx-padding: 4 12; -fx-background-radius: 20;");
                    }
                    setGraphic(badge);
                    setText(null);
                }
            }
        });

        tabel.getColumns().addAll(colTrx, colNama, colJabatan, colPeriode, colTglBayar, colNominal, colCatatan);
        tabel.setItems(FXCollections.observableArrayList(mainApp.getListRiwayatGaji()));

        tabel.setFixedCellSize(50);
        tabel.prefHeightProperty().bind(
            Bindings.min(
                520,
                Bindings.max(1, Bindings.size(tabel.getItems())).multiply(50).add(78)
            )
        );
        tabel.minHeightProperty().bind(tabel.prefHeightProperty());
        tabel.maxHeightProperty().bind(tabel.prefHeightProperty());

        tableContainer.getChildren().add(tabel);
        layout.getChildren().addAll(textHeader, tableContainer);
        return layout;
    }

    /**
     * Menyusun tampilan halaman Riwayat Karyawan yang memuat arsip mantan pegawai
     * yang telah mengundurkan diri, pensiun, atau menyelesaikan kontrak.
     *
     * @return Kontainer {@link VBox} halaman Riwayat Karyawan.
     */
    private VBox buatHalamanRiwayatResign() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(35, 42, 35, 42));

        VBox textHeader = new VBox(5);
        Label lblJudul = new Label("Riwayat Karyawan");
        lblJudul.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        lblJudul.setTextFill(Color.web(COLOR_TEXT_DARK));
        Label lblSubJudul = new Label("Arsip mantan pegawai yang telah mengundurkan diri, pensiun, atau menyelesaikan kontrak.");
        lblSubJudul.setFont(Font.font("Segoe UI", 14));
        lblSubJudul.setTextFill(Color.web(COLOR_TEXT_MUTED));
        textHeader.getChildren().addAll(lblJudul, lblSubJudul);

        VBox tableContainer = new VBox();
        tableContainer.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-padding: 16;");
        tableContainer.setEffect(new DropShadow(18, Color.rgb(0, 0, 0, 0.04)));
        tableContainer.setMaxHeight(Region.USE_PREF_SIZE);

        TableView<RiwayatResign> tabel = new TableView<>();
        tabel.getStyleClass().add("modern-table");
        tabel.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        tabel.setPlaceholder(new Label("Belum ada arsip karyawan yang berhenti atau pensiun."));

        TableColumn<RiwayatResign, String> colId = new TableColumn<>("ID");
        colId.setPrefWidth(85);
        colId.setMinWidth(80);
        colId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getIdKaryawan()));

        TableColumn<RiwayatResign, String> colNama = new TableColumn<>("Nama Mantan Pegawai");
        colNama.setPrefWidth(220);
        colNama.setMinWidth(200);
        colNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNamaKaryawan()));

        TableColumn<RiwayatResign, String> colJabDept = new TableColumn<>("Jabatan & Departemen");
        colJabDept.setPrefWidth(285);
        colJabDept.setMinWidth(265);
        colJabDept.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getJabatanTerakhir() + " (" + d.getValue().getDepartemen() + ")"));

        TableColumn<RiwayatResign, String> colMasaKerja = new TableColumn<>("Periode Bekerja");
        colMasaKerja.setPrefWidth(365);
        colMasaKerja.setMinWidth(350);
        colMasaKerja.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().getTanggalMasukFormatted() + " s/d " + d.getValue().getTanggalBerhentiFormatted() + " (" + d.getValue().getMasaKerjaTahun() + " Thn)"
        ));

        TableColumn<RiwayatResign, String> colAlasan = new TableColumn<>("Keterangan");
        colAlasan.setPrefWidth(235);
        colAlasan.setMinWidth(220);
        colAlasan.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKeterangan()));
        colAlasan.setCellFactory(col -> new TableCell<RiwayatResign, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label badge = new Label(item);
                    badge.setStyle("-fx-background-color: #FEE2E2; -fx-text-fill: #B91C1C; -fx-font-weight: bold; -fx-font-size: 12px; -fx-padding: 4 12; -fx-background-radius: 20;");
                    setGraphic(badge);
                    setText(null);
                }
            }
        });

        tabel.getColumns().addAll(colId, colNama, colJabDept, colMasaKerja, colAlasan);
        tabel.setItems(FXCollections.observableArrayList(mainApp.getListRiwayatResign()));

        tabel.setFixedCellSize(50);
        tabel.prefHeightProperty().bind(
            Bindings.min(
                520,
                Bindings.max(1, Bindings.size(tabel.getItems())).multiply(50).add(78)
            )
        );
        tabel.minHeightProperty().bind(tabel.prefHeightProperty());
        tabel.maxHeightProperty().bind(tabel.prefHeightProperty());

        tableContainer.getChildren().add(tabel);
        layout.getChildren().addAll(textHeader, tableContainer);
        return layout;
    }

    /**
     * Menampilkan jendela modal form untuk menambah pegawai baru atau memperbarui data pegawai yang sudah ada,
     * lengkap dengan validasi keunikan ID Pegawai.
     *
     * @param targetEdit   Objek {@link Karyawan} yang akan diedit, atau {@code null} untuk mode tambah baru.
     * @param masterData   Koleksi utama data karyawan yang ditampilkan pada tabel direktori.
     * @param tabel        Komponen {@link TableView} direktori karyawan untuk penyegaran tampilan.
     * @param updateFilter Callback {@link Runnable} untuk memperbarui filter dan informasi jumlah data.
     */
    private void tampilkanFormPegawai(Karyawan targetEdit, ObservableList<Karyawan> masterData,
                                      TableView<Karyawan> tabel, Runnable updateFilter) {
        boolean isEdit = (targetEdit != null);
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL); 
        stage.setTitle(isEdit ? "Edit Data Pegawai" : "Registrasi Pegawai Baru");

        VBox layout = new VBox(14);
        layout.setPadding(new Insets(28));
        layout.setStyle("-fx-background-color: #FFFFFF;");

        Label lblJudul = new Label(isEdit ? "Edit Data: " + targetEdit.getNama() : "Form Input Karyawan");
        lblJudul.setFont(Font.font("Segoe UI", FontWeight.BOLD, 21));
        lblJudul.setTextFill(Color.web(COLOR_TEXT_DARK));

        TextField txtId = buatTextField("ID Pegawai (Contoh: T-07)");
        TextField txtNama = buatTextField("Nama Lengkap");
        TextField txtJabatan = buatTextField("Nama Jabatan (Contoh: IT Support)");

        ComboBox<Departemen> cmbDept = new ComboBox<>();
        cmbDept.getItems().addAll(mainApp.getListDepartemen());
        cmbDept.setPrefWidth(350);
        cmbDept.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 14px;");
        cmbDept.setCellFactory(cb -> new ListCell<Departemen>() {
            @Override
            protected void updateItem(Departemen item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : item.getNamaDepartemen());
            }
        });
        cmbDept.setButtonCell(new ListCell<Departemen>() {
            @Override
            protected void updateItem(Departemen item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : item.getNamaDepartemen());
            }
        });
        cmbDept.setValue(mainApp.getListDepartemen().get(0));

        Label lblTglMasuk = new Label("Tanggal Masuk Perusahaan:");
        lblTglMasuk.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 13));
        lblTglMasuk.setTextFill(Color.web(COLOR_TEXT_MUTED));

        DatePicker dpTanggalMasuk = new DatePicker(LocalDate.now());
        dpTanggalMasuk.setPrefWidth(350);

        ComboBox<String> cmbTipe = new ComboBox<>();
        cmbTipe.getItems().addAll("Karyawan Tetap", "Freelance");
        cmbTipe.setValue("Karyawan Tetap");
        cmbTipe.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 14px; -fx-pref-width: 350px;");

        TextField txtGajiPokok = buatTextField("Gaji Pokok Jabatan (Rp)");
        TextField txtTarifJam = buatTextField("Tarif Upah Per Jam (Rp)");
        txtTarifJam.setVisible(false);
        txtTarifJam.setManaged(false);

        Runnable syncFormTipe = () -> {
            if ("Freelance".equals(cmbTipe.getValue())) {
                txtGajiPokok.setText("0");
                txtGajiPokok.setDisable(true);
                txtTarifJam.setVisible(true);
                txtTarifJam.setManaged(true);
            } else {
                if (!isEdit) txtGajiPokok.clear();
                txtGajiPokok.setDisable(false);
                txtTarifJam.setVisible(false);
                txtTarifJam.setManaged(false);
            }
        };
        cmbTipe.setOnAction(e -> syncFormTipe.run());

        if (isEdit) {
            txtId.setText(targetEdit.getId());
            txtId.setDisable(true);
            txtNama.setText(targetEdit.getNama());
            txtJabatan.setText(targetEdit.getJabatan().getNamaJabatan());
            if (targetEdit.getDepartemen() != null) cmbDept.setValue(targetEdit.getDepartemen());
            dpTanggalMasuk.setValue(targetEdit.getTanggalMasuk());
            cmbTipe.setDisable(true);

            if (targetEdit instanceof Freelance) {
                cmbTipe.setValue("Freelance");
                txtTarifJam.setText(String.format("%.0f", ((Freelance) targetEdit).getTarifPerJam()));
            } else {
                cmbTipe.setValue("Karyawan Tetap");
                txtGajiPokok.setText(String.format("%.0f", targetEdit.getGajiPokok()));
            }
            syncFormTipe.run();
        }

        Button btnSimpan = new Button(isEdit ? "Simpan Perubahan" : "Simpan Data Karyawan");
        btnSimpan.setStyle("-fx-background-color: " + COLOR_PRIMARY + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12; -fx-background-radius: 8; -fx-pref-width: 350px; -fx-cursor: hand;");
        
        btnSimpan.setOnAction(e -> {
            try {
                String id = txtId.getText().trim();
                String nama = txtNama.getText().trim();
                String namaJab = txtJabatan.getText().trim();
                Departemen deptDipilih = cmbDept.getValue();
                LocalDate tglMasuk = dpTanggalMasuk.getValue();
                double gapok = Double.parseDouble(txtGajiPokok.getText());

                if (id.isEmpty() || nama.isEmpty() || namaJab.isEmpty() || tglMasuk == null || deptDipilih == null) {
                    throw new IllegalArgumentException("Semua kolom wajib diisi!");
                }

                Jabatan jabBaru = new Jabatan(namaJab, gapok);

                if (isEdit) {
                    Departemen deptLama = targetEdit.getDepartemen();
                    targetEdit.setNama(nama);
                    targetEdit.setJabatan(jabBaru);
                    targetEdit.setTanggalMasuk(tglMasuk);
                    mainApp.pindahDepartemen(targetEdit, deptLama, deptDipilih);
                    if (targetEdit instanceof Freelance) {
                        ((Freelance) targetEdit).setTarifPerJam(Double.parseDouble(txtTarifJam.getText()));
                    }
                    tabel.refresh();
                } else {
                    for (Karyawan k : mainApp.getListKaryawan()) {
                        if (k.getId().equalsIgnoreCase(id)) {
                            throw new IllegalArgumentException("ID Pegawai '" + id + "' sudah digunakan oleh " + k.getNama() + "!");
                        }
                    }
                    for (RiwayatResign r : mainApp.getListRiwayatResign()) {
                        if (r.getIdKaryawan().equalsIgnoreCase(id)) {
                            throw new IllegalArgumentException("ID Pegawai '" + id + "' sudah pernah digunakan oleh mantan pegawai (" + r.getNamaKaryawan() + ")!");
                        }
                    }

                    Karyawan kBaru;
                    if ("Freelance".equals(cmbTipe.getValue())) {
                        double tarif = Double.parseDouble(txtTarifJam.getText());
                        kBaru = new Freelance(id, nama, jabBaru, deptDipilih, tarif, tglMasuk);
                    } else {
                        kBaru = new KaryawanTetap(id, nama, jabBaru, deptDipilih, tglMasuk);
                    }
                    mainApp.tambahKaryawan(kBaru);
                    masterData.add(kBaru);
                }

                updateFilter.run();
                stage.close(); 

            } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.ERROR, "Gaji dan Tarif HARUS berupa angka valid tanpa huruf/titik/koma!").show();
            } catch (Exception ex) {
                Alert err = new Alert(Alert.AlertType.ERROR, ex.getMessage());
                err.getDialogPane().setMinWidth(440);
                err.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
                err.show();
            }
        });

        VBox tglBox = new VBox(5, lblTglMasuk, dpTanggalMasuk);
        layout.getChildren().addAll(lblJudul, txtId, txtNama, cmbDept, txtJabatan, tglBox, cmbTipe, txtGajiPokok, txtTarifJam, btnSimpan);
        
        Scene s = new Scene(layout, 400, 600);
        stage.setScene(s);
        stage.showAndWait();
    }

    /**
     * Membuat komponen input teks standar dengan placeholder dan styling seragam.
     *
     * @param prompt Teks petunjuk (placeholder) pada kolom input.
     * @return Objek {@link TextField} yang sudah dikonfigurasi.
     */
    private TextField buatTextField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 14px; -fx-padding: 11; -fx-background-radius: 8; -fx-border-color: #CBD5E1; -fx-border-radius: 8; -fx-background-color: white;");
        return tf;
    }

    /**
     * Mengambil objek Scene JavaFX utama dari antarmuka aplikasi.
     *
     * @return Objek {@link Scene} utama untuk dipasang pada Stage.
     */
    public Scene getScene() { return scene; }
}