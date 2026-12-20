# NotaKu — Catatan ala Keep dengan Jetpack Compose Material 3

Aplikasi catatan Android penuh animasi: kartu warna-warni, checklist, tag, pin,
arsip, sampah, pencarian, dan sinkronisasi ke **Cloud Firestore**.

## Fitur

- 🎨 Kartu catatan dengan 8 pilihan warna + tampilan grid / list (morphing animasi)
- 📌 Pin, 🏷 tag, 🔍 pencarian instan
- ☑ Mode teks atau checklist
- 📦 Arsip & 🗑 sampah (pulihkan / hapus permanen)
- ✨ Animasi: kartu muncul berurutan (staggered), transisi layar slide+fade,
  FAB yang berubah jadi tombol "Batal", palet warna dengan skala animasi
- 🌗 Material You (dynamic color) di Android 12+, fallback palet ungu-biru
- ☁ Upload ke Firestore: per catatan, semua sekaligus, atau tarik dari cloud
- 💾 Catatan tersimpan otomatis di file lokal (`filesDir/notes.json`)

## Menjalankan

1. Buka folder ini di **Android Studio** (Koala 2024.1 atau lebih baru, JDK 17).
2. Siapkan Firebase:
   - Buka <https://console.firebase.google.com>, buat project.
   - Aktifkan **Firestore Database** (mode tes cukup untuk coba-coba).
   - Project settings → *Your apps* → tambah **Android app** dengan package
     `com.example.notaku`, unduh `google-services.json`, letakkan di folder `app/`.
   - Sync ulang Gradle — plugin google-services otomatis aktif jika file ada.
3. Jalankan di emulator / perangkat (min SDK 24).

Tanpa `google-services.json` aplikasi tetap berjalan penuh (data lokal),
hanya tombol sinkronisasi yang akan menampilkan pesan error konfigurasi.

## Aturan Firestore (mode tes)

Untuk produksi, ganti aturan keamanan, misalnya:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /notes/{noteId} {
      allow read, write: if request.auth != null;
    }
  }
}
```

(dan tambahkan Firebase Auth). Mode tes akan kedaluwarsa — jangan dipakai permanen.

## Struktur

```
app/src/main/java/com/example/notaku/
├── NotaKuApp.kt            # Application: inisialisasi NoteStore
├── MainActivity.kt         # Activity + navigasi AnimatedContent
├── data/
│   ├── Note.kt             # Model + serialisasi map Firestore
│   ├── NoteStore.kt        # Penyimpanan lokal (JSON file + StateFlow)
│   └── FirestoreSync.kt    # push / pull / test koneksi
└── ui/
    ├── theme/Theme.kt      # Material You + palet warna kartu
    ├── HomeViewModel.kt    # State filter, pencarian, layout
    ├── HomeScreen.kt       # Grid kartu, chips, pencarian, FAB
    ├── EditorScreen.kt     # Editor penuh animasi
    └── SyncScreen.kt       # Sinkronisasi Firestore
```

## Catatan build

- Gradle wrapper lengkap disertakan (`gradlew`, `gradlew.bat`,
  `gradle/wrapper/gradle-wrapper.jar`) — tinggal `./gradlew assembleDebug`.
- Kompile dengan Kotlin 2.0 + Compose compiler plugin, AGP 8.6, compileSdk 35.

## CI — GitHub Actions

Workflow [.github/workflows/android-build.yml](.github/workflows/android-build.yml)
otomatis build APK debug setiap push / pull request ke `main` dan mengunggah
artefaknya (tab *Actions* di GitHub).

Agar build CI ikut mengaktifkan Firebase, simpan isi `google-services.json`
sebagai secret repository bernama `GOOGLE_SERVICES_JSON`
(Settings → Secrets and variables → Actions). Tanpa secret pun build tetap sukses.
