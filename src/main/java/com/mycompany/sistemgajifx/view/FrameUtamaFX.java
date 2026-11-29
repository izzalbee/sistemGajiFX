package com.mycompany.sistemgajifx.view;

import com.mycompany.sistemgajifx.model.*;
import com.mycompany.sistemgajifx.controller.MainFX;

import java.util.Comparator;
import java.util.Optional;
import javafx.beans.property.SimpleDoubleProperty;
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
import javafx.scene.Cursor;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Class View yang mengurus pembangunan antarmuka visual (UI) utama aplikasi.
 * Dilengkapi dengan Dashboard KPI (statistik jumlah pegawai dan estimasi total gaji), 
 * pencarian real-time (FilteredList), pengurutan dinamis (SortedList), filter kategori, 
 * serta manajemen tambah dan hapus data pegawai.
 */
public class FrameUtamaFX {
    
    /** Kanvas tampilan UI (Scene) utama yang siap dirender oleh JavaFX. */
    private Scene scene;
    
    /** Referensi balik ke Main Controller untuk akses data dan navigasi antar frame. */
    private MainFX mainApp;
    
    /** Menyimpan referensi objek karyawan yang sedang dipilih pengguna pada tabel. */
    private Karyawan karyawanTerpilih;
    
    /** Kontainer tata letak utama yang membagi layar menjadi area sidebar (kiri) dan konten (tengah). */
    private BorderPane rootLayout;
    
    /** Kode warna heksadesimal untuk latar belakang utama aplikasi. */
    private final String COLOR_BG = "#F1F5F9"; 
    
    /** Kode warna heksadesimal untuk panel sidebar navigasi. */
    private final String COLOR_SIDEBAR = "#4F46E5"; 
    
    /** Kode warna heksadesimal aksen biru utama. */
    private final String COLOR_PRIMARY = "#3B82F6"; 
    
    /** Kode warna heksadesimal untuk teks utama bertema gelap. */
    private final String COLOR_TEXT_DARK = "#0F172A"; 
    
    /** Kode warna heksadesimal untuk teks pendukung bertema redup. */
    private final String COLOR_TEXT_MUTED = "#64748B"; 

    /**
     * Constructor untuk membentuk FrameUtamaFX dan langsung merakit komponen antarmukanya.
     * 
     * @param mainApp Objek referensi milik MainFX sebagai pengendali utama aplikasi.
     */
    public FrameUtamaFX(MainFX mainApp) {
        this.mainApp = mainApp;
        buatTampilanUtama();
    }

    /**
     * Merakit kerangka tata letak utama (BorderPane) dengan menempatkan panel Sidebar 
     * di sisi kiri dan halaman Dashboard sebagai tampilan awal di bagian tengah.
     */
    private void buatTampilanUtama() {
        rootLayout = new BorderPane();
        rootLayout.setStyle("-fx-background-color: " + COLOR_BG + ";");
        rootLayout.setLeft(buatSidebar());
        rootLayout.setCenter(buatHalamanDashboard());
        this.scene = new Scene(rootLayout, 1150, 720);
    }

    /**
     * Membangun komponen sidebar navigasi di sisi kiri layar yang berisi logo aplikasi 
     * serta tombol perpindahan halaman antara Overview dan Employee Data.
     * 
     * @return VBox yang berisi elemen logo dan tombol-tombol menu navigasi.
     */
    private VBox buatSidebar() {
        VBox sidebar = new VBox(20);
        sidebar.setPrefWidth(250);
        sidebar.setStyle("-fx-background-color: " + COLOR_SIDEBAR + "; -fx-padding: 30 20;");
        
        DropShadow shadow = new DropShadow(25, Color.rgb(0, 0, 0, 0.1));
        shadow.setOffsetX(5);
        sidebar.setEffect(shadow);

        Label lblLogo1 = new Label("Pay");
        lblLogo1.setFont(Font.font("Segoe UI", FontWeight.BOLD, 30));
        lblLogo1.setTextFill(Color.WHITE); 
        
        Label lblLogo2 = new Label("Roll.");
        lblLogo2.setFont(Font.font("Segoe UI", FontWeight.BOLD, 30));
        lblLogo2.setTextFill(Color.web("#A5B4FC")); 
        
        HBox logoBox = new HBox(lblLogo1, lblLogo2);
        logoBox.setAlignment(Pos.CENTER_LEFT);
        VBox.setMargin(logoBox, new Insets(0, 0, 40, 0));

        Button btnDashboard = buatTombolMenu("Overview");
        Button btnDataKaryawan = buatTombolMenu("Employee Data");

        btnDashboard.setOnAction(e -> rootLayout.setCenter(buatHalamanDashboard()));
        btnDataKaryawan.setOnAction(e -> rootLayout.setCenter(buatHalamanDataKaryawan()));

        sidebar.getChildren().addAll(logoBox, btnDashboard, btnDataKaryawan);
        return sidebar;
    }

    /**
     * Membuat komponen tombol navigasi sidebar dengan gaya kustom dan efek hover.
     * 
     * @param teks Teks label yang akan ditampilkan pada tombol menu.
     * @return Komponen Button dengan styling modern dan event hover.
     */
    private Button buatTombolMenu(String teks) {
        Button btn = new Button(teks);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 15));
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #C7D2FE; -fx-padding: 15 20; -fx-background-radius: 8;");
        btn.setCursor(Cursor.HAND);
        
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #4338CA; -fx-text-fill: white; -fx-padding: 15 20; -fx-background-radius: 8;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #C7D2FE; -fx-padding: 15 20; -fx-background-radius: 8;"));
        return btn;
    }

    /**
     * Membangun halaman Dashboard Insight yang menyajikan statistik populasi karyawan 
     * (Total, Tetap, dan Freelance) serta kartu estimasi total beban gaji bulanan perusahaan.
     * 
     * @return VBox yang berisi header perusahaan dan kumpulan kartu statistik.
     */
    private VBox buatHalamanDashboard() {
        VBox layout = new VBox(30);
        layout.setPadding(new Insets(40));

        VBox headerText = new VBox(5);
        Label lblCompany = new Label("PT MAJU BERSAMA");
        lblCompany.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        lblCompany.setTextFill(Color.web(COLOR_PRIMARY));

        Label lblWelcome = new Label("Dashboard Insight");
        lblWelcome.setFont(Font.font("Segoe UI", FontWeight.BOLD, 36));
        lblWelcome.setTextFill(Color.web(COLOR_TEXT_DARK)); 
        
        Label lblSubWelcome = new Label("Pantau ringkasan performa dan pengeluaran gaji perusahaan secara real-time.");
        lblSubWelcome.setFont(Font.font("Segoe UI", 16));
        lblSubWelcome.setTextFill(Color.web(COLOR_TEXT_MUTED));
        headerText.getChildren().addAll(lblCompany, lblWelcome, lblSubWelcome);

        HBox gridKartu = new HBox(20);
        
        int totalKaryawan = mainApp.getListKaryawan().size();
        long totalTetap = mainApp.getListKaryawan().stream().filter(k -> k instanceof KaryawanTetap).count();
        long totalFreelance = mainApp.getListKaryawan().stream().filter(k -> k instanceof Freelance).count();
        
        double totalPengeluaran = mainApp.getListKaryawan().stream()
                .mapToDouble(Karyawan::hitungGaji)
                .sum();
        String formatPengeluaran = String.format("Rp%,.0f", totalPengeluaran).replace(',', '.');

        gridKartu.getChildren().addAll(
            buatKartuBerwarna("Total Karyawan", String.valueOf(totalKaryawan), "#3B82F6", "#2563EB", 190),
            buatKartuBerwarna("Karyawan Tetap", String.valueOf(totalTetap), "#10B981", "#059669", 190),
            buatKartuBerwarna("Freelance", String.valueOf(totalFreelance), "#F59E0B", "#D97706", 190)
        );

        VBox kartuAnggaran = buatKartuBerwarna("Estimasi Total Gaji Bulanan Perusahaan", formatPengeluaran, "#4F46E5", "#312E81", 610);

        layout.getChildren().addAll(headerText, gridKartu, kartuAnggaran);
        return layout;
    }

    /**
     * Membuat komponen kartu statistik (KPI Card) dengan latar belakang gradasi warna dan efek bayangan.
     * 
     * @param judul      Judul metrik yang ditampilkan pada bagian atas kartu.
     * @param angka      Nilai statistik utama yang ditampilkan dengan ukuran font besar.
     * @param colorStart Kode warna heksadesimal awal untuk gradasi linier.
     * @param colorEnd   Kode warna heksadesimal akhir untuk gradasi linier.
     * @param lebar      Lebar preferensi kartu dalam satuan piksel.
     * @return VBox yang telah ditata menyerupai kartu informasi modern.
     */
    private VBox buatKartuBerwarna(String judul, String angka, String colorStart, String colorEnd, double lebar) {
        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefWidth(lebar);
        card.setPrefHeight(140);
        
        String gradientStyle = String.format("-fx-background-color: linear-gradient(to bottom right, %s, %s); -fx-background-radius: 16; -fx-padding: 25;", colorStart, colorEnd);
        card.setStyle(gradientStyle);
        
        DropShadow shadow = new DropShadow(20, Color.rgb(0, 0, 0, 0.15));
        shadow.setOffsetY(10);
        card.setEffect(shadow);

        Label lblJudul = new Label(judul);
        lblJudul.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 15));
        lblJudul.setTextFill(Color.WHITE);
        lblJudul.setOpacity(0.9);

        Label lblAngka = new Label(angka);
        lblAngka.setFont(Font.font("Segoe UI", FontWeight.BOLD, 38));
        lblAngka.setTextFill(Color.WHITE);

        card.getChildren().addAll(lblJudul, lblAngka);
        return card;
    }

    /**
     * Menentukan kategori departemen berdasarkan kata kunci pada nama jabatan pegawai.
     * 
     * @param k Objek Karyawan yang akan dideteksi departemennya.
     * @return Nama departemen ("IT & Product", "HRD", "Finance", atau "Marketing").
     */
    private String deteksiDepartemen(Karyawan k) {
        String jab = k.getJabatan().getNamaJabatan().toLowerCase();
        if (jab.contains("it") || jab.contains("programmer") || jab.contains("developer") || jab.contains("ui/ux")) {
            return "IT & Product";
        } else if (jab.contains("hrd")) {
            return "HRD";
        } else if (jab.contains("finance")) {
            return "Finance";
        } else {
            return "Marketing";
        }
    }

    /**
     * Membangun halaman Direktori Karyawan yang memuat kontrol pencarian real-time (FilteredList),
     * filter status pegawai, pengurutan dinamis (SortedList), tabel direktori interaktif,
     * serta tombol aksi tambah, hapus, dan lihat detail gaji.
     * 
     * @return VBox yang berisi seluruh antarmuka pengelolaan direktori karyawan.
     */
    private VBox buatHalamanDataKaryawan() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(35, 40, 35, 40));

        // 1. HEADER & TOMBOL TAMBAH
        HBox headerBox = new HBox();
        headerBox.setAlignment(Pos.CENTER_LEFT);

        VBox textHeader = new VBox(5);
        Label lblJudul = new Label("Direktori Karyawan");
        lblJudul.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        lblJudul.setTextFill(Color.web(COLOR_TEXT_DARK));
        Label lblSubJudul = new Label("Cari, urutkan, dan kelola data seluruh pegawai perusahaan.");
        lblSubJudul.setFont(Font.font("Segoe UI", 14));
        lblSubJudul.setTextFill(Color.web(COLOR_TEXT_MUTED));
        textHeader.getChildren().addAll(lblJudul, lblSubJudul);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnTambah = new Button("+ Tambah Pegawai");
        btnTambah.setStyle("-fx-background-color: #10B981; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI'; -fx-padding: 10 20; -fx-background-radius: 8; -fx-cursor: hand;");
        btnTambah.setOnMouseEntered(e -> btnTambah.setStyle("-fx-background-color: #059669; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI'; -fx-padding: 10 20; -fx-background-radius: 8; -fx-cursor: hand;"));
        btnTambah.setOnMouseExited(e -> btnTambah.setStyle("-fx-background-color: #10B981; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI'; -fx-padding: 10 20; -fx-background-radius: 8; -fx-cursor: hand;"));

        headerBox.getChildren().addAll(textHeader, spacer, btnTambah);

        // 2. CONTROL BAR: SEARCH, FILTER TIPE, & SORTING
        HBox controlBar = new HBox(12);
        controlBar.setAlignment(Pos.CENTER_LEFT);
        controlBar.setStyle("-fx-background-color: white; -fx-padding: 12 16; -fx-background-radius: 10;");
        DropShadow barShadow = new DropShadow(10, Color.rgb(0, 0, 0, 0.03));
        controlBar.setEffect(barShadow);

        TextField txtSearch = new TextField();
        txtSearch.setPromptText("Cari ID, Nama, Posisi, atau Departemen...");
        txtSearch.setPrefWidth(320);
        txtSearch.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13px; -fx-padding: 8 12; -fx-background-radius: 6; -fx-border-color: #CBD5E1; -fx-border-radius: 6;");

        ComboBox<String> cmbFilterTipe = new ComboBox<>();
        cmbFilterTipe.getItems().addAll("Semua Tipe", "Karyawan Tetap", "Freelance");
        cmbFilterTipe.setValue("Semua Tipe");
        cmbFilterTipe.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13px; -fx-background-radius: 6;");

        ComboBox<String> cmbUrutkan = new ComboBox<>();
        cmbUrutkan.getItems().addAll(
            "Urutkan: Default",
            "Nama (A - Z)",
            "Nama (Z - A)",
            "Gaji Tertinggi",
            "Gaji Terendah",
            "ID Pegawai (A - Z)"
        );
        cmbUrutkan.setValue("Urutkan: Default");
        cmbUrutkan.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13px; -fx-background-radius: 6;");

        Label lblInfoHasil = new Label();
        lblInfoHasil.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 13));
        lblInfoHasil.setTextFill(Color.web(COLOR_TEXT_MUTED));

        Region barSpacer = new Region();
        HBox.setHgrow(barSpacer, Priority.ALWAYS);

        controlBar.getChildren().addAll(txtSearch, cmbFilterTipe, cmbUrutkan, barSpacer, lblInfoHasil);

        // 3. TABEL KARYAWAN
        VBox tableContainer = new VBox();
        tableContainer.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-padding: 10;");
        DropShadow tableShadow = new DropShadow(15, Color.rgb(0, 0, 0, 0.04));
        tableContainer.setEffect(tableShadow);

        TableView<Karyawan> tabel = new TableView<>();
        tabel.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: transparent;" +
            "-fx-font-family: 'Segoe UI';" +
            "-fx-font-size: 13.5px;" +
            "-fx-table-cell-border-color: transparent;" +
            "-fx-selection-bar: #EEF2FF;" +             
            "-fx-selection-bar-non-focused: #EEF2FF;" + 
            "-fx-selection-bar-text: #4F46E5;"          
        );
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabel.setPlaceholder(new Label("Tidak ada data karyawan yang sesuai dengan pencarian."));
        
        TableColumn<Karyawan, String> colId = new TableColumn<>("ID");
        colId.setMaxWidth(90);
        colId.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getId()));

        TableColumn<Karyawan, String> colNama = new TableColumn<>("Nama Lengkap");
        colNama.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNama()));

        TableColumn<Karyawan, String> colDept = new TableColumn<>("Departemen");
        colDept.setCellValueFactory(data -> new SimpleStringProperty(deteksiDepartemen(data.getValue())));
        
        TableColumn<Karyawan, String> colJabatan = new TableColumn<>("Posisi");
        colJabatan.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getJabatan().getNamaJabatan()));

        TableColumn<Karyawan, String> colTipe = new TableColumn<>("Status");
        colTipe.setMaxWidth(120);
        colTipe.setCellValueFactory(data -> new SimpleStringProperty(
            data.getValue() instanceof KaryawanTetap ? "Tetap" : "Freelance"
        ));

        TableColumn<Karyawan, Number> colGaji = new TableColumn<>("Total Gaji");
        colGaji.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().hitungGaji()));
        colGaji.setCellFactory(col -> new TableCell<Karyawan, Number>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("Rp%,.0f", item.doubleValue()).replace(',', '.'));
                }
            }
        });

        tabel.getColumns().addAll(colId, colNama, colDept, colJabatan, colTipe, colGaji);
        
        tabel.setRowFactory(tv -> {
            TableRow<Karyawan> row = new TableRow<>();
            row.selectedProperty().addListener((obs, wasSelected, isNowSelected) -> {
                if (isNowSelected) row.setStyle(""); 
            });
            row.setOnMouseEntered(event -> {
                if (!row.isEmpty() && !row.isSelected()) row.setStyle("-fx-background-color: #F8FAFC; -fx-cursor: hand;");
            });
            row.setOnMouseExited(event -> {
                if (!row.isEmpty() && !row.isSelected()) row.setStyle(""); 
            });
            return row;
        });

        // 4. LOGIKA WRAPPING: ObservableList -> FilteredList -> SortedList
        ObservableList<Karyawan> masterData = FXCollections.observableArrayList(mainApp.getListKaryawan());
        FilteredList<Karyawan> filteredData = new FilteredList<>(masterData, p -> true);
        SortedList<Karyawan> sortedData = new SortedList<>(filteredData);

        sortedData.comparatorProperty().bind(tabel.comparatorProperty());
        tabel.setItems(sortedData);

        Runnable updateFilter = () -> {
            String keyword = txtSearch.getText() == null ? "" : txtSearch.getText().toLowerCase().trim();
            String tipeDipilih = cmbFilterTipe.getValue();

            filteredData.setPredicate(karyawan -> {
                if ("Karyawan Tetap".equals(tipeDipilih) && !(karyawan instanceof KaryawanTetap)) {
                    return false;
                }
                if ("Freelance".equals(tipeDipilih) && !(karyawan instanceof Freelance)) {
                    return false;
                }

                if (keyword.isEmpty()) {
                    return true;
                }

                return karyawan.getId().toLowerCase().contains(keyword)
                    || karyawan.getNama().toLowerCase().contains(keyword)
                    || karyawan.getJabatan().getNamaJabatan().toLowerCase().contains(keyword)
                    || deteksiDepartemen(karyawan).toLowerCase().contains(keyword);
            });

            lblInfoHasil.setText("Menampilkan " + sortedData.size() + " dari " + masterData.size() + " pegawai");
        };

        updateFilter.run();

        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> updateFilter.run());
        cmbFilterTipe.setOnAction(e -> updateFilter.run());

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
                case "ID Pegawai (A - Z)":
                    sortedData.setComparator(Comparator.comparing(Karyawan::getId, String.CASE_INSENSITIVE_ORDER));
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

        // 5. TOMBOL AKSI BAWAH (HAPUS & LIHAT DETAIL)
        Button btnHapus = new Button("Hapus Pegawai");
        btnHapus.setStyle("-fx-background-color: #EF4444; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI'; -fx-padding: 11 22; -fx-background-radius: 8; -fx-cursor: hand;");
        btnHapus.setDisable(true);
        btnHapus.setOnMouseEntered(e -> {
            if (!btnHapus.isDisabled()) btnHapus.setStyle("-fx-background-color: #DC2626; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI'; -fx-padding: 11 22; -fx-background-radius: 8; -fx-cursor: hand;");
        });
        btnHapus.setOnMouseExited(e -> {
            if (!btnHapus.isDisabled()) btnHapus.setStyle("-fx-background-color: #EF4444; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI'; -fx-padding: 11 22; -fx-background-radius: 8; -fx-cursor: hand;");
        });

        Button btnLihatDetail = new Button("Lihat Detail Gaji");
        btnLihatDetail.setStyle("-fx-background-color: " + COLOR_SIDEBAR + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI'; -fx-padding: 11 25; -fx-background-radius: 8; -fx-cursor: hand;");
        btnLihatDetail.setDisable(true);
        btnLihatDetail.setOnMouseEntered(e -> {
            if(!btnLihatDetail.isDisabled()) btnLihatDetail.setStyle("-fx-background-color: #4338CA; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI'; -fx-padding: 11 25; -fx-background-radius: 8; -fx-cursor: hand;");
        });
        btnLihatDetail.setOnMouseExited(e -> {
            if(!btnLihatDetail.isDisabled()) btnLihatDetail.setStyle("-fx-background-color: " + COLOR_SIDEBAR + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI'; -fx-padding: 11 25; -fx-background-radius: 8; -fx-cursor: hand;");
        });

        tabel.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            karyawanTerpilih = newSel;
            boolean kosong = (newSel == null);
            btnLihatDetail.setDisable(kosong);
            btnHapus.setDisable(kosong);
        });

        btnTambah.setOnAction(e -> tampilkanFormTambah(masterData, updateFilter));
        btnLihatDetail.setOnAction(e -> mainApp.bukaFrameDetail(karyawanTerpilih));

        btnHapus.setOnAction(e -> {
            if (karyawanTerpilih != null) {
                Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
                konfirmasi.setTitle("Konfirmasi Hapus");
                konfirmasi.setHeaderText("Hapus data " + karyawanTerpilih.getNama() + "?");
                konfirmasi.setContentText("Data yang dihapus tidak dapat dikembalikan.");
                Optional<ButtonType> hasil = konfirmasi.showAndWait();
                if (hasil.isPresent() && hasil.get() == ButtonType.OK) {
                    mainApp.hapusKaryawan(karyawanTerpilih);
                    masterData.remove(karyawanTerpilih);
                    updateFilter.run();
                }
            }
        });

        HBox bottomBox = new HBox(12, btnHapus, btnLihatDetail);
        bottomBox.setAlignment(Pos.CENTER_RIGHT);

        layout.getChildren().addAll(headerBox, controlBar, tableContainer, bottomBox);
        return layout;
    }

    /**
     * Membuka jendela dialog modal (Pop-up Window) untuk registrasi pegawai baru secara dinamis.
     * Formulir menyesuaikan kolom isian berdasarkan tipe pegawai yang dipilih (Karyawan Tetap atau Freelance)
     * dan langsung memperbarui daftar pencarian serta pengurutan pada tabel.
     * 
     * @param masterData   ObservableList utama yang menampung seluruh data karyawan pada tampilan tabel.
     * @param updateFilter Fungsi callback untuk memperbarui predikat filter dan indikator jumlah data.
     */
    private void tampilkanFormTambah(ObservableList<Karyawan> masterData, Runnable updateFilter) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL); 
        stage.setTitle("Registrasi Pegawai Baru");

        VBox layout = new VBox(20);
        layout.setPadding(new Insets(30));
        layout.setStyle("-fx-background-color: #FFFFFF;");

        Label lblJudul = new Label("Form Input Karyawan");
        lblJudul.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        lblJudul.setTextFill(Color.web(COLOR_TEXT_DARK));

        TextField txtId = buatTextField("ID Pegawai (Contoh: T-07)");
        TextField txtNama = buatTextField("Nama Lengkap");
        TextField txtJabatan = buatTextField("Nama Jabatan (Contoh: IT Support)");
        
        ComboBox<String> cmbTipe = new ComboBox<>();
        cmbTipe.getItems().addAll("Karyawan Tetap", "Freelance");
        cmbTipe.setValue("Karyawan Tetap");
        cmbTipe.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 14px; -fx-background-radius: 8; -fx-pref-width: 350px;");

        TextField txtGajiPokok = buatTextField("Gaji Pokok Jabatan (Rp)");
        TextField txtSpesifik = buatTextField("Masa Kerja (Dalam Tahun)");

        cmbTipe.setOnAction(e -> {
            if(cmbTipe.getValue().equals("Freelance")) {
                txtGajiPokok.setText("0");
                txtGajiPokok.setDisable(true); 
                txtSpesifik.setPromptText("Tarif Upah Per Jam (Rp)");
                txtSpesifik.clear();
            } else {
                txtGajiPokok.clear();
                txtGajiPokok.setDisable(false);
                txtSpesifik.setPromptText("Masa Kerja (Dalam Tahun)");
                txtSpesifik.clear();
            }
        });

        Button btnSimpan = new Button("Simpan Data Karyawan");
        btnSimpan.setStyle("-fx-background-color: " + COLOR_PRIMARY + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12; -fx-background-radius: 8; -fx-pref-width: 350px; -fx-cursor: hand;");
        
        btnSimpan.setOnAction(e -> {
            try {
                String id = txtId.getText().trim();
                String nama = txtNama.getText().trim();
                String namaJab = txtJabatan.getText().trim();
                double gapok = Double.parseDouble(txtGajiPokok.getText());
                int nilaiSpesifik = Integer.parseInt(txtSpesifik.getText()); 

                if(id.isEmpty() || nama.isEmpty() || namaJab.isEmpty()) {
                    throw new IllegalArgumentException("Semua kolom teks harus diisi!");
                }

                Jabatan jab = new Jabatan(namaJab, gapok);
                Karyawan kBaru;

                if(cmbTipe.getValue().equals("Freelance")) {
                    kBaru = new Freelance(id, nama, jab, nilaiSpesifik);
                } else {
                    kBaru = new KaryawanTetap(id, nama, jab, new Tunjangan(nilaiSpesifik));
                }

                mainApp.tambahKaryawan(kBaru);
                masterData.add(kBaru);
                updateFilter.run();
                stage.close(); 

            } catch (NumberFormatException ex) {
                Alert a = new Alert(Alert.AlertType.ERROR, "Gaji, Tarif, dan Masa Kerja HARUS berupa angka bulat tanpa huruf/titik/koma!");
                a.show();
            } catch (Exception ex) {
                Alert a = new Alert(Alert.AlertType.ERROR, ex.getMessage());
                a.show();
            }
        });

        layout.getChildren().addAll(lblJudul, txtId, txtNama, txtJabatan, cmbTipe, txtGajiPokok, txtSpesifik, btnSimpan);
        
        Scene s = new Scene(layout, 380, 520);
        stage.setScene(s);
        stage.showAndWait();
    }

    /**
     * Membuat komponen kolom isian teks (TextField) dengan gaya visual seragam.
     * 
     * @param prompt Teks petunjuk (placeholder) yang muncul saat kolom masih kosong.
     * @return Komponen TextField yang telah diberi styling border dan padding.
     */
    private TextField buatTextField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 14px; -fx-padding: 12; -fx-background-radius: 8; -fx-border-color: #CBD5E1; -fx-border-radius: 8; -fx-background-color: white;");
        return tf;
    }

    /**
     * Mengambil kanvas tampilan utama (Scene) yang telah dirakit lengkap.
     * 
     * @return Objek Scene milik FrameUtamaFX.
     */
    public Scene getScene() {
        return scene;
    }
}