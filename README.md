# EKA GROTOPIA

Game sandbox 2D pixel-art orisinal dengan identitas EKA. Proyek ini berisi prototipe browser dan fondasi backend Firebase.

## Menjalankan versi lokal
Buka `index.html` melalui server lokal atau Firebase Hosting. Modul online memakai JavaScript ES modules sehingga jangan menjalankannya dengan cara membuka file langsung melalui `file://`.

## Menyiapkan Firebase
1. Buat project di Firebase Console.
2. Tambahkan aplikasi Web dan salin konfigurasi SDK ke `firebase-config.js` (ganti semua nilai `ISI_...`).
3. Aktifkan Authentication > Google dan atur alamat domain aplikasi pada Authorized domains.
4. Buat Cloud Firestore dan Realtime Database.
5. Pasang Firebase CLI, jalankan `firebase login`, lalu `firebase use --add` untuk memilih project.
6. Deploy rules dan hosting: `firebase deploy --only firestore:rules,database,hosting`.
7. Deploy fungsi: `cd functions && npm install && cd .. && firebase deploy --only functions`.

**Penting:** Jangan commit private key/service account ke repository. Konfigurasi web Firebase bukan service-account secret, tetapi batasi domain dan aktifkan App Check sebelum peluncuran publik.

## Fitur saat ini
- Dunia tile 2D, gerakan, lompatan, blok, inventaris, XP, dan koin demo.
- Penyimpanan progres lokal di browser.
- Fondasi Firebase Google sign-in, daftar/buat dunia, chat realtime, dan presence online setelah konfigurasi Firebase diisi.
- Firestore rules dan Realtime Database rules awal.
- Cloud Function contoh untuk alur persetujuan trade.

## Belum selesai / batasan prototipe
- Posisi pemain belum dihubungkan ke karakter yang dirender dalam game; presence saat ini hanya fondasi backend.
- Perubahan tile belum disinkronkan antar pemain dan hak edit dunia masih dibatasi pemilik.
- Farming, inventaris server-authoritative, dan transfer item trading belum diimplementasikan. Fungsi trade contoh hanya mencatat status persetujuan; belum memindahkan item.
- Belum ada matchmaking, moderasi chat, anti-cheat, rate limiting lengkap, atau build Android.
- Sebelum dipakai publik, perlu pengujian rules, validasi input server, App Check, moderasi, backup, dan audit biaya.

## Kontrol
- Desktop: A/D atau tombol panah untuk bergerak, W/↑/Spasi untuk lompat, E untuk menghancurkan, Q untuk memasang.
- Ponsel: tombol arah, lompat, HANCURKAN, dan PASANG.

Semua kode dan aset prototipe dibuat khusus untuk EKA GROTOPIA. Game ini terinspirasi genre sandbox platformer, bukan salinan kode, aset, karakter, atau merek Growtopia.
