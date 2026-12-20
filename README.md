# NotaKu

Aplikasi catatan pribadi dengan **chatbot** sebagai keunggulannya.
Sepenuhnya **offline** untuk catatan: semua data tersimpan di file lokal
perangkat, tidak ada koneksi cloud sama sekali. Chatbot memakai internet
hanya saat kamu bertanya.

## Fitur

- Catatan warna-warni (7 palet) + tampilan grid / daftar
- Pin, tag, pencarian, arsip, dan sampah (pulihkan / hapus permanen)
- Mode teks atau checklist dengan animasi masuk tiap item
- **Teman Ngobrol**: chatbot yang menjawab lewat API NexaDev, lengkap dengan
  saran pertanyaan saat kosong, indikator mengetik, dan tombol coba lagi saat gagal
- Navigasi bawah dua tab (Catatan, Chat) dengan transisi animasi
- Tema hangat ala jurnal, mendukung mode terang dan gelap

## Menjalankan

1. Buka folder ini di Android Studio (Koala / Ladybug, JDK 17).
2. Biarkan Gradle sync selesai (AGP 8.6, Kotlin 2.0, Compose BOM 2024.09).
3. Jalankan di emulator / perangkat (min SDK 24).

Chatbot langsung bekerja tanpa konfigurasi apa pun; catatan tidak butuh
pengaturan sama sekali karena offline.

## Struktur

```
app/src/main/java/com/example/notaku/
├── NotaKuApp.kt            # Application: inisialisasi NoteStore
├── MainActivity.kt         # Activity + navigasi dua tab + editor
├── data/
│   ├── Note.kt             # Model catatan + item checklist
│   ├── NoteStore.kt        # Penyimpanan offline (JSON file + StateFlow)
│   ├── ChatMessage.kt      # Model pesan chat
│   └── ChatApi.kt          # Klien GET ke api.nexadev.my.id/ai/deepsek
└── ui/
    ├── theme/Theme.kt      # Palet jurnal hangat + warna kartu
    ├── NotesViewModel.kt   # State filter, pencarian, layout
    ├── NotesScreen.kt      # Daftar kartu, chips, pencarian
    ├── EditorScreen.kt     # Editor catatan penuh animasi
    ├── ChatViewModel.kt    # State percakapan + kirim / coba lagi
    └── ChatScreen.kt       # Bubble chat + saran + indikator
```

## CI, GitHub Actions

Workflow `.github/workflows/android-build.yml` otomatis membangun APK debug
setiap push / pull request ke `main` dan mengunggah artefaknya di tab Actions.
Tidak perlu secret apa pun karena aplikasi offline.
