# MiniLauncher native — pekerjaan dalam proses

Proyek ini memakai `Activity`, `View`, dan `Canvas` Android, **tanpa WebView**. Ini belum menjadi konversi lengkap atau identik dengan preview. Sengaja belum didaftarkan sebagai HOME launcher agar prototipe yang belum selesai tidak mengambil alih layar utama perangkat.

Fondasi native saat ini menggambar binder, grid, header, jam lokal, kalender enam baris, tabel cuaca dan kolom pencarian, serta tab. Navigasi bulan, beberapa tanggal libur, perpindahan dan pengelolaan tab dasar, dan permintaan Open-Meteo Rembang telah mulai diimplementasikan. Pencarian dapat menemukan dan membuka aktivitas aplikasi yang terlihat melalui kategori launcher. Nama tab tambahan diedit melalui dialog Android untuk sementara, berbeda dari preview. Belum diverifikasi secara visual atau fungsional di MatePad.

**Belum selesai:** kesesuaian ikon dan geometri dengan preview, penyempurnaan antarmuka hasil pencarian, penyuntingan tab langsung di header, penyetaraan animasi lipatan 2D, animasi kalender, aksesibilitas per elemen, dan penyimpanan. Status menampilkan jaringan dan baterai; ikon lonceng belum menunjukkan notifikasi aktual. Lipatan mengikuti geser tab tetapi occlusion lubang/ring belum disamakan dengan preview. Semua fitur ini memerlukan pengujian di MatePad. Jangan merilis atau menganggapnya identik dengan preview. Identitas penandatanganan release belum ditentukan. File font mengikuti lisensi yang disertakan.

Untuk membangun dengan JDK 17, Gradle 9.9.4, Android SDK platform 35 dan build tools yang sesuai: `gradle :app:assembleDebug` dari direktori ini. Build tersebut adalah prototipe, bukan aplikasi launcher yang siap digunakan.

## GitHub Actions

Workflow `Build Android native test APK` membangun versi release dari prototipe yang belum lengkap, lalu menandatanganinya dengan kunci uji sementara yang berbeda pada setiap build. APK tersedia sebagai artifact selama 14 hari. APK ini tidak dapat menjadi dasar pembaruan yang stabil karena kuncinya tidak disimpan, bukan rilis resmi, dan belum terdaftar sebagai launcher.

Workflow juga menjalankan tes input dan perpindahan tab pada emulator Android serta menyimpan screenshot sebagai artifact; ini bukan pengujian HarmonyOS atau jaminan visual identik.
