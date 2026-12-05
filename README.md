# MedicGo Android App

Aplikasi mobile layanan kesehatan MedicGo berbasis Kotlin, XML, ViewBinding, dan RecyclerView untuk registrasi pasien, login, dan pencarian dokter.

## Fitur Utama
- **Registrasi & Autentikasi:** Halaman login dan pendaftaran pengguna baru (register.kt).
- **Pencarian Dokter Real-time:** Filter daftar dokter berdasarkan kata kunci di layar discovery.
- **Daftar Dokter RecyclerView:** Menampilkan profil dokter secara efisien melalui doctor_adapter.

## Tech Stack
- **Bahasa & Framework:** Kotlin, Android SDK (XML Layouts, ViewBinding)
- **Database / Backend:** REST API / Local Client Integration
- **Autentikasi & Tools:** RecyclerView, Material Components

## Struktur Projek
```text
MedicGo/
├── app/src/main/java/com/example/medicgo/
│   ├── MainActivity.kt
│   ├── register.kt
│   ├── discovery.kt
│   └── doctor_adapter.kt
├── app/src/main/res/
└── build.gradle.kts
```

## Cara Menjalankan / Build
1. Buka folder projek menggunakan **Android Studio**.
2. Tunggu hingga proses **Gradle Sync** selesai mengunduh seluruh dependensi.
3. Pilih emulator Android atau perangkat fisik (USB Debugging aktif), lalu klik **Run (`Shift + F10`)** atau jalankan:
   ```bash
   ./gradlew assembleDebug
   ```
