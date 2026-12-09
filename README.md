# 🐄 TernakKU – Aplikasi Manajemen Peternakan

TernakKU merupakan aplikasi mobile berbasis Android yang dikembangkan menggunakan **Kotlin** dan **Jetpack Compose**. Aplikasi ini dibuat untuk membantu pengelolaan data katalog hewan ternak melalui integrasi dengan RESTful API berbasis Node.js, Express, dan MySQL.

Aplikasi menerapkan arsitektur **Model-View-ViewModel (MVVM)** serta sistem keamanan menggunakan **JSON Web Token (JWT)** untuk memastikan bahwa pengelolaan data hanya dapat dilakukan oleh pengguna yang telah terautentikasi.

## ✨ Fitur Aplikasi

- **Login** – Autentikasi pengguna menggunakan email dan password.
- **JWT Authentication** – Menyimpan token untuk mengamankan komunikasi dengan API.
- **Menampilkan Katalog** – Melihat daftar hewan ternak dari server.
- **Pencarian Katalog** – Mencari data hewan ternak berdasarkan kata kunci.
- **Tambah Katalog** – Menambahkan data hewan ternak baru.
- **Detail Katalog** – Melihat informasi lengkap hewan ternak.
- **Edit Katalog** – Memperbarui informasi hewan ternak.
- **Hapus Katalog** – Menghapus data hewan ternak.
- **Logout** – Mengakhiri sesi pengguna dan menghapus token autentikasi.

## 🛠️ Teknologi yang Digunakan

### Mobile Application
- Kotlin
- Jetpack Compose
- Material 3
- Navigation Compose
- MVVM Architecture
- ViewModel
- Kotlin Coroutines
- Retrofit
- OkHttp
- Kotlin Serialization

### Backend
- Node.js
- Express.js
- MySQL
- Sequelize ORM
- JSON Web Token (JWT)

## 🏗️ Arsitektur Aplikasi

Aplikasi menggunakan pola arsitektur **MVVM** dengan pembagian tanggung jawab sebagai berikut:

- **Model Data** – Mengelola struktur data katalog, autentikasi, dan state UI.
- **Repository** – Menghubungkan ViewModel dengan layanan REST API.
- **ViewModel** – Mengelola state aplikasi, validasi input, dan proses bisnis.
- **UI Controller** – Mengatur navigasi antarhalaman menggunakan Navigation Compose.
- **UI** – Menampilkan antarmuka aplikasi menggunakan Jetpack Compose.

## 📱 Halaman Aplikasi

1. Login
2. Home / Daftar Katalog
3. Tambah Katalog
4. Detail Katalog
5. Edit Katalog

## 🔐 Sistem Keamanan

TernakKU menggunakan JSON Web Token (JWT) sebagai mekanisme autentikasi dan otorisasi.

- Pengguna harus melakukan login sebelum mengakses fitur pengelolaan katalog.
- Token autentikasi disimpan melalui TokenStore.
- Setiap permintaan API yang membutuhkan autentikasi mengirimkan token melalui HTTP Authorization Header dengan skema Bearer.
- Penanganan error dilakukan ketika terjadi kegagalan komunikasi dengan API atau sesi autentikasi tidak valid.

## ⚙️ Konfigurasi dan Instalasi

### 1. Clone Repository

```bash
git clone https://github.com/USERNAME/UCP2PAM_4NIMBELAKANG.git
```

### 2. Buka Project

Buka project menggunakan Android Studio, kemudian tunggu proses Gradle Sync selesai.

### 3. Jalankan Backend API

Clone repository backend:

```bash
git clone https://github.com/PascalPPshaa/ternak-be.git
```

Import dependencies backend dan jalankan server sesuai konfigurasi yang tersedia pada project backend.

### 4. Konfigurasi Base URL

Sesuaikan alamat Base URL Retrofit pada aplikasi Android dengan alamat server backend yang sedang digunakan.

### 5. Jalankan Aplikasi

Jalankan aplikasi melalui Android Studio menggunakan emulator atau perangkat Android.

## 📂 Struktur Repository

Repository memiliki dua branch utama:

- `main` – Berisi source code aplikasi mobile Android Kotlin.
- `backend` – Berisi source code RESTful API.

## 📖 Dokumentasi API

Dokumentasi endpoint REST API dapat dilihat melalui Postman:

[Dokumentasi REST API TernakKU](https://documenter.getpostman.com/view/41303003/2sBXqKnedr#e7f7849c-8e45-4b6d-ad8c-9aefb64638c1)

Repository backend:

[GitHub – TernakKU Backend](https://github.com/PascalPPshaa/ternak-be)

## 👨‍💻 Pengembang

Project ini dibuat untuk memenuhi tugas **UCP 2 Praktikum Aplikasi Mobile (PAM)**.

**Nama:** [Nama Mahasiswa]  
**NIM:** [NIM Mahasiswa]  
**Kelas:** [Kelas]

---

**TernakKU – Digitalisasi Manajemen Peternakan.**
