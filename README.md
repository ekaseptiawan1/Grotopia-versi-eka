# EKA GROTOPIA

EKA GROTOPIA adalah game sandbox 2D pixel-art orisinal untuk Android. Target utama proyek ini adalah aplikasi Android native menggunakan Kotlin dan Android Studio, bukan website atau WebView.

## Proyek Android
Buka folder repository ini melalui Android Studio, tunggu Gradle sync, lalu jalankan konfigurasi `app` pada perangkat Android atau emulator dengan Google Play services dalam orientasi landscape.

Panduan build dan pengujian: [ANDROID_BUILD.md](ANDROID_BUILD.md)

- Android application ID: `com.id.grotopia`
- Kotlin namespace: `com.eka.grotopia`

## Fondasi game yang tersedia
- Aplikasi Android native Kotlin.
- Dunia tile 2D dengan terrain sederhana.
- Kontrol sentuh untuk bergerak, melompat, menambang, dan memasang blok.
- Tampilan full-screen landscape dan penghitung koin demo.
- Google login wajib melalui Android Credential Manager dan Firebase Authentication.
- Profil pemain disinkronkan ke Cloud Firestore sebelum dunia game dibuka.

## Data akun pemain
Dokumen profil disimpan di `ekaProfiles/{Firebase Auth UID}` dan mencakup UID, nama Google, email, URL foto profil, provider login, waktu pembuatan profil, dan waktu login terakhir. UID Firebase menjadi kunci pemain untuk fitur chat dan multiplayer berikutnya.

## Firebase Android
Aplikasi Android memakai `app/google-services.json`. Pastikan Google provider aktif di Firebase Authentication, SHA-1/SHA-256 debug sudah didaftarkan, Cloud Firestore sudah dibuat, dan aturan dari `firestore.rules` sudah dipublikasikan. Konfigurasi Firebase Web di `firebase-config.js` hanya untuk prototipe browser lama.

## Tahap pengembangan berikutnya
Uji Gradle sync dan login di perangkat, lalu lanjutkan ke sinkronisasi dunia dan gerakan multiplayer, chat, inventaris persisten, farming, trading aman, aset pixel-art final, dan APK release.

## Catatan
Prototipe browser lama masih tersimpan sebagai arsip pengembangan. Fokus pengembangan aktif adalah aplikasi Android native.

## Build APK otomatis

Setiap perubahan kode Android akan menjalankan GitHub Actions **Build EKA GROTOPIA APK**. Setelah proses berhasil, unduh artefak `eka-grotopia-debug-apk` dari halaman Actions. APK debug tersedia untuk pengujian, bukan rilis produksi.

Build pipeline: Android SDK packages are installed explicitly by GitHub Actions before compiling the debug APK.
