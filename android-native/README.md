# MiniLauncher native — pekerjaan dalam proses

Proyek ini memakai `Activity`, `View`, dan `Canvas` Android, **tanpa WebView**. Ini baru fondasi grid dan kertas, bukan konversi lengkap preview. Sengaja belum didaftarkan sebagai HOME launcher agar prototipe yang belum selesai tidak mengambil alih layar utama perangkat.

Jam, kalender, cuaca, pencarian aplikasi, tab yang dapat diedit/dihapus, animasi lipatan, aksesibilitas, status sistem, penyimpanan, dan pengujian visual/perangkat belum selesai. Jangan merilis atau menganggapnya identik dengan preview. Identitas penandatanganan release belum ditentukan. File font mengikuti lisensi yang disertakan.

Untuk membangun fondasi ini di mesin yang memiliki JDK 17, Gradle 8.9, Android SDK platform 35 dan build tools yang sesuai: `gradle :app:assembleDebug` dari direktori ini. Build tersebut adalah debug prototipe, bukan APK release atau aplikasi launcher yang siap digunakan.

## GitHub Actions

Workflow `Build Android native test APK` membangun versi release dari fondasi yang belum lengkap, lalu menandatanganinya dengan kunci uji sementara yang berbeda pada setiap build. APK tersedia sebagai artifact selama 14 hari. APK ini tidak dapat menjadi dasar pembaruan yang stabil karena kuncinya tidak disimpan, bukan rilis resmi, dan belum terdaftar sebagai launcher.
