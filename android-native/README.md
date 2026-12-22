# MiniLauncher native — pekerjaan dalam proses

Proyek ini memakai `Activity`, `View`, dan `Canvas` Android, **tanpa WebView**. Ini belum menjadi konversi lengkap atau identik dengan preview. Activity telah didaftarkan sebagai kandidat HOME Android. Sistem tetap meminta pengguna memilih aplikasi HOME; aplikasi ini tidak otomatis menjadi default. Ini masih prototipe dan belum disarankan sebagai satu-satunya launcher.

Fondasi native saat ini menggambar binder, grid, header, jam lokal, kalender enam baris, tabel cuaca dan kolom pencarian, serta tab. Navigasi bulan, beberapa tanggal libur, perpindahan dan pengelolaan tab dasar, dan permintaan Open-Meteo Rembang telah mulai diimplementasikan. Pencarian dapat menemukan dan membuka aktivitas aplikasi yang terlihat melalui kategori launcher. Tombol roda gigi di kotak CATATAN membuka menu MiniLauncher untuk aplikasi layar utama, notifikasi, dan informasi versi uji. Nama tab tambahan diedit melalui dialog Android untuk sementara, berbeda dari preview. Belum diverifikasi secara visual atau fungsional di MatePad.

**Belum selesai:** kesesuaian ikon dan geometri dengan preview, penyempurnaan antarmuka hasil pencarian, penyuntingan tab langsung di header, penyetaraan animasi lipatan 2D, animasi kalender, aksesibilitas per elemen, dan penyimpanan konten halaman ketika fitur tersebut dibuat. Status menampilkan jaringan dan baterai; lonceng bertitik saat ada notifikasi aktif jika pengguna secara eksplisit memberikan akses notifikasi. Ketuk kotak status untuk melihat jumlah atau membuka pengaturan akses. Lipatan mengikuti geser tab tetapi occlusion lubang/ring belum disamakan dengan preview. Semua fitur ini memerlukan pengujian di MatePad. Jangan merilis atau menganggapnya identik dengan preview. Identitas penandatanganan release belum ditentukan. File font mengikuti lisensi yang disertakan.

Untuk membangun dengan JDK 17, Gradle 9.9.4, Android SDK platform 35 dan build tools yang sesuai: `gradle :app:assembleDebug` dari direktori ini. Build tersebut adalah prototipe, bukan aplikasi launcher yang siap digunakan.

## GitHub Actions

Workflow `Build Android native test APK` membangun versi release dari prototipe yang belum lengkap, lalu menandatanganinya dengan kunci uji sementara yang berbeda pada setiap build. APK tersedia sebagai artifact selama 14 hari. APK ini tidak dapat menjadi dasar pembaruan yang stabil karena kuncinya tidak disimpan, bukan rilis resmi, meskipun sudah terdaftar sebagai kandidat HOME.

Workflow juga menjalankan tes input dan perpindahan tab pada emulator Android tanpa menyimpan screenshot; ini bukan pengujian HarmonyOS atau jaminan visual identik.

## Pengujian HOME (prototipe)

Tes instrumentasi memeriksa bahwa activity dapat ditemukan sebagai kandidat HOME tanpa mengubah pilihan default perangkat. Untuk uji manual, pastikan launcher lama tetap terpasang dan Anda tahu cara memilihnya kembali di pengaturan aplikasi default perangkat. Pasang APK uji, tekan tombol Home dan pilih MiniLauncher melalui dialog sistem jika ditawarkan; pemilihan dan cara kembali dapat berbeda di HarmonyOS. Belum diverifikasi pada MatePad.

## Penyimpanan lokal

Nama tab tambahan, urutan penomoran tab baru, dan halaman yang terakhir dipilih disimpan lokal pada perangkat. Goresan prototipe halaman kanan Beranda disimpan lokal; cuaca dan kueri pencarian tidak disimpan sebagai data permanen. Backup dinonaktifkan: menghapus aplikasi akan menghapus data lokal, termasuk saat APK uji bertanda tangan berbeda mengharuskan uninstall.

## Akses notifikasi

Akses notifikasi tidak diberikan otomatis. Ketuk kotak STATUS untuk membaca penjelasan dan membuka pengaturan sistem. Jika diaktifkan dan layanan terhubung, titik pada lonceng menandakan setidaknya satu notifikasi aktif; dialog status menampilkan jumlah (termasuk notifikasi yang sedang berlangsung). Jika belum terhubung, jumlah tidak dianggap nol. Akses ini secara teknis memungkinkan pembacaan isi semua notifikasi; implementasi saat ini hanya menghitung dan tidak menyimpan atau mengirim isi notifikasi. Pengguna dapat mencabutnya melalui pengaturan sistem. Pengujian aktual dan perilaku izin di HarmonyOS masih diperlukan.

## Input tulisan tangan (tahap awal)

Pencarian aplikasi dan penggantian nama tab tambahan menggunakan dialog tulisan M-Pen, bukan keyboard. Pengguna memilih unduh model bahasa Indonesia Google ML Kit sekali (sekitar 20 MB); setelah tersedia, pengenalan diproses di perangkat. Tulis dengan stylus, tekan **Ubah ke teks**, periksa hasil, lalu tekan **Gunakan**. Penghapusan dan pembatalan tersedia; jika pengenalan gagal, goresan tetap ada selama dialog terbuka. Pengenalan dapat keliru sehingga hasil perlu diperiksa. Ini masih prototipe: dukungan unduhan model, pelaporan jenis stylus dan pengenalan sebenarnya belum diverifikasi pada HarmonyOS/MatePad. Tes emulator hanya memeriksa penangkapan peristiwa stylus sintetis, bukan model atau M-Pen fisik.

Prototipe awal memungkinkan M-Pen menggambar di grid halaman kanan **Beranda saja**. Tombol pensil pada header membuka pilihan sementara P (pensil), B (pulpen), M (marker), E (penghapus seluruh goresan), dan R (penggaris). Penggaris digeser dan diputar dengan dua jari yang mulai pada penggaris; goresan M-Pen yang dimulai di dekatnya mengikuti tepi atas penggaris. Goresan pada halaman kanan Beranda disimpan lokal; halaman kiri Beranda tetap untuk launcher. Goresan dalam dialog input tidak disimpan saat dialog ditutup atau aplikasi terhenti.

Konversi goresan halaman menjadi teks, tabel, grafik Kartesius, gambar, PDF, editor halaman tab, dan ikon alat akhir **belum diimplementasikan**. Tes emulator hanya memeriksa pembatasan area dan penyimpanan/recreation dengan stylus sintetis; M-Pen dan HarmonyOS belum diuji. Data dihapus saat uninstall, dan tanda tangan APK sementara dapat mewajibkan uninstall. Jangan gunakan versi ini untuk catatan penting.
