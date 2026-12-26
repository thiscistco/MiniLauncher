# Cakupan kalkulator matematika SMA

Daftar acuan berasal dari pengguna. Status berikut membedakan fitur yang ada dari cakupan materi lengkap; implementasi Android belum diverifikasi di perangkat/emulator.

Keterangan: **Sebagian** berarti hanya subfitur yang disebutkan tersedia, bukan seluruh materi. **Belum** berarti belum ada modul khusus yang memenuhi topik tersebut. Perhitungan yang ada menggunakan pendekatan numerik, bukan sistem aljabar simbolik lengkap.

## Matematika umum / wajib

| Kelas | Materi | Status saat ini |
|---|---|---|
| X | Eksponen dan logaritma | Sebagian: pangkat, `ln`, dan `log` pada kalkulator scientific. |
| X | Barisan dan deret | Sebagian: suku ke-n dan jumlah n suku untuk barisan aritmetika dan geometri. |
| X | Vektor dan operasinya | Sebagian: penjumlahan, selisih, panjang, dot product, sudut 2D/3D, dan cross product 3D. |
| X | Trigonometri dasar | Sebagian: sin, cos, tan, inversnya, dan mode derajat/radian. |
| X | Sistem persamaan dan pertidaksamaan linear | Sebagian: persamaan satu variabel dan sistem 2 × 2/3 × 3 dengan solusi unik secara numerik; sistem singular belum dianalisis. Pertidaksamaan linear 2D: uji titik dan arsiran sampling dalam jendela −10 sampai 10, bukan solusi eksak. |
| X | Fungsi kuadrat | Sebagian: akar persamaan kuadrat dan grafik fungsi secara numerik. |
| X | Statistika | Sebagian: statistika satu variabel, median separuh untuk kuartil, dan simpangan baku populasi/sampel. |
| X | Peluang | Sebagian: distribusi binomial. |
| XI | Komposisi fungsi dan fungsi invers | Belum. |
| XI | Lingkaran | Sebagian: pusat, jari-jari, persamaan baku, keliling, dan luas. |
| XI | Statistika bivariat | Sebagian: kovarians sampel, korelasi Pearson, R², dan regresi linear Y atas X. |
| XII | Transformasi fungsi | Belum. |
| XII | Busur dan juring lingkaran | Sebagian: panjang busur dan luas juring berdasarkan sudut pusat. |
| XII | Kombinatorik dan peluang | Sebagian: permutasi, kombinasi, dan distribusi binomial; jenis peluang dan kombinatorik lain belum. |

## Matematika tingkat lanjut

| Kelas | Materi | Status saat ini |
|---|---|---|
| XI | Bilangan kompleks | Sebagian: akar kompleks persamaan kuadrat dan operasi tambah, kurang, kali, bagi, modulus, serta argumen utama numerik untuk dua bilangan kompleks. |
| XI | Polinomial | Sebagian: evaluasi dan koefisien turunan hingga derajat 12; pemfaktoran dan akar umum belum. |
| XI | Matriks | Sebagian: penjumlahan, perkalian, determinan, invers hingga 3 × 3. |
| XI | Transformasi geometri | Sebagian: translasi, dilatasi dan rotasi terhadap pusat, serta refleksi sumbu x/y, y = x, dan titik asal untuk satu titik 2D. |
| XI | Fungsi dan pemodelannya | Sebagian: grafik satu fungsi numerik dalam rentang tetap; pemodelan belum. |
| XII | Geometri analitik | Sebagian: persamaan baku lingkaran; garis dan kurva lain belum. |
| XII | Limit fungsi | Sebagian: sampel numerik kiri dan kanan pada jarak h; bukan bukti limit. |
| XII | Turunan (diferensial) | Sebagian: koefisien turunan polinomial dan kemiringan numerik satu sisi/tengah; bukan turunan simbolik umum atau bukti terdiferensialkan. |
| XII | Integral | Sebagian: pendekatan integral tentu Simpson dengan selisih dua resolusi; bukan integral simbolik. Sampling tidak menjamin kontinuitas. |
| XII | Analisis data dan peluang lanjut | Sebagian: distribusi binomial; materi lanjut lainnya belum. |

Preview diuji melalui skrip di `preview/tests/`; keberhasilan preview bukan bukti bahwa Android atau perangkat target telah diuji. Hasil pembulatan, domain fungsi, dan keterbatasan presisi perlu diperhatikan, terutama untuk matriks mendekati singular dan polinomial dengan skala ekstrem.
