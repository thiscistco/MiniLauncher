# MiniLauncher native — pekerjaan dalam proses

Proyek ini memakai `Activity`, `View`, dan `Canvas` Android, **tanpa WebView**. Ini belum menjadi konversi lengkap atau identik dengan preview. Sengaja belum didaftarkan sebagai HOME launcher agar prototipe yang belum selesai tidak mengambil alih layar utama perangkat.

Fondasi native saat ini menggambar binder, grid, header, jam lokal, kalender enam baris, tabel cuaca dan kolom pencarian, serta tab. Navigasi bulan, beberapa tanggal libur, perpindahan dan pengelolaan tab dasar, dan permintaan Open-Meteo Rembang telah mulai diimplementasikan. Nama tab tambahan diedit melalui dialog Android untuk sementara, berbeda dari preview. Belum diverifikasi secara visual atau fungsional di MatePad.

**Belum selesai:** ikon yang cocok dengan preview, pencarian aplikasi, penyuntingan tab langsung di header, animasi dan swipe halaman, animasi kalender, aksesibilitas per elemen, indikator status perangkat, penyimpanan, serta penyetaraan detail geometri dan rendering. Jangan merilis atau menganggapnya identik dengan preview. Identitas penandatanganan release belum ditentukan. File font mengikuti lisensi yang disertakan.

Untuk membangun dengan JDK 17, Gradle 8.14.9, Android SDK platform 35 dan build tools yang sesuai: `gradle :app:assembleDebug` dari direktori ini. Build tersebut adalah prototipe, bukan aplikasi launcher yang siap digunakan.

## GitHub Actions

Workflow `Build Android native test APK` membangun versi release dari prototipe yang belum lengkap, lalu menandatanganinya dengan kunci uji sementara yang berbeda pada setiap build. APK tersedia sebagai artifact selama 14 hari. APK ini tidak dapat menjadi dasar pembaruan yang stabil karena kuncinya tidak disimpan, bukan rilis resmi, dan belum terdaftar sebagai launcher.
