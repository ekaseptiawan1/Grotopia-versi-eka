# EKA GROTOPIA

EKA GROTOPIA adalah game sandbox 2D pixel-art orisinal untuk Android. Target utama proyek ini adalah aplikasi Android native menggunakan Kotlin dan Android Studio, bukan website atau WebView.

## Proyek Android
Buka folder repository ini melalui Android Studio, tunggu Gradle sync, lalu jalankan konfigurasi `app` pada perangkat Android atau emulator dalam orientasi landscape.

Panduan build: [ANDROID_BUILD.md](ANDROID_BUILD.md)

Package name: `com.eka.grotopia`

## Fondasi game yang tersedia
- Aplikasi Android native Kotlin.
- Dunia tile 2D dengan terrain sederhana.
- Kontrol sentuh untuk bergerak, melompat, menambang, dan memasang blok.
- Tampilan full-screen landscape dan penghitung koin demo.
- Dependensi Firebase Android Auth, Firestore, dan Realtime Database sudah ditambahkan.

## Firebase Android
Daftarkan aplikasi Android di Firebase Console dengan package name `com.eka.grotopia`, unduh `google-services.json`, lalu letakkan di folder `app/`. Konfigurasi Firebase Web yang ada di `firebase-config.js` hanya untuk prototipe browser lama dan tidak dipakai oleh aplikasi Android native.

## Tahap pengembangan berikutnya
Google sign-in Android, penyimpanan akun/inventaris, sinkronisasi dunia dan gerakan multiplayer, chat, farming, trading aman, aset pixel-art final, pengujian perangkat, serta APK release masih perlu dibuat dan diuji. Versi Android saat ini adalah fondasi game awal, belum game online lengkap.

## Catatan
Prototipe browser lama masih tersimpan sebagai arsip pengembangan. Fokus pengembangan aktif adalah aplikasi Android native.
