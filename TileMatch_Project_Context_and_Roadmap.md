# Project Context: Tile Match

> Dokumen konteks untuk diberikan kepada AI agent yang membantu
> perencanaan, desain, implementasi, dan dokumentasi proyek.

## 1. Ringkasan Proyek

**Nama proyek:** Tile Match\
**Subjudul/konsep:** Floral Puzzle Game\
**Jenis aplikasi:** Desktop puzzle game\
**Inspirasi mekanisme:** Mahjong Solitaire\
**Bahasa pemrograman:** Java\
**GUI:** Java Swing\
**Database:** MySQL melalui JDBC, jika memang diperlukan atau diwajibkan
oleh ketentuan praktikum.

Tile Match adalah permainan puzzle single-player yang meminta pemain
mencocokkan dua tile dengan simbol bunga yang sama. Tile disusun pada
sebuah papan permainan. Pemain hanya dapat memilih tile yang memenuhi
aturan aksesibilitas tertentu, sehingga permainan membutuhkan observasi,
strategi, dan perencanaan langkah.

Permainan terinspirasi dari Mahjong Solitaire, tetapi **bukan permainan
Mahjong tradisional**. Simbol Mahjong akan diganti dengan ilustrasi
bunga. Tema visual yang dituju adalah pastel floral dengan kedalaman
visual (soft 2.5D), bukan antarmuka flat yang seluruh elemennya hanya
berupa warna polos.

## 2. Identitas dan Arah Visual

### Tema

-   Floral, cozy, playful, dan whimsical.
-   Palet warna hijau, cream, kuning, emas pastel yang lembut.
-   Tampilan memiliki depth dan tidak terasa datar.
-   Ilustrasi bunga menjadi identitas utama permainan.

### Arah desain

-   Gunakan pendekatan **soft 2.5D**: ilustrasi sederhana dengan
    highlight, bayangan lembut, tekstur ringan, dan kesan volume.
-   Tile dapat menggunakan sudut membulat, bayangan, highlight, dan
    sedikit efek terangkat.
-   Background dapat mengambil inspirasi dari taman bunga atau botanical
    garden.
-   Panel permainan harus tetap memiliki kontras yang cukup agar tile
    mudah dibaca.
-   Efek visual seperti animasi kelopak bunga atau partikel dapat
    dipertimbangkan setelah gameplay utama berfungsi.

### Palet warna awal

Palet berikut merupakan titik awal dan masih dapat disesuaikan: - Soft
pink: `#F7DDE5` - Lavender: `#E7DDF5` - Sage green: `#DCEBDD` - Butter
yellow: `#F8EBCB` - Cream: `#F7F0E4` - Powder blue: `#C9DDEB`

### Simbol tile

Gunakan ilustrasi bunga yang mudah dibedakan, misalnya: - Cherry
blossom - Sunflower - Lavender - Daisy - Tulip - Hydrangea

Daftar bunga, jumlah jenis simbol, dan jumlah tile belum final. Pastikan
setiap simbol memiliki keterbacaan yang baik pada ukuran tile kecil.

## 3. Konsep dan Aturan Gameplay

### Mekanisme dasar

1.  Permainan menampilkan papan berisi tile dengan simbol bunga.
2.  Pemain memilih tile yang sedang bebas atau dapat diakses.
3.  Pemain memilih tile kedua dengan simbol yang sama.
4.  Jika kedua simbol cocok, pasangan tile dihapus dari papan.
5.  Jika tidak cocok, tile tidak dihapus dan pilihan kembali ke keadaan
    awal.
6.  Permainan berlanjut sampai seluruh tile berhasil dihapus atau pemain
    tidak memiliki langkah valid / waktu habis, sesuai aturan akhir yang
    diputuskan.

### Aturan Mahjong Solitaire yang menjadi acuan

Pada variasi Mahjong Solitaire yang umum, tile dapat dipilih jika: -
Tidak tertutup oleh tile lain dari atas. - Setidaknya salah satu sisi
horizontalnya (kiri atau kanan) terbuka.

Aturan final harus disesuaikan dengan bentuk papan dan variasi permainan
yang dipilih. Jangan mengasumsikan semua variasi Mahjong Solitaire
memakai aturan identik.

### Hal gameplay yang masih perlu diputuskan

-   Bentuk dan susunan papan: grid sederhana, bertingkat, atau layout
    khusus.
-   Jumlah jenis bunga dan jumlah total tile.
-   Apakah semua tile memiliki pasangan yang seimbang.
-   Apakah permainan memakai countdown timer.
-   Apakah ada batas jumlah langkah.
-   Apakah tersedia hint, shuffle, atau undo.
-   Definisi game over: waktu habis, tidak ada pasangan valid, atau
    keduanya.
-   Apakah papan dijamin selalu dapat diselesaikan.
-   Apakah skor dihitung berdasarkan pasangan, waktu, sisa langkah, atau
    kombinasi.
-   Apakah ada level atau hanya satu mode permainan.

Jangan menganggap fitur yang belum diputuskan sebagai kebutuhan wajib.
Tandai sebagai **TBD (to be decided)** sampai tim menyetujuinya.

## 4. Tujuan Akademik dan Konteks Praktikum PBO

Proyek ini dibuat untuk praktikum Pemrograman Berorientasi Objek (PBO)
menggunakan Java. Implementasi diharapkan menunjukkan penerapan konsep
OOP secara masuk akal, bukan sekadar menambahkan class atau inheritance
tanpa alasan.

Konsep yang dapat diterapkan: - Encapsulation untuk menjaga akses dan
perubahan state objek. - Abstraction untuk mendefinisikan perilaku umum
bila memang diperlukan. - Inheritance untuk hubungan turunan yang
benar-benar memiliki relasi "is-a". - Polymorphism untuk perilaku
berbeda melalui tipe atau interface yang sama. - Composition/association
untuk hubungan antarkomponen permainan. - Event handling pada interaksi
mouse dan tombol GUI. - Thread atau mekanisme timer untuk proses yang
berjalan berkala, bila dibutuhkan. - JDBC dan DAO untuk akses database,
bila database digunakan.

Perhatikan bahwa Java Swing memiliki Event Dispatch Thread (EDT).
Pembaruan komponen Swing harus dilakukan dengan aman melalui EDT.
Hindari menjalankan pekerjaan berat di EDT karena dapat membuat GUI
tidak responsif.

## 5. Batasan dan Prinsip Pengembangan

-   Fokus utama adalah game single-player.
-   Platform utama adalah desktop.
-   Teknologi GUI yang direncanakan adalah Java Swing.
-   Hindari menambahkan fitur besar seperti multiplayer, akun online,
    atau server kecuali diminta oleh dosen dan disetujui tim.
-   Jangan menambahkan library eksternal sebelum memastikan aturan
    praktikum mengizinkannya.
-   Database tidak wajib secara otomatis. Gunakan MySQL/JDBC hanya jika
    ada kebutuhan nyata atau ketentuan penilaian.
-   Prioritaskan core gameplay yang benar sebelum animasi, suara, dan
    kosmetik.
-   Pisahkan model/logika permainan dari komponen GUI agar kode lebih
    mudah diuji dan dirawat.
-   Gunakan UML sebagai rancangan awal, lalu perbarui jika implementasi
    berubah.
-   Hindari membuat class, interface, abstract class, atau thread hanya
    demi menunjukkan istilah materi. Setiap elemen harus memiliki alasan
    desain.

## 6. Roadmap dan Milestone

Roadmap dibagi menjadi lima fase. Setiap checklist harus menghasilkan
keluaran yang dapat diperiksa.

------------------------------------------------------------------------

# PHASE 1 --- PROJECT INITIATION & PLANNING

## M1 --- Inisiasi dan Penentuan Konsep

-   [ ] Menentukan nama dan identitas proyek.
-   [ ] Menentukan genre permainan (Tile Matching Puzzle).
-   [ ] Menentukan referensi mekanisme permainan (Mahjong Solitaire).
-   [ ] Menentukan tema visual (Floral / Pastel).
-   [ ] Menentukan target pengguna.
-   [ ] Menentukan platform aplikasi (Desktop).
-   [ ] Menentukan tujuan pengembangan aplikasi.
-   [ ] Menyusun latar belakang proyek.
-   [ ] Menyusun deskripsi singkat permainan.
-   [ ] Menentukan batasan dan ruang lingkup proyek.
-   [ ] Menentukan teknologi yang akan digunakan.
-   [ ] Mengidentifikasi ketentuan dan batasan praktikum PBO.
-   [ ] Mengidentifikasi pembagian tugas anggota tim.

**Deliverable:** Dokumen inisiasi proyek dan deskripsi sistem.

## M2 --- Analisis Kebutuhan dan Aturan Permainan

### Analisis pengguna

-   [ ] Menentukan aktor yang terlibat.
-   [ ] Menentukan kebutuhan pemain.
-   [ ] Menentukan alur interaksi pemain dengan aplikasi.

### Analisis gameplay

-   [ ] Menentukan tujuan permainan.
-   [ ] Menentukan mekanisme pemilihan tile.
-   [ ] Menentukan aturan tile yang dapat dipilih (free tile).
-   [ ] Menentukan aturan pencocokan dua tile.
-   [ ] Menentukan perilaku ketika tile tidak cocok.
-   [ ] Menentukan perilaku ketika tile berhasil dicocokkan.
-   [ ] Menentukan kondisi kemenangan.
-   [ ] Menentukan kondisi kekalahan atau game over.
-   [ ] Menentukan mekanisme restart.
-   [ ] Menentukan mekanisme shuffle atau bantuan jika diperlukan.
-   [ ] Menentukan jumlah dan jenis tile.
-   [ ] Menentukan sistem penyusunan tile di papan.
-   [ ] Menentukan apakah permainan memiliki batas waktu.

### Analisis fitur dan kebutuhan sistem

-   [ ] Menentukan fitur utama permainan.
-   [ ] Menentukan fitur tambahan.
-   [ ] Menentukan fitur di luar ruang lingkup proyek.
-   [ ] Mengidentifikasi kebutuhan fungsional.
-   [ ] Mengidentifikasi kebutuhan nonfungsional.
-   [ ] Menentukan kebutuhan perangkat lunak.
-   [ ] Menentukan kebutuhan perangkat keras.

**Deliverable:** Dokumen kebutuhan sistem (SRS sederhana) dan
spesifikasi aturan permainan.

------------------------------------------------------------------------

# PHASE 2 --- SYSTEM & GAME DESIGN

## M3 --- Perancangan Alur dan Logika Permainan

-   [ ] Membuat flowchart keseluruhan aplikasi.
-   [ ] Membuat flowchart proses memulai permainan.
-   [ ] Membuat flowchart pemilihan tile.
-   [ ] Membuat flowchart validasi tile bebas.
-   [ ] Membuat flowchart pencocokan tile.
-   [ ] Membuat flowchart penghapusan pasangan tile.
-   [ ] Membuat flowchart perhitungan skor.
-   [ ] Membuat flowchart kondisi menang dan kalah.
-   [ ] Membuat flowchart restart permainan.
-   [ ] Menentukan struktur dan representasi data papan permainan.
-   [ ] Menentukan algoritma pengacakan tile.
-   [ ] Menentukan mekanisme pengecekan kemungkinan langkah.

**Deliverable:** Flowchart dan rancangan algoritma gameplay.

## M4 --- Perancangan UI/UX

### Identitas visual

-   [ ] Menentukan color palette pastel.
-   [ ] Menentukan warna utama dan warna pendukung.
-   [ ] Menentukan jenis dan gaya tipografi.
-   [ ] Menentukan gaya ilustrasi bunga.
-   [ ] Menentukan gaya visual tile.
-   [ ] Menentukan gaya tombol dan komponen antarmuka.
-   [ ] Menentukan efek visual (shadow, gradient, highlight, depth).
-   [ ] Menentukan gaya background permainan.

### Perancangan halaman

-   [ ] Membuat rancangan halaman utama (Main Menu).
-   [ ] Membuat rancangan halaman pemilihan permainan atau level, jika
    diperlukan.
-   [ ] Membuat rancangan halaman permainan (Game Board).
-   [ ] Membuat rancangan halaman Pause.
-   [ ] Membuat rancangan pop-up kemenangan.
-   [ ] Membuat rancangan pop-up Game Over.
-   [ ] Membuat rancangan halaman hasil permainan.
-   [ ] Membuat rancangan halaman pengaturan jika diperlukan.

### Perancangan komponen game

-   [ ] Menentukan desain dan ukuran tile.
-   [ ] Menentukan variasi simbol bunga.
-   [ ] Menentukan tampilan tile yang dapat dipilih.
-   [ ] Menentukan tampilan tile yang tidak dapat dipilih.
-   [ ] Menentukan tampilan tile yang sedang dipilih.
-   [ ] Menentukan tampilan tile yang berhasil dicocokkan.
-   [ ] Menentukan posisi skor dan timer.
-   [ ] Menentukan posisi tombol kontrol permainan.
-   [ ] Menentukan efek animasi dan transisi.

### Prototype

-   [ ] Membuat wireframe setiap halaman.
-   [ ] Membuat desain visual high-fidelity.
-   [ ] Membuat prototype navigasi antarhalaman.
-   [ ] Mengevaluasi konsistensi desain.
-   [ ] Menyesuaikan desain dengan kemampuan Java Swing.

**Deliverable:** UI design, wireframe, dan prototype.

## M5 --- Perancangan UML dan Arsitektur OOP

### Use Case Diagram

-   [ ] Mengidentifikasi aktor.
-   [ ] Mengidentifikasi seluruh use case.
-   [ ] Membuat Use Case Diagram.
-   [ ] Membuat deskripsi setiap use case.

### Activity Diagram

-   [ ] Membuat Activity Diagram memulai permainan.
-   [ ] Membuat Activity Diagram pemilihan tile.
-   [ ] Membuat Activity Diagram pencocokan tile.
-   [ ] Membuat Activity Diagram penyelesaian permainan.

### Class Diagram

-   [ ] Mengidentifikasi kandidat class.
-   [ ] Menentukan atribut setiap class.
-   [ ] Menentukan method setiap class.
-   [ ] Menentukan access modifier.
-   [ ] Menentukan relasi antarkelas.
-   [ ] Menentukan inheritance jika diperlukan.
-   [ ] Menentukan abstract class dan interface jika diperlukan.
-   [ ] Membuat Class Diagram.
-   [ ] Mengevaluasi penerapan prinsip OOP.

### Sequence Diagram

-   [ ] Membuat Sequence Diagram pemilihan tile.
-   [ ] Membuat Sequence Diagram proses matching.
-   [ ] Membuat Sequence Diagram penyimpanan hasil permainan jika
    digunakan.

**Deliverable:** Dokumen UML dan rancangan arsitektur aplikasi.

## M6 --- Perancangan Database

*Dilaksanakan apabila database digunakan dalam proyek.*

-   [ ] Menentukan data yang perlu disimpan.
-   [ ] Menentukan kebutuhan penyimpanan data pemain.
-   [ ] Menentukan kebutuhan penyimpanan riwayat permainan.
-   [ ] Menentukan kebutuhan penyimpanan skor.
-   [ ] Mengidentifikasi entitas database.
-   [ ] Menentukan atribut setiap entitas.
-   [ ] Menentukan primary key.
-   [ ] Menentukan foreign key.
-   [ ] Menentukan relasi antartabel.
-   [ ] Membuat ERD.
-   [ ] Melakukan normalisasi jika diperlukan.
-   [ ] Menentukan tipe data setiap kolom.
-   [ ] Membuat rancangan struktur tabel.
-   [ ] Menentukan query CRUD yang dibutuhkan.

**Deliverable:** ERD, database schema, dan rancangan query SQL.

------------------------------------------------------------------------

# PHASE 3 --- DEVELOPMENT PREPARATION

## M7 --- Persiapan Lingkungan dan Struktur Proyek

-   [ ] Menentukan IDE yang digunakan.
-   [ ] Memastikan JDK terpasang.
-   [ ] Membuat project Java.
-   [ ] Menentukan struktur folder proyek.
-   [ ] Membuat package aplikasi.
-   [ ] Menyiapkan folder assets.
-   [ ] Menyiapkan aset ilustrasi bunga.
-   [ ] Menyiapkan aset tile.
-   [ ] Menyiapkan font dan ikon.
-   [ ] Menyiapkan library yang diizinkan.
-   [ ] Menyiapkan koneksi database jika digunakan.
-   [ ] Mengatur Git repository.
-   [ ] Menentukan aturan penamaan class, method, dan variabel.
-   [ ] Memastikan project dapat dijalankan.

**Deliverable:** Struktur proyek Java siap dikembangkan.

------------------------------------------------------------------------

# PHASE 4 --- IMPLEMENTATION

## M8 --- Implementasi Model dan Struktur OOP

-   [ ] Membuat class Tile.
-   [ ] Membuat class Flower atau representasi simbol bunga.
-   [ ] Membuat class GameBoard.
-   [ ] Membuat class Game.
-   [ ] Membuat class Player jika diperlukan.
-   [ ] Membuat class ScoreManager.
-   [ ] Membuat class TimerManager.
-   [ ] Membuat interface atau abstract class sesuai rancangan.
-   [ ] Mengimplementasikan encapsulation.
-   [ ] Mengimplementasikan inheritance jika diperlukan.
-   [ ] Mengimplementasikan polymorphism jika diperlukan.
-   [ ] Mengatur relasi antarkelas.
-   [ ] Menguji setiap class secara terpisah.

**Deliverable:** Struktur model dan logika dasar aplikasi.

## M9 --- Implementasi Core Gameplay

### Sistem papan

-   [ ] Membuat struktur data penyimpanan tile.
-   [ ] Membuat sistem inisialisasi papan.
-   [ ] Membuat sistem pengacakan simbol.
-   [ ] Membuat sistem penyusunan tile.
-   [ ] Memastikan jumlah tile berpasangan.

### Sistem pemilihan

-   [ ] Mengimplementasikan pemilihan tile.
-   [ ] Mengimplementasikan validasi tile bebas.
-   [ ] Mengimplementasikan status tile terpilih.
-   [ ] Mencegah pemilihan tile yang tidak valid.

### Sistem matching

-   [ ] Mengimplementasikan pemeriksaan kesamaan simbol.
-   [ ] Mengimplementasikan penghapusan pasangan yang cocok.
-   [ ] Mengimplementasikan penanganan pasangan yang tidak cocok.
-   [ ] Mengatur perubahan status papan setelah matching.

### Sistem permainan

-   [ ] Mengimplementasikan perhitungan skor.
-   [ ] Mengimplementasikan pengecekan kondisi menang.
-   [ ] Mengimplementasikan pengecekan kondisi tidak ada langkah valid.
-   [ ] Mengimplementasikan kondisi game over.
-   [ ] Mengimplementasikan restart.
-   [ ] Menguji seluruh logika gameplay tanpa GUI.

**Deliverable:** Core gameplay dapat berjalan tanpa antarmuka grafis.

## M10 --- Implementasi GUI dan Navigasi

-   [ ] Membuat JFrame utama.
-   [ ] Membuat halaman Main Menu.
-   [ ] Membuat halaman Game Board.
-   [ ] Membuat halaman Pause.
-   [ ] Membuat halaman hasil permainan.
-   [ ] Mengimplementasikan navigasi antarhalaman.
-   [ ] Mengimplementasikan komponen tile menggunakan Swing.
-   [ ] Mengimplementasikan tampilan simbol bunga.
-   [ ] Mengimplementasikan tampilan skor.
-   [ ] Mengimplementasikan tampilan timer.
-   [ ] Mengimplementasikan tombol kontrol.
-   [ ] Menghubungkan GUI dengan model permainan.
-   [ ] Mengimplementasikan MouseListener atau event handling.
-   [ ] Mengimplementasikan perubahan visual berdasarkan status tile.
-   [ ] Mengimplementasikan pop-up menang dan kalah.

**Deliverable:** GUI permainan terhubung dengan core gameplay.

## M11 --- Implementasi Thread dan Timer

-   [ ] Menentukan kebutuhan penggunaan thread.
-   [ ] Mengimplementasikan countdown timer.
-   [ ] Memisahkan proses timer dari Event Dispatch Thread (EDT), jika
    memakai proses terpisah.
-   [ ] Mengimplementasikan pembaruan tampilan timer melalui EDT.
-   [ ] Mengimplementasikan mekanisme pause timer.
-   [ ] Mengimplementasikan mekanisme resume timer.
-   [ ] Mengimplementasikan penghentian timer ketika permainan berakhir.
-   [ ] Menguji responsivitas GUI selama timer berjalan.
-   [ ] Memastikan tidak terjadi konflik akses data antarthread jika
    menggunakan thread terpisah.

**Deliverable:** Timer dan pengelolaan proses berjalan dengan baik.

## M12 --- Implementasi JDBC dan Database

*Dilaksanakan apabila database digunakan dalam proyek.*

-   [ ] Membuat database MySQL.
-   [ ] Membuat seluruh tabel.
-   [ ] Menambahkan JDBC Driver.
-   [ ] Membuat class DatabaseConnection.
-   [ ] Mengimplementasikan koneksi database.
-   [ ] Membuat class DAO.
-   [ ] Mengimplementasikan operasi Create.
-   [ ] Mengimplementasikan operasi Read.
-   [ ] Mengimplementasikan operasi Update jika diperlukan.
-   [ ] Mengimplementasikan operasi Delete jika diperlukan.
-   [ ] Mengimplementasikan penyimpanan hasil permainan.
-   [ ] Mengimplementasikan pengambilan riwayat permainan.
-   [ ] Mengimplementasikan leaderboard jika digunakan.
-   [ ] Menguji koneksi dan operasi database.

**Deliverable:** Aplikasi terintegrasi dengan database.

------------------------------------------------------------------------

# PHASE 5 --- TESTING & FINALIZATION

## M13 --- Integrasi dan Pengujian Sistem

-   [ ] Mengintegrasikan seluruh package.
-   [ ] Menguji navigasi antarhalaman.
-   [ ] Menguji inisialisasi papan.
-   [ ] Menguji pemilihan tile.
-   [ ] Menguji validasi tile bebas.
-   [ ] Menguji matching berhasil.
-   [ ] Menguji matching gagal.
-   [ ] Menguji penghitungan skor.
-   [ ] Menguji timer.
-   [ ] Menguji pause dan resume.
-   [ ] Menguji kondisi menang.
-   [ ] Menguji kondisi game over.
-   [ ] Menguji restart.
-   [ ] Menguji penyimpanan database jika digunakan.
-   [ ] Menguji pengambilan data jika digunakan.
-   [ ] Menguji berbagai kemungkinan interaksi pemain.
-   [ ] Memperbaiki bug yang ditemukan.

**Deliverable:** Hasil pengujian dan aplikasi yang stabil.

## M14 --- Polishing dan Penyempurnaan

-   [ ] Menyesuaikan warna dan konsistensi visual.
-   [ ] Menyempurnakan background permainan.
-   [ ] Menyempurnakan tampilan tile.
-   [ ] Menambahkan efek hover dan selected.
-   [ ] Menambahkan animasi matching jika memungkinkan.
-   [ ] Menambahkan efek suara jika memungkinkan.
-   [ ] Memperbaiki ukuran dan posisi komponen.
-   [ ] Mengoptimalkan penggunaan aset.
-   [ ] Memastikan tampilan tetap konsisten.
-   [ ] Melakukan pengujian ulang setelah perbaikan.

**Deliverable:** Aplikasi final dengan tampilan dan pengalaman pengguna
yang lebih baik.

## M15 --- Finalisasi dan Dokumentasi

-   [ ] Membersihkan kode yang tidak digunakan.
-   [ ] Memeriksa struktur package.
-   [ ] Memeriksa komentar dan dokumentasi kode.
-   [ ] Memastikan aplikasi dapat dijalankan dari awal.
-   [ ] Menyiapkan database final jika digunakan.
-   [ ] Membuat dokumentasi instalasi dan penggunaan.
-   [ ] Memperbarui diagram UML sesuai implementasi akhir.
-   [ ] Menyusun laporan proyek.
-   [ ] Menyiapkan slide presentasi.
-   [ ] Menyiapkan skenario demonstrasi.
-   [ ] Melakukan simulasi presentasi.
-   [ ] Menyiapkan file aplikasi untuk dikumpulkan.

**Deliverable:** Aplikasi final, laporan, dokumentasi, dan bahan
presentasi.

------------------------------------------------------------------------

## 7. Alur Besar Pengembangan

1.  **Planning (M1--M2):** Menentukan apa yang akan dibuat dan aturan
    permainannya.
2.  **Design (M3--M6):** Merancang logika, tampilan, UML, dan database.
3.  **Preparation (M7):** Menyiapkan lingkungan kerja dan struktur kode.
4.  **Development (M8--M12):** Membangun model, gameplay, GUI, thread,
    dan JDBC.
5.  **Testing & Finalization (M13--M15):** Menguji, memperbaiki, dan
    menyiapkan pengumpulan.

## 8. Keputusan yang Belum Final

Agent harus memperlakukan hal-hal berikut sebagai keputusan terbuka,
bukan fakta yang sudah disepakati:

-   Bentuk dan susunan papan tile.
-   Jumlah jenis bunga dan jumlah tile.
-   Aturan detail tile bebas sesuai layout yang dipilih.
-   Penggunaan timer dan durasinya.
-   Sistem skor.
-   Penggunaan hint, shuffle, undo, atau fitur bantuan.
-   Jumlah level atau mode permainan.
-   Penggunaan login pemain.
-   Penggunaan MySQL dan fitur riwayat skor/leaderboard.
-   Library eksternal yang diizinkan dosen.
-   Pembagian tugas anggota tim.
-   Deadline dan durasi setiap milestone.

## 9. Instruksi untuk AI Agent

Saat membantu proyek ini:

1.  Gunakan dokumen ini sebagai sumber konteks utama proyek.
2.  Jangan mengubah konsep utama Tile Match menjadi Mahjong tradisional.
    Permainan hanya mengambil inspirasi mekanisme Mahjong Solitaire;
    tema dan simbolnya floral.
3.  Jangan mengasumsikan fitur berstatus TBD sebagai fitur wajib.
4.  Sebelum menyarankan library, pastikan library tersebut sesuai dengan
    aturan praktikum.
5.  Utamakan solusi Java Swing dan Java standar kecuali ada alasan kuat
    untuk teknologi lain.
6.  Jelaskan keputusan teknis dengan bahasa yang mudah dipahami
    mahasiswa yang sedang mengerjakan praktikum PBO.
7.  Jaga agar implementasi tidak berlebihan untuk skala proyek
    praktikum.
8.  Pisahkan logika gameplay, model, GUI, dan akses database.
9.  Jangan membuat diagram atau kode yang bertentangan dengan aturan
    gameplay yang telah disepakati.
10. Ketika sebuah keputusan baru dibuat, catat perubahan tersebut dan
    tunjukkan bagian roadmap atau spesifikasi yang perlu diperbarui.
11. Bantu memecah milestone menjadi task yang lebih kecil bila diminta.
12. Jangan menandai pekerjaan selesai tanpa bukti bahwa deliverable atau
    hasilnya sudah dibuat dan diperiksa.

------------------------------------------------------------------------

**Status dokumen:** Konteks awal proyek. Spesifikasi gameplay dan fitur
yang masih terbuka perlu dikonfirmasi bersama tim sebelum implementasi.


---

## 10. Ketentuan Resmi Project Praktikum PBO

Bagian ini berisi ketentuan dari praktikum dan harus dijadikan acuan dalam perencanaan serta implementasi proyek.

### A. Ketentuan Implementasi

Proyek wajib mengimplementasikan konsep dan materi berikut:

- [ ] Inheritance
- [ ] Polymorphism
- [ ] Abstraction
- [ ] Interface
- [ ] GUI (Graphical User Interface)
- [ ] Thread / Multithreading
- [ ] JDBC (Java Database Connectivity)

**Catatan implementasi:**
- Seluruh konsep wajib dapat ditunjukkan dalam source code dan dijelaskan saat presentasi atau demonstrasi.
- Penerapan konsep harus memiliki fungsi yang jelas dalam arsitektur aplikasi.
- Jangan hanya membuat class atau interface yang tidak digunakan demi memenuhi daftar ketentuan.
- Penggunaan Thread harus memperhatikan Event Dispatch Thread (EDT) pada Java Swing.
- JDBC harus benar-benar digunakan untuk mengakses database, bukan hanya menambahkan library driver.

### B. Ketentuan Slide Presentasi

Slide presentasi wajib mencakup bagian berikut:

1. **Judul dan Nama Anggota Kelompok**
   - Nama proyek.
   - Nama seluruh anggota kelompok.

2. **Latar Belakang**
   - Permasalahan atau alasan pemilihan proyek.
   - Gambaran umum Tile Match.
   - Tujuan pengembangan aplikasi.

3. **UML**
   - Class Diagram.
   - ERD (Entity Relationship Diagram).
   - Use Case Diagram.

4. **Screenshot Demo Aplikasi**
   - Screenshot tampilan aplikasi.
   - Screenshot halaman atau fitur utama.
   - Screenshot yang cukup untuk memperlihatkan hasil implementasi.

### C. Output / Hasil Akhir yang Wajib Dikumpulkan

- [ ] Laporan Akhir (*Final Report*).
- [ ] Slide Presentasi (*Presentation Slides*).
- [ ] Source Code.
- [ ] Logbook setiap anggota (*Individual Member Logbook*).

### D. Dampak Ketentuan terhadap Roadmap

Ketentuan resmi di atas harus tercermin pada milestone dan deliverable proyek:

| Ketentuan | Bagian roadmap terkait | Bukti akhir |
|---|---|---|
| Inheritance | M5, M8 | Class Diagram dan source code |
| Polymorphism | M5, M8 | Class Diagram dan source code |
| Abstraction | M5, M8 | Abstract class / penerapan abstraksi dalam source code |
| Interface | M5, M8 | Interface dan implementasinya dalam source code |
| GUI | M4, M10 | Prototype dan aplikasi Java Swing |
| Thread | M5, M11 | Rancangan dan implementasi thread |
| JDBC | M6, M12 | ERD, database, DAO, dan koneksi JDBC |
| Class Diagram | M5, M15 | Diagram final sesuai implementasi |
| ERD | M6, M15 | ERD final sesuai database |
| Use Case | M5, M15 | Use Case Diagram final |
| Laporan Akhir | M15 | Dokumen laporan |
| Slide Presentasi | M15 | File presentasi |
| Source Code | M7–M15 | Source code final |
| Logbook Individu | Sepanjang proyek | Catatan aktivitas setiap anggota |

**Penting:** Karena JDBC termasuk ketentuan wajib, penggunaan database tidak lagi sekadar fitur opsional. Milestone M6 dan M12 harus dilaksanakan. Tim tetap perlu memastikan kebutuhan tabel dan fitur penyimpanan yang paling sederhana tetapi cukup untuk memenuhi ketentuan.

---

## 11. Checklist Kepatuhan Ketentuan Project

Gunakan checklist ini menjelang pengumpulan untuk memastikan seluruh ketentuan resmi sudah dipenuhi.

### Implementasi teknis
- [ ] Inheritance sudah diterapkan dan dapat dijelaskan.
- [ ] Polymorphism sudah diterapkan dan dapat dijelaskan.
- [ ] Abstraction sudah diterapkan dan dapat dijelaskan.
- [ ] Interface sudah diterapkan dan dapat dijelaskan.
- [ ] GUI sudah berjalan.
- [ ] Thread / multithreading sudah diterapkan.
- [ ] JDBC sudah terhubung dan digunakan untuk operasi database.

### Materi presentasi
- [ ] Slide judul dan anggota kelompok.
- [ ] Slide latar belakang.
- [ ] Class Diagram.
- [ ] ERD.
- [ ] Use Case Diagram.
- [ ] Screenshot demo aplikasi.

### Berkas pengumpulan
- [ ] Laporan Akhir.
- [ ] Slide Presentasi.
- [ ] Source Code.
- [ ] Logbook setiap anggota.

Checklist ini merupakan pemeriksaan akhir. Status selesai harus didasarkan pada implementasi atau dokumen yang benar-benar tersedia dan sudah diperiksa.
