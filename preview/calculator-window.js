/* Scientific calculator preview: the window stays independent of page ink. */
(() => {
  const binder = document.querySelector('.binder'), right = document.querySelector('.page--right');
  if (!binder || !right || !globalThis.ScientificMath) return;
  const dock = document.createElement('div');
  dock.className = 'calculator-dock';
  dock.innerHTML = '<button type="button" aria-label="Kalkulator scientific" title="Kalkulator scientific">∑</button>';
  (right.querySelector('.geometry-toolbar') || right).append(dock);
  const windowEl = document.createElement('section');
  windowEl.className='calculator-window'; windowEl.hidden=true;
  windowEl.setAttribute('role','dialog');windowEl.setAttribute('aria-label','Kalkulator scientific');
  windowEl.innerHTML = '<div class="calculator-title"><span>Kalkulator</span><button type="button" class="calc-minimize" aria-label="Minimalkan kalkulator">−</button><button type="button" class="calc-close" aria-label="Tutup kalkulator">×</button></div><div class="calculator-device"><div class="calc-brand"><span>SCIENTIFIC</span><button type="button" class="calc-graph-toggle" data-calc="graph" aria-label="Buka grafik" aria-pressed="false">f(x)</button><button type="button" class="calc-school-open" data-school="stats" aria-label="Statistika">Σ</button><button type="button" class="calc-school-open" data-school="equation" aria-label="Persamaan kuadrat">ax²</button><button type="button" class="calc-school-open" data-school="menu" aria-label="Materi SMA lainnya">SMA</button></div><div class="calc-screen-frame"><div class="calculator-display" aria-live="polite"><div class="calc-expression">0</div><div class="calc-result"></div><canvas class="calc-graph" width="300" height="200" aria-label="Grafik fungsi dari minus sepuluh sampai sepuluh" hidden></canvas></div></div><div class="calc-navigation"><div class="calc-dpad" aria-label="Navigasi dan riwayat"><button type="button" data-calc="history-up" aria-label="Riwayat sebelumnya">△</button><button type="button" data-calc="cursor-left" aria-label="Kursor ke kiri">◁</button><button type="button" data-calc="cursor-right" aria-label="Kursor ke kanan">▷</button><button type="button" data-calc="history-down" aria-label="Riwayat berikutnya">▽</button></div><div class="calc-nav-middle"><button type="button" data-calc="mode" class="calc-mode" aria-label="Ganti mode sudut">DEG</button><button type="button" data-calc="clear" class="calc-clear" aria-label="Bersihkan">C</button></div><button type="button" data-calc="=" class="calc-round">OK</button><button type="button" data-calc="back" class="calc-round" aria-label="Hapus karakter">↶</button></div><div class="calculator-keys calc-scientific"></div><div class="calculator-keys calc-numeric"></div></div><button type="button" class="calc-resize" aria-label="Ubah ukuran kalkulator" title="Geser untuk mengubah ukuran">◢</button>';
  const schoolPanel=document.createElement('section');schoolPanel.className='calc-school';schoolPanel.hidden=true;schoolPanel.setAttribute('aria-label','Matematika SMA');windowEl.append(schoolPanel);
  function showSchool(type){
    const device=windowEl.querySelector('.calculator-device');device.hidden=true;schoolPanel.hidden=false;
    if(type==='stats')schoolPanel.innerHTML='<h3>Statistika</h3><label>Data (pisahkan koma atau spasi)<textarea aria-label="Data statistik" placeholder="2, 4, 4, 6"></textarea></label><button type="button" class="school-run">Hitung</button><output aria-live="polite"></output><small>Kuartil: median masing-masing separuh, median tengah tidak disertakan.</small><button type="button" class="school-back">Kembali</button>';
    else if(type==='menu')schoolPanel.innerHTML='<h3>Matematika SMA</h3><button type="button" data-school="matrix">Matriks</button><button type="button" data-school="polynomial">Polinomial</button><button type="button" data-school="probability">Peluang binomial</button><button type="button" data-school="vector">Vektor</button><button type="button" data-school="circle">Lingkaran, busur &amp; juring</button><button type="button" data-school="sequence">Barisan dan deret</button><button type="button" data-school="combinatorics">Permutasi dan kombinasi</button><button type="button" data-school="bivariate">Statistika bivariat</button><button type="button" data-school="transform">Transformasi geometri</button><button type="button" data-school="calculus">Kalkulus numerik</button><button type="button" data-school="linear">Sistem persamaan linear</button><button type="button" data-school="inequalities">Sistem pertidaksamaan 2D</button><button type="button" data-school="complex">Bilangan kompleks</button><button type="button" class="school-back">Kembali</button>';
    else if(type==='matrix')schoolPanel.innerHTML='<h3>Matriks</h3><label>Matriks A<textarea aria-label="Matriks A" placeholder="1, 2; 3, 4"></textarea></label><label>Matriks B<textarea aria-label="Matriks B" placeholder="2, 0; 1, 2"></textarea></label><label>Operasi<select aria-label="Operasi matriks"><option value="add">A + B</option><option value="multiply">A × B</option><option value="det">Determinan A</option><option value="inverse">Invers A</option></select></label><small>Pisahkan kolom dengan koma atau spasi; baris dengan titik koma atau baris baru. Maksimal 3 × 3.</small><button type="button" class="school-run">Hitung</button><output aria-live="polite"></output><button type="button" class="school-back">Kembali</button>';
    else if(type==='complex')schoolPanel.innerHTML='<h3>Bilangan kompleks</h3><div>A = a + bi; B = c + di</div><label>a<input aria-label="Kompleks a" type="number" value="3" step="any"></label><label>b<input aria-label="Kompleks b" type="number" value="4" step="any"></label><label>c<input aria-label="Kompleks c" type="number" value="1" step="any"></label><label>d<input aria-label="Kompleks d" type="number" value="-2" step="any"></label><button type="button" class="school-run">Hitung</button><output aria-live="polite"></output><small>Argumen utama A dalam derajat; hasil numerik dibulatkan.</small><button type="button" class="school-back">Kembali</button>';
    else if(type==='inequalities')schoolPanel.innerHTML='<h3>Pertidaksamaan linear 2D</h3><label>Setiap baris: a,b,operator,c<textarea aria-label="Daftar pertidaksamaan">1,1,&lt;=,4; 1,0,&gt;=,0; 0,1,&gt;=,0</textarea></label><label>Uji titik x<input aria-label="Uji titik x" type="number" value="1" step="any"></label><label>Uji titik y<input aria-label="Uji titik y" type="number" value="1" step="any"></label><button type="button" class="school-run">Uji dan gambar</button><output aria-live="polite"></output><canvas aria-label="Arsiran perkiraan daerah pertidaksamaan" width="120" height="120"></canvas><small>Format ax + by operator c; pisahkan baris dengan titik koma atau baris baru. Arsiran memakai sampling pada −10 ≤ x,y ≤ 10; daerah tipis/batas mungkin tidak terlihat dan gambar tidak membuktikan solusi di luar jendela. &lt; dan &gt; tidak termasuk batas, ≤ dan ≥ termasuk batas; uji titik memakai angka floating point.</small><button type="button" class="school-back">Kembali</button>';
    else if(type==='linear')schoolPanel.innerHTML='<h3>Sistem persamaan linear</h3><label>Koefisien A<textarea aria-label="Koefisien sistem" placeholder="2,1; 1,-1">2,1; 1,-1</textarea></label><label>Konstanta b<input aria-label="Konstanta sistem" value="5,1"></label><small>Ax = b; dukungan 2 × 2 dan 3 × 3. Pisahkan baris dengan titik koma atau baris baru; hasil numerik.</small><button type="button" class="school-run">Hitung</button><output aria-live="polite"></output><button type="button" class="school-back">Kembali</button>';
    else if(type==='calculus')schoolPanel.innerHTML='<h3>Kalkulus numerik</h3><label>Operasi<select aria-label="Operasi kalkulus"><option value="derivative">Pendekatan turunan</option><option value="limit">Sampel limit satu sisi</option><option value="integral">Integral tentu (Simpson)</option></select></label><label>f(x)<input aria-label="Fungsi kalkulus" value="x^2"></label><label><span class="calculus-x-label">Titik x</span><input aria-label="Titik atau batas awal" type="number" value="2" step="any"></label><label data-calculus-field="h">Langkah h &gt; 0<input aria-label="Langkah h" type="number" value="0.00001" step="any"></label><label data-calculus-field="b" hidden>Batas akhir b<input aria-label="Batas akhir" type="number" value="3" step="any"></label><label data-calculus-field="n" hidden>Subinterval n<input aria-label="Subinterval" type="number" value="100" step="4" min="4" max="1000"></label><button type="button" class="school-run">Hitung</button><output aria-live="polite"></output><small>Hasil hanya pendekatan. Sampel satu sisi bukan bukti limit. Integral Simpson memerlukan fungsi kontinu; sampling tidak menjamin tidak ada singularitas. Trigonometri mengikuti mode kalkulator.</small><button type="button" class="school-back">Kembali</button>';
    else if(type==='bivariate')schoolPanel.innerHTML='<h3>Statistika bivariat</h3><label>Data X<textarea aria-label="Data X" placeholder="1, 2, 3, 4"></textarea></label><label>Data Y<textarea aria-label="Data Y" placeholder="3, 5, 7, 9"></textarea></label><small>Urutan data harus berpasangan; masukkan 2–500 pasangan.</small><button type="button" class="school-run">Hitung</button><output aria-live="polite"></output><button type="button" class="school-back">Kembali</button>';
    else if(type==='transform')schoolPanel.innerHTML='<h3>Transformasi geometri</h3><label>Operasi<select aria-label="Jenis transformasi"><option value="translation">Translasi</option><option value="dilation">Dilatasi</option><option value="rotation">Rotasi</option><option value="reflect-x">Refleksi sumbu x</option><option value="reflect-y">Refleksi sumbu y</option><option value="reflect-line">Refleksi y = x</option><option value="reflect-origin">Refleksi titik asal</option></select></label><label>Titik x<input aria-label="Titik x" type="number" value="1" step="any"></label><label>Titik y<input aria-label="Titik y" type="number" value="2" step="any"></label><label>a: Δx / faktor / sudut °<input aria-label="Parameter transformasi a" type="number" value="1" step="any"></label><label>b: Δy<input aria-label="Parameter transformasi b" type="number" value="0" step="any"></label><label>Pusat x<input aria-label="Pusat transformasi x" type="number" value="0" step="any"></label><label>Pusat y<input aria-label="Pusat transformasi y" type="number" value="0" step="any"></label><small>Pusat digunakan untuk dilatasi dan rotasi; rotasi positif berlawanan jarum jam. Refleksi memakai sumbu/garis global.</small><button type="button" class="school-run">Hitung</button><output aria-live="polite"></output><button type="button" class="school-back">Kembali</button>';
    else if(type==='sequence')schoolPanel.innerHTML='<h3>Barisan dan deret</h3><label>Jenis<select aria-label="Jenis barisan"><option value="arithmetic">Aritmetika</option><option value="geometric">Geometri</option></select></label><label>Suku pertama a<input aria-label="Suku pertama" type="number" value="3" step="any"></label><label>Beda d / rasio r<input aria-label="Beda atau rasio" type="number" value="2" step="any"></label><label>Jumlah suku n<input aria-label="Jumlah suku n" type="number" value="5" min="1" max="1000000" step="1"></label><button type="button" class="school-run">Hitung</button><output aria-live="polite"></output><small>Hasil numerik dibulatkan. n dari 1 hingga 1.000.000.</small><button type="button" class="school-back">Kembali</button>';
    else if(type==='combinatorics')schoolPanel.innerHTML='<h3>Permutasi dan kombinasi</h3><label>Operasi<select aria-label="Operasi kombinatorik"><option value="combination">Kombinasi C(n, k)</option><option value="permutation">Permutasi P(n, k)</option></select></label><label>Jumlah n<input aria-label="Jumlah n" type="number" value="5" min="0" max="1000" step="1"></label><label>Dipilih k<input aria-label="Dipilih k" type="number" value="2" min="0" max="1000" step="1"></label><button type="button" class="school-run">Hitung</button><output aria-live="polite"></output><small>Untuk hasil sangat besar, angka ditampilkan sebagai pendekatan numerik.</small><button type="button" class="school-back">Kembali</button>';
    else if(type==='vector')schoolPanel.innerHTML='<h3>Vektor</h3><label>Vektor A (2 atau 3 komponen)<input aria-label="Vektor A" value="3, 4"></label><label>Vektor B (dimensi sama)<input aria-label="Vektor B" value="4, -3"></label><small>Pisahkan komponen dengan koma atau spasi. Sudut ditampilkan dalam derajat.</small><button type="button" class="school-run">Hitung</button><output aria-live="polite"></output><button type="button" class="school-back">Kembali</button>';
    else if(type==='circle')schoolPanel.innerHTML='<h3>Lingkaran</h3><label>Pusat x<input aria-label="Pusat x" type="number" value="0" step="any"></label><label>Pusat y<input aria-label="Pusat y" type="number" value="0" step="any"></label><label>Jari-jari<input aria-label="Jari-jari" type="number" value="1" min="0" step="any"></label><label>Sudut pusat (derajat)<input aria-label="Sudut pusat" type="number" value="90" min="0" max="360" step="any"></label><button type="button" class="school-run">Hitung</button><output aria-live="polite"></output><button type="button" class="school-back">Kembali</button>';
    else if(type==='probability')schoolPanel.innerHTML='<h3>Peluang binomial</h3><label>Jumlah percobaan n<input aria-label="Jumlah percobaan n" type="number" value="10" min="0" max="500" step="1"></label><label>Keberhasilan k<input aria-label="Keberhasilan k" type="number" value="5" min="0" max="500" step="1"></label><label>Peluang p (0 sampai 1)<input aria-label="Peluang p" type="number" value="0.5" min="0" max="1" step="any"></label><small>Percobaan independen dengan peluang keberhasilan tetap.</small><button type="button" class="school-run">Hitung</button><output aria-live="polite"></output><button type="button" class="school-back">Kembali</button>';
    else if(type==='polynomial')schoolPanel.innerHTML='<h3>Polinomial</h3><label>Koefisien dari pangkat tertinggi<textarea aria-label="Koefisien polinomial" placeholder="2, -3, 1"></textarea></label><label>Nilai x<input aria-label="Nilai x" type="number" value="0" step="any"></label><small>Derajat maksimal 12. Contoh 2, -3, 1 berarti 2x² − 3x + 1.</small><button type="button" class="school-run">Hitung</button><output aria-live="polite"></output><button type="button" class="school-back">Kembali</button>';
    else schoolPanel.innerHTML='<h3>Persamaan</h3><div>ax² + bx + c = 0</div><label>a<input aria-label="Koefisien a" type="number" value="1" step="any"></label><label>b<input aria-label="Koefisien b" type="number" value="0" step="any"></label><label>c<input aria-label="Koefisien c" type="number" value="0" step="any"></label><button type="button" class="school-run">Hitung</button><output aria-live="polite"></output><button type="button" class="school-back">Kembali</button>';
    schoolPanel.querySelector('.school-back').addEventListener('click',()=>{schoolPanel.hidden=true;device.hidden=false;});
    if(type==='menu')return;
    if(type==='calculus'){
      const operation=schoolPanel.querySelector('select');function sync(){const integral=operation.value==='integral';schoolPanel.querySelector('[data-calculus-field="h"]').hidden=integral;schoolPanel.querySelector('[data-calculus-field="b"]').hidden=!integral;schoolPanel.querySelector('[data-calculus-field="n"]').hidden=!integral;schoolPanel.querySelector('.calculus-x-label').textContent=integral?'Batas awal a':'Titik x';}operation.addEventListener('change',sync);sync();
    }
    const output=schoolPanel.querySelector('output'),fmt=n=>Number(n.toPrecision(8)).toString();
    schoolPanel.querySelector('.school-run').addEventListener('click',()=>{
      try{
        if(!window.SchoolMath)throw Error('Modul matematika tidak tersedia.');
        if(type==='stats'){
          const s=SchoolMath.statistics(SchoolMath.parseNumbers(schoolPanel.querySelector('textarea').value));
          output.textContent=`n = ${s.n}\nRata-rata = ${fmt(s.mean)}\nMedian = ${fmt(s.median)}\nModus = ${s.modes.length?s.modes.map(fmt).join(', '):'tidak ada'}\nQ1 = ${fmt(s.q1)}\nQ3 = ${fmt(s.q3)}\nMin = ${fmt(s.min)}; maks = ${fmt(s.max)}\nVarians populasi = ${fmt(s.populationVariance)}\nSimpangan baku populasi = ${fmt(s.populationStd)}\nSimpangan baku sampel = ${s.sampleStd===null?'tidak terdefinisi':fmt(s.sampleStd)}`;
        }else if(type==='matrix'){
          const a=SchoolMath.parseMatrix(schoolPanel.querySelector('[aria-label="Matriks A"]').value),op=schoolPanel.querySelector('select').value;
          let result;if(op==='det')result=SchoolMath.matrixDeterminant(a);else if(op==='inverse')result=SchoolMath.matrixInverse(a);else {const b=SchoolMath.parseMatrix(schoolPanel.querySelector('[aria-label="Matriks B"]').value);result=op==='add'?SchoolMath.matrixAdd(a,b):SchoolMath.matrixMultiply(a,b);}
          output.textContent=Array.isArray(result)?result.map(row=>row.map(fmt).join('   ')).join('\n'):`Determinan = ${fmt(result)}`;
        }else if(type==='complex'){
          const fields=[...schoolPanel.querySelectorAll('input')];if(fields.some(f=>f.value.trim()===''))throw Error('Isi semua nilai.');
          const z=SchoolMath.complex(...fields.map(f=>Number(f.value))),formatComplex=pair=>`${fmt(pair[0])} ${pair[1]<0?'−':'+'} ${fmt(Math.abs(pair[1]))}i`;
          output.textContent=`A + B = ${formatComplex(z.sum)}\nA − B = ${formatComplex(z.difference)}\nA × B = ${formatComplex(z.product)}\nA ÷ B = ${z.quotient?formatComplex(z.quotient):'tidak terdefinisi (B = 0)'}\n|A| = ${fmt(z.modulus)}\nArgumen A = ${z.argument===null?'tidak terdefinisi':fmt(z.argument)+'°'}`;
        }else if(type==='inequalities'){
          const constraints=SchoolMath.parseInequalities(schoolPanel.querySelector('textarea').value),fields=[...schoolPanel.querySelectorAll('input')];if(fields.some(f=>f.value.trim()===''))throw Error('Isi koordinat titik.');
          const [x,y]=fields.map(f=>Number(f.value)),inside=SchoolMath.inequalityContains(constraints,x,y),canvas=schoolPanel.querySelector('canvas'),ctx=canvas.getContext('2d'),w=canvas.width,h=canvas.height;
          ctx.fillStyle='#fff';ctx.fillRect(0,0,w,h);ctx.fillStyle='#86c99b';
          for(let py=0;py<h;py+=2)for(let px=0;px<w;px+=2)if(SchoolMath.inequalityContains(constraints,(px+1)*20/w-10,10-(py+1)*20/h))ctx.fillRect(px,py,2,2);
          ctx.strokeStyle='#555';ctx.lineWidth=1;ctx.beginPath();ctx.moveTo(w/2,0);ctx.lineTo(w/2,h);ctx.moveTo(0,h/2);ctx.lineTo(w,h/2);ctx.stroke();
          output.textContent=`Titik (${fmt(x)}, ${fmt(y)}) ${inside?'memenuhi':'tidak memenuhi'} semua pertidaksamaan.`;
        }else if(type==='linear'){
          const a=SchoolMath.parseMatrix(schoolPanel.querySelector('[aria-label="Koefisien sistem"]').value),b=SchoolMath.parseNumbers(schoolPanel.querySelector('[aria-label="Konstanta sistem"]').value);
          output.textContent=SchoolMath.linearSystem(a,b).map((value,i)=>`x${i+1} ≈ ${fmt(value)}`).join('\n');
        }else if(type==='calculus'){
          if(!window.SchoolCalculus)throw Error('Modul kalkulus tidak tersedia.');
          const operation=schoolPanel.querySelector('select').value,expression=schoolPanel.querySelector('[aria-label="Fungsi kalkulus"]').value;
          const numeric=label=>{const field=schoolPanel.querySelector(`[aria-label="${label}"]`);if(!field.value.trim())throw Error('Isi semua nilai yang diperlukan.');return Number(field.value);};
          const x=numeric('Titik atau batas awal');
          if(operation==='integral'){const r=SchoolCalculus.integral(expression,x,numeric('Batas akhir'),numeric('Subinterval'),degrees);output.textContent=`Integral ≈ ${fmt(r.estimate)}\nSelisih dua resolusi = ${fmt(r.refinementDifference)}`;}
          else if(operation==='limit'){const r=SchoolCalculus.oneSidedSamples(expression,x,numeric('Langkah h'),degrees);output.textContent=`f(x − h) = ${fmt(r.left)}\nf(x + h) = ${fmt(r.right)}\nIni bukan bukti keberadaan limit.`;}
          else{const r=SchoolCalculus.derivative(expression,x,numeric('Langkah h'),degrees);output.textContent=`Kemiringan kiri ≈ ${fmt(r.left)}\nKemiringan kanan ≈ ${fmt(r.right)}\nSelisih tengah ≈ ${r.central===null?'tidak ditampilkan (sisi berbeda)':fmt(r.central)}\nIni bukan bukti turunan ada.`;}
        }else if(type==='bivariate'){
          const r=SchoolMath.bivariate(SchoolMath.parseNumbers(schoolPanel.querySelector('[aria-label="Data X"]').value),SchoolMath.parseNumbers(schoolPanel.querySelector('[aria-label="Data Y"]').value));
          output.textContent=`n = ${r.n}\nRata-rata X = ${fmt(r.meanX)}\nRata-rata Y = ${fmt(r.meanY)}\nKovarians sampel = ${fmt(r.sampleCovariance)}\nRegresi Y atas X = ${r.slope===null?'tidak terdefinisi':`y = ${fmt(r.slope)}x ${r.intercept<0?'−':'+'} ${fmt(Math.abs(r.intercept))}`}\nKorelasi r = ${r.correlation===null?'tidak terdefinisi':fmt(r.correlation)}\nR² = ${r.r2===null?'tidak terdefinisi':fmt(r.r2)}`;
        }else if(type==='transform'){
          const fields=[...schoolPanel.querySelectorAll('input')];if(fields.some(f=>f.value.trim()===''))throw Error('Isi semua nilai.');
          const [x,y,a,b,cx,cy]=fields.map(f=>Number(f.value)),r=SchoolMath.transformPoint(x,y,schoolPanel.querySelector('select').value,a,b,cx,cy);
          output.textContent=`Titik hasil = (${fmt(r.x)}, ${fmt(r.y)})`;
        }else if(type==='sequence'||type==='combinatorics'){
          const fields=[...schoolPanel.querySelectorAll('input')];if(fields.some(f=>f.value.trim()===''))throw Error('Isi semua nilai.');
          const values=fields.map(f=>Number(f.value)),operation=schoolPanel.querySelector('select').value;
          if(type==='sequence'){const r=SchoolMath.sequence(...values,operation);output.textContent=`Suku ke-n = ${fmt(r.nth)}\nJumlah n suku = ${fmt(r.sum)}`;}
          else {const result=SchoolMath.combinatorics(...values,operation);output.textContent=`${operation==='combination'?'Kombinasi':'Permutasi'} = ${fmt(result)}`;}
        }else if(type==='vector'){
          const a=SchoolMath.parseNumbers(schoolPanel.querySelector('[aria-label="Vektor A"]').value),b=SchoolMath.parseNumbers(schoolPanel.querySelector('[aria-label="Vektor B"]').value),v=SchoolMath.vectors(a,b);
          output.textContent=`A + B = (${v.sum.map(fmt).join(', ')})\nA − B = (${v.difference.map(fmt).join(', ')})\nA · B = ${fmt(v.dot)}\n|A| = ${fmt(v.normA)}; |B| = ${fmt(v.normB)}\nSudut = ${v.angle===null?'tidak terdefinisi':fmt(v.angle)+'°'}${v.cross?'\nA × B = ('+v.cross.map(fmt).join(', ')+')':''}`;
        }else if(type==='circle'){
          const fields=[...schoolPanel.querySelectorAll('input')];if(fields.some(f=>f.value.trim()===''))throw Error('Isi semua nilai.');
          const c=SchoolMath.circle(...fields.map(f=>Number(f.value)));
          const term=(variable,value)=>`(${variable} ${value<0?'+':'−'} ${fmt(Math.abs(value))})`;
          output.textContent=`Pusat = (${fmt(c.cx)}, ${fmt(c.cy)})\nJari-jari = ${fmt(c.radius)}\n${term('x',c.cx)}² + ${term('y',c.cy)}² = ${fmt(c.radius*c.radius)}\nKeliling = ${fmt(c.circumference)}\nLuas = ${fmt(c.area)}\nPanjang busur = ${fmt(c.arc)}\nLuas juring = ${fmt(c.sector)}`;
        }else if(type==='probability'){
          const fields=[...schoolPanel.querySelectorAll('input')];if(fields.some(f=>f.value.trim()===''))throw Error('Isi semua nilai.');
          const r=SchoolMath.binomial(...fields.map(f=>Number(f.value)));
          output.textContent=`P(X = k) = ${fmt(r.exact)}\nP(X ≤ k) = ${fmt(r.atMost)}\nP(X ≥ k) = ${fmt(r.atLeast)}\nE(X) = ${fmt(r.mean)}\nVarians = ${fmt(r.variance)}`;
        }else if(type==='polynomial'){
          const x=schoolPanel.querySelector('[aria-label="Nilai x"]');if(x.value.trim()==='')throw Error('Isi nilai x.');
          const result=SchoolMath.polynomial(SchoolMath.parseNumbers(schoolPanel.querySelector('textarea').value),Number(x.value));
          output.textContent=`P(x) = ${fmt(result.value)}\nKoefisien turunan = ${result.derivative.map(fmt).join(', ')}`;
        }else{
          const fields=[...schoolPanel.querySelectorAll('input')];if(fields.some(f=>f.value.trim()===''))throw Error('Isi semua koefisien.');
          const r=SchoolMath.solveQuadratic(...fields.map(f=>Number(f.value)));
          output.textContent=r.kind==='none'?'Tidak ada solusi':r.kind==='infinite'?'Semua nilai x adalah solusi':r.kind==='complex'?`x = ${fmt(r.real)} ± ${fmt(r.imag)}i`:r.kind==='two'?`x₁ = ${fmt(r.roots[0])}\nx₂ = ${fmt(r.roots[1])}`:`x = ${fmt(r.roots[0])}`;
        }
      }catch(error){if(type==='inequalities'){const canvas=schoolPanel.querySelector('canvas');canvas.getContext('2d').clearRect(0,0,canvas.width,canvas.height);}output.textContent=error.message||'Masukan tidak valid.';}
    });
  }
  windowEl.addEventListener('click',e=>{const button=e.target.closest('[data-school]');if(button)showSchool(button.dataset.school);});
  binder.append(windowEl);
  const minimized = document.createElement('div');minimized.className='calculator-minimized';minimized.hidden=true;
  minimized.innerHTML='<button type="button" aria-label="Pulihkan kalkulator">Kalkulator</button>';binder.append(minimized);
  const expressionEl=windowEl.querySelector('.calc-expression'), resultEl=windowEl.querySelector('.calc-result');
  const scientific=windowEl.querySelector('.calc-scientific'),numeric=windowEl.querySelector('.calc-numeric');
  let expression='', degrees=true,answer='',cursor=0,history=[],historyIndex=0,draft='',historyWritable=true,graphMode=false;
  try {
    const raw=localStorage.getItem('minilauncher-calculator-history-v1'),data=raw===null?[]:JSON.parse(raw);
    if(!Array.isArray(data)||data.length>100||!data.every(item=>item&&typeof item.input==='string'&&item.input.length<=256&&typeof item.result==='string'&&item.result.length<=100))throw Error('invalid');
    history=data;historyIndex=history.length;if(history.length)answer=history[history.length-1].result;
  }catch(_){historyWritable=false;}
  function saveHistory(){if(historyWritable)try{localStorage.setItem('minilauncher-calculator-history-v1',JSON.stringify(history));}catch(_){historyWritable=false;}}
  const items=[
    ['eˣ','exp'],['ln','ln('],['log','log('],['π','π'],['xʸ','^'],['√','sqrt('],
    ['sin','sin('],['cos','cos('],['tan','tan('],['asin','asin('],['acos','acos('],['atan','atan('],
    ['abs','abs('],['x²','square'],['1/x','inverse'],['e','e'],['x','x'],[')',')'],
    ['7','7'],['8','8'],['9','9'],['(', '('],[')',')'],
    ['4','4'],['5','5'],['6','6'],['×','×'],['÷','÷'],
    ['1','1'],['2','2'],['3','3'],['+','+'],['−','-'],
    ['0','0'],['.','.'],['×10ˣ','power10'],['Ans','answer'],['EXE','=']
  ];
  function update(){
    const chars=Array.from(expression);cursor=Math.max(0,Math.min(cursor,chars.length));
    expressionEl.textContent=expression?(cursor<chars.length?chars.slice(0,cursor).join('')+'│'+chars.slice(cursor).join(''):expression):'0';
    windowEl.querySelector('[data-calc="mode"]').textContent=degrees?'DEG':'RAD';
  }
  function evaluate(){
    try{const input=expression,value=ScientificMath.evaluate(input,degrees),result=String(Number(value.toPrecision(12)));
      history.push({input,result});if(history.length>100)history.shift();historyIndex=history.length;draft='';saveHistory();
      expression=result;answer=result;cursor=Array.from(expression).length;resultEl.textContent=historyWritable?'':'Riwayat tidak tersimpan';update();
    }catch(_){resultEl.textContent='Ekspresi tidak valid';}
  }
  function browse(delta){
    if(!history.length)return;
    if(historyIndex===history.length)draft=expression;
    historyIndex=Math.max(0,Math.min(history.length,historyIndex+delta));
    expression=historyIndex===history.length?draft:history[historyIndex].input;
    cursor=Array.from(expression).length;resultEl.textContent=historyIndex===history.length?'':`= ${history[historyIndex].result}`;
  }
  function drawGraph(){
    const canvas=windowEl.querySelector('.calc-graph'),ctx=canvas.getContext('2d'),w=canvas.width,h=canvas.height;
    ctx.fillStyle='#242424';ctx.fillRect(0,0,w,h);ctx.strokeStyle='#777';ctx.lineWidth=1;ctx.beginPath();ctx.moveTo(0,h/2);ctx.lineTo(w,h/2);ctx.moveTo(w/2,0);ctx.lineTo(w/2,h);ctx.stroke();
    ctx.strokeStyle='#f4ae32';ctx.lineWidth=2;ctx.beginPath();let previous=null,valid=0;
    for(let px=0;px<=w;px+=2){
      const x=(px/w)*20-10;let y;
      try{y=ScientificMath.evaluate(expression.replace(/\bx\b/gi,`(${x})`),degrees);}catch(_){previous=null;continue;}
      if(!Number.isFinite(y)){previous=null;continue;}valid++;
      const py=h/2-y*h/20;
      if(previous===null||Math.abs(py-previous)>h*.8)ctx.moveTo(px,py);else ctx.lineTo(px,py);
      previous=py;
    }
    ctx.stroke();resultEl.textContent=valid?'x,y: −10…10':'Fungsi tidak valid';
  }
  function apply(action){
    const chars=Array.from(expression);
    if(action==='graph'){
      graphMode=!graphMode;const button=windowEl.querySelector('[data-calc="graph"]');button.setAttribute('aria-pressed',String(graphMode));button.setAttribute('aria-label',graphMode?'Tutup grafik':'Buka grafik');
      windowEl.querySelector('.calc-graph').hidden=!graphMode;resultEl.textContent='';if(graphMode&&expression)drawGraph();
    }
    else if(action==='mode'){degrees=!degrees;if(graphMode&&expression)drawGraph();}
    else if(action==='clear'){expression='';cursor=0;historyIndex=history.length;draft='';resultEl.textContent='';}
    else if(action==='cursor-left'){cursor=Math.max(0,cursor-1);}
    else if(action==='cursor-right'){cursor=Math.min(chars.length,cursor+1);}
    else if(action==='history-up'){browse(-1);}
    else if(action==='history-down'){browse(1);}
    else if(action==='back'){if(cursor>0){chars.splice(cursor-1,1);cursor--;expression=chars.join('');}resultEl.textContent='';}
    else if(action==='='){if(graphMode){drawGraph();update();}else evaluate();return;}
    else if(action==='square'||action==='inverse'){if(expression){expression=action==='square'?`(${expression})^2`:`1/(${expression})`;cursor=Array.from(expression).length;}resultEl.textContent='';}
    else {
      const addition=action==='exp'?'e^(':action==='power10'?'×10^(':action==='answer'?(answer?`(${answer})`:''):action;
      if(expression.length+addition.length<=256){chars.splice(cursor,0,...Array.from(addition));cursor+=Array.from(addition).length;expression=chars.join('');resultEl.textContent='';}
    }
    update();
  }
  items.forEach(([label,action],index)=>{const button=document.createElement('button');button.type='button';button.textContent=label;button.dataset.calc=action;(index<18?scientific:numeric).append(button);});
  windowEl.addEventListener('click',e=>{const button=e.target.closest('[data-calc]');if(button)apply(button.dataset.calc);});
  let positioned=false,manuallyAdjusted=false;
  function placeInitially(){
    const page=right.getBoundingClientRect(),style=getComputedStyle(right),grid=getComputedStyle(right,'::before'),container=binder.getBoundingClientRect(),bs=getComputedStyle(binder);
    const sx=page.width/parseFloat(style.width),sy=page.height/parseFloat(style.height),bx=container.width/parseFloat(bs.width),by=container.height/parseFloat(bs.height);
    const gw=parseFloat(grid.width)*sx,gh=parseFloat(grid.height)*sy;
    const gx=page.left+(parseFloat(grid.left)-(parseFloat(grid.width)+parseFloat(grid.borderLeftWidth)+parseFloat(grid.borderRightWidth))/2)*sx;
    const gy=page.top+parseFloat(grid.top)*sy;
    const height=Math.min(gh*.91,gw*.91/.52),width=height*.52;
    windowEl.style.width=width/bx+'px';windowEl.style.height=height/by+'px';
    windowEl.style.left=(gx+(gw-width)/2-container.left)/bx+'px';windowEl.style.top=(gy+(gh-height)/2-container.top)/by+'px';
    positioned=true;
  }
  function open(){windowEl.hidden=false;minimized.hidden=true;if(!positioned)placeInitially();}
  if(typeof ResizeObserver!=='undefined')new ResizeObserver(()=>{if(positioned&&!manuallyAdjusted)placeInitially();}).observe(binder);
  dock.firstElementChild.addEventListener('click',open);minimized.firstElementChild.addEventListener('click',open);
  windowEl.querySelector('.calc-minimize').addEventListener('click',()=>{windowEl.hidden=true;minimized.hidden=false;});
  windowEl.querySelector('.calc-close').addEventListener('click',()=>{windowEl.hidden=true;minimized.hidden=true;});
  function bindDrag(target,resize){
    let state=null;
    target.addEventListener('pointerdown',e=>{
      if(e.button!==0 || (!resize && e.target.closest('button')))return;
      e.stopPropagation();e.preventDefault();
      const r=windowEl.getBoundingClientRect(),p=binder.getBoundingClientRect(),s=getComputedStyle(binder);
      state={id:e.pointerId,x:e.clientX,y:e.clientY,left:(r.left-p.left)/(p.width/parseFloat(s.width)),top:(r.top-p.top)/(p.height/parseFloat(s.height)),width:r.width/(p.width/parseFloat(s.width)),height:r.height/(p.height/parseFloat(s.height)),sx:p.width/parseFloat(s.width),sy:p.height/parseFloat(s.height)};
      target.setPointerCapture(e.pointerId);
    });
    target.addEventListener('pointermove',e=>{if(!state||state.id!==e.pointerId)return;const dx=(e.clientX-state.x)/state.sx,dy=(e.clientY-state.y)/state.sy;
      const bw=binder.clientWidth,bh=binder.clientHeight;
      manuallyAdjusted=true;
      if(resize){windowEl.style.width=Math.max(160,Math.min(bw-state.left,state.width+dx))+'px';windowEl.style.height=Math.max(160,Math.min(bh-state.top,state.height+dy))+'px';}
      else{windowEl.style.left=Math.max(0,Math.min(bw-state.width,state.left+dx))+'px';windowEl.style.top=Math.max(0,Math.min(bh-state.height,state.top+dy))+'px';}
    });
    function end(e){if(state&&state.id===e.pointerId)state=null;}
    target.addEventListener('pointerup',end);target.addEventListener('pointercancel',end);
  }
  bindDrag(windowEl.querySelector('.calculator-title'),false);bindDrag(windowEl.querySelector('.calc-resize'),true);update();
})();
