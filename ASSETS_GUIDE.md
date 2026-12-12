# Panduan Penamaan Aset Gambar — Tile Match

Aplikasi **Tile Match** sudah berjalan menggunakan ilustrasi *placeholder* vektor floral pastel secara otomatis.  
Saat gambar Anda sudah siap, cukup taruh file `.png` ke folder di bawah ini dengan nama file **persis** seperti tabel berikut (tanpa perlu mengubah kode atau kompilasi ulang — cukup klik **"Muat Ulang Aset"** di aplikasi atau jalankan ulang).

---

## 1. Aset Tile Bunga (`assets/tiles/`)

Letakkan di folder: `assets/tiles/`  
**Rekomendasi format:** `.png` dengan latar belakang transparan (`256x256` px atau `128x128` px, rasio 1:1).  
*Catatan:* Bentuk blok tile 2.5D (kotak cream, bayangan, sudut membulat, efek terkunci/dipilih) sudah digambar otomatis oleh aplikasi, sehingga gambar Anda cukup berupa ilustrasi bunganya saja.

| Jenis Bunga | Nama File Wajib | Dipakai di Layout |
|---|---|---|
| Cherry Blossom (Sakura) | `assets/tiles/tile_cherry_blossom.png` | Semua layout |
| Sunflower (Matahari) | `assets/tiles/tile_sunflower.png` | Semua layout |
| Lavender | `assets/tiles/tile_lavender.png` | Semua layout |
| Daisy | `assets/tiles/tile_daisy.png` | Semua layout |
| Tulip | `assets/tiles/tile_tulip.png` | Semua layout |
| Hydrangea | `assets/tiles/tile_hydrangea.png` | Semua layout |
| Rose (Mawar) | `assets/tiles/tile_rose.png` | Garden Pavilion & Bloom Terrace |
| Lotus (Teratai) | `assets/tiles/tile_lotus.png` | Garden Pavilion & Bloom Terrace |

---

## 2. Aset Background (`assets/backgrounds/`) — *Opsional*

Jika tidak diisi, aplikasi akan menampilkan background taman bunga pastel bawaan.

| Kegunaan | Nama File Wajib | Rekomendasi Ukuran |
|---|---|---|
| Latar Halaman Menu Utama | `assets/backgrounds/bg_menu.png` | `1280x800` px atau `1920x1080` px |
| Latar Halaman Papan Game | `assets/backgrounds/bg_board.png` | `1280x800` px atau `1920x1080` px |
