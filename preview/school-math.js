/* Standalone high-school mathematics, without dynamic code evaluation. */
(function(root){
  'use strict';
  const LIMIT=1e100;
  function checked(value){if(typeof value!=='number'||!Number.isFinite(value)||Math.abs(value)>LIMIT)throw Error('Gunakan angka hingga 1e100.');return value;}
  function parseNumbers(text){
    if(typeof text!=='string'||!text.trim())throw Error('Masukkan data.');
    const tokens=text.trim().split(/[\s,;]+/);if(tokens.length>500)throw Error('Maksimal 500 data.');
    return tokens.map(token=>{if(!/^[+-]?(?:\d+(?:\.\d*)?|\.\d+)(?:e[+-]?\d+)?$/i.test(token))throw Error('Data tidak valid: '+token);return checked(Number(token));});
  }
  function median(values){const n=values.length,m=Math.floor(n/2);return n%2?values[m]:values[m-1]/2+values[m]/2;}
  function statistics(values){
    if(!Array.isArray(values)||!values.length||values.length>500)throw Error('Masukkan 1–500 data.');
    const sorted=values.map(checked).sort((a,b)=>a-b),n=sorted.length;let mean=0,m2=0;
    for(let i=0;i<n;i++){let d=sorted[i]-mean;mean+=d/(i+1);m2+=d*(sorted[i]-mean);}
    const frequencies=new Map();for(const value of sorted)frequencies.set(value,(frequencies.get(value)||0)+1);
    const max=Math.max(...frequencies.values()),modes=max>1?[...frequencies].filter(([,count])=>count===max).map(([value])=>value):[];
    const lower=sorted.slice(0,Math.floor(n/2)),upper=sorted.slice(Math.ceil(n/2));
    return {n,mean,median:median(sorted),modes,q1:lower.length?median(lower):sorted[0],q3:upper.length?median(upper):sorted[0],min:sorted[0],max:sorted[n-1],populationVariance:m2/n,populationStd:Math.sqrt(m2/n),sampleStd:n>1?Math.sqrt(m2/(n-1)):null};
  }
  function solveQuadratic(a,b,c){
    [a,b,c]=[a,b,c].map(checked);
    if(a===0){if(b===0)return {kind:c===0?'infinite':'none',roots:[]};const root=-c/b;if(!Number.isFinite(root))throw Error('Hasil di luar rentang.');return {kind:'linear',roots:[root]};}
    const s=Math.max(Math.abs(a),Math.abs(b),Math.abs(c)),A=a/s,B=b/s,C=c/s,d=B*B-4*A*C;
    if(d<0){const real=-B/(2*A),imag=Math.sqrt(-d)/Math.abs(2*A);if(!Number.isFinite(real)||!Number.isFinite(imag))throw Error('Hasil di luar rentang.');return {kind:'complex',real,imag};}
    if(d===0){const root=-B/(2*A);if(!Number.isFinite(root))throw Error('Hasil di luar rentang.');return {kind:'double',roots:[root]};}
    const q=-.5*(B+(B>=0?1:-1)*Math.sqrt(d)),roots=[q/A,C/q].sort((x,y)=>x-y);
    if(!roots.every(Number.isFinite))throw Error('Hasil di luar rentang.');return {kind:'two',roots};
  }
  function parseMatrix(text){
    if(typeof text!=='string'||!text.trim())throw Error('Masukkan matriks.');
    const rows=text.trim().split(/[;\n]+/);if(rows.length>3)throw Error('Maksimal 3 baris.');
    const result=rows.map(row=>parseNumbers(row));const width=result[0].length;
    if(width>3||result.some(row=>row.length!==width))throw Error('Matriks harus persegi panjang, maksimal 3 kolom.');return result;
  }
  function validateMatrix(matrix){
    if(!Array.isArray(matrix)||matrix.length<1||matrix.length>3||!Array.isArray(matrix[0])||matrix[0].length<1||matrix[0].length>3||matrix.some(row=>!Array.isArray(row)||row.length!==matrix[0].length))throw Error('Ukuran matriks tidak valid.');
    return matrix.map(row=>row.map(checked));
  }
  function finiteResult(value){if(!Number.isFinite(value))throw Error('Hasil di luar rentang.');return value;}
  function matrixAdd(a,b){a=validateMatrix(a);b=validateMatrix(b);if(a.length!==b.length||a[0].length!==b[0].length)throw Error('Ukuran matriks harus sama.');return a.map((row,i)=>row.map((v,j)=>finiteResult(v+b[i][j])));}
  function matrixMultiply(a,b){a=validateMatrix(a);b=validateMatrix(b);if(a[0].length!==b.length)throw Error('Kolom A harus sama dengan baris B.');return a.map(row=>b[0].map((_,j)=>finiteResult(row.reduce((sum,v,k)=>sum+v*b[k][j],0))));}
  function elimination(matrix,invert){
    const a=validateMatrix(matrix),n=a.length;if(a[0].length!==n)throw Error('Matriks A harus persegi.');
    const scale=Math.max(...a.flat().map(Math.abs));if(scale===0){if(invert)throw Error('Matriks singular.');return 0;}
    const inverse=Array.from({length:n},(_,i)=>Array.from({length:n},(_,j)=>i===j?1:0));let det=1;
    for(let col=0;col<n;col++){
      let pivot=col;for(let i=col+1;i<n;i++)if(Math.abs(a[i][col])>Math.abs(a[pivot][col]))pivot=i;
      if(a[pivot][col]===0){if(invert)throw Error('Matriks singular.');return 0;}
      if(invert&&Math.abs(a[pivot][col])<=Number.EPSILON*scale*n)throw Error('Matriks singular atau terlalu dekat dengan singular.');
      if(pivot!==col){[a[pivot],a[col]]=[a[col],a[pivot]];[inverse[pivot],inverse[col]]=[inverse[col],inverse[pivot]];det=-det;}
      const value=a[col][col];det=finiteResult(det*value);
      for(let j=0;j<n;j++){a[col][j]/=value;inverse[col][j]/=value;}
      for(let i=col+1;i<n;i++){const factor=a[i][col];for(let j=0;j<n;j++){a[i][j]-=factor*a[col][j];inverse[i][j]-=factor*inverse[col][j];}}
    }
    if(!invert)return det;
    for(let col=n-1;col>=0;col--)for(let i=0;i<col;i++){const factor=a[i][col];for(let j=0;j<n;j++)inverse[i][j]-=factor*inverse[col][j];}
    return inverse.map(row=>row.map(finiteResult));
  }
  function polynomial(coefficients,x){
    if(!Array.isArray(coefficients)||coefficients.length<1||coefficients.length>13)throw Error('Masukkan 1–13 koefisien (derajat maksimal 12).');
    const c=coefficients.map(checked);x=checked(x);let value=0;for(const coefficient of c)value=finiteResult(value*x+coefficient);
    return {value,derivative:c.length===1?[0]:c.slice(0,-1).map((v,i)=>finiteResult(v*(c.length-i-1)))};
  }
  function binomial(n,k,p){
    if(!Number.isInteger(n)||n<0||n>500||!Number.isInteger(k)||k<0||k>n||!Number.isFinite(p)||p<0||p>1)throw Error('Gunakan 0 ≤ k ≤ n ≤ 500 dan 0 ≤ p ≤ 1.');
    if(p===0)return {exact:k===0?1:0,atMost:1,atLeast:k===0?1:0,mean:0,variance:0};
    if(p===1)return {exact:k===n?1:0,atMost:k===n?1:0,atLeast:1,mean:n,variance:0};
    const logFact=[0];for(let i=1;i<=n;i++)logFact.push(logFact[i-1]+Math.log(i));
    let exact=0,atMost=0,atLeast=0;
    for(let i=0;i<=n;i++){const value=Math.exp(logFact[n]-logFact[i]-logFact[n-i]+i*Math.log(p)+(n-i)*Math.log1p(-p));if(i===k)exact=value;if(i<=k)atMost+=value;if(i>=k)atLeast+=value;}
    return {exact,atMost:Math.min(1,atMost),atLeast:Math.min(1,atLeast),mean:n*p,variance:n*p*(1-p)};
  }
  function vectors(a,b){
    if(!Array.isArray(a)||!Array.isArray(b)||![2,3].includes(a.length)||a.length!==b.length)throw Error('Gunakan dua vektor dengan 2 atau 3 komponen yang sama.');
    a=a.map(checked);b=b.map(checked);const normA=Math.hypot(...a),normB=Math.hypot(...b);
    const dot=finiteResult(a.reduce((sum,v,i)=>sum+v*b[i],0));
    const angle=normA===0||normB===0?null:Math.acos(Math.max(-1,Math.min(1,a.reduce((sum,v,i)=>sum+(v/normA)*(b[i]/normB),0))))*180/Math.PI;
    const cross=a.length===3?[a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]].map(finiteResult):null;
    return {sum:a.map((v,i)=>finiteResult(v+b[i])),difference:a.map((v,i)=>finiteResult(v-b[i])),dot,normA,normB,angle,cross};
  }
  function circle(cx,cy,radius,angleDegrees){
    [cx,cy,radius,angleDegrees]=[cx,cy,radius,angleDegrees].map(checked);
    if(radius<0)throw Error('Jari-jari tidak boleh negatif.');
    if(angleDegrees<0||angleDegrees>360)throw Error('Sudut pusat harus antara 0° dan 360°.');
    const circumference=finiteResult(2*Math.PI*radius),area=finiteResult(Math.PI*radius*radius),ratio=angleDegrees/360;
    return {cx,cy,radius,circumference,area,arc:finiteResult(circumference*ratio),sector:finiteResult(area*ratio)};
  }
  function sequence(first,step,n,kind){
    checked(first);checked(step);
    if(!Number.isInteger(n)||n<1||n>1000000)throw Error('n harus bilangan bulat antara 1 dan 1.000.000.');
    if(kind==='arithmetic'){const nth=finiteResult(first+(n-1)*step);return {nth,sum:finiteResult(n*(first/2+nth/2))};}
    if(kind!=='geometric')throw Error('Jenis barisan tidak dikenal.');
    if(first===0)return {nth:0,sum:0};
    if(step===1)return {nth:first,sum:finiteResult(first*n)};
    if(step===0)return {nth:n===1?first:0,sum:first};
    if(step===-1)return {nth:n%2?first:-first,sum:n%2?first:0};
    const nth=finiteResult(first*Math.pow(step,n-1));
    const factor=step>0?Math.expm1(n*Math.log(step))/Math.expm1(Math.log(step)):(1-Math.pow(step,n))/(1-step);
    return {nth,sum:finiteResult(first*factor)};
  }
  function combinatorics(n,k,kind){
    if(!Number.isInteger(n)||!Number.isInteger(k)||n<0||n>1000||k<0||k>n)throw Error('Gunakan bilangan bulat 0 ≤ k ≤ n ≤ 1000.');
    let result=1;
    if(kind==='combination'){k=Math.min(k,n-k);for(let i=1;i<=k;i++)result=finiteResult(result*(n-k+i)/i);}
    else if(kind==='permutation'){for(let i=0;i<k;i++)result=finiteResult(result*(n-i));}
    else throw Error('Operasi tidak dikenal.');
    return result;
  }
  function bivariate(xs,ys){
    if(!Array.isArray(xs)||!Array.isArray(ys)||xs.length!==ys.length||xs.length<2||xs.length>500)throw Error('Masukkan 2–500 pasangan data X dan Y dengan jumlah sama.');
    let meanX=0,meanY=0,sxx=0,syy=0,sxy=0;
    for(let i=0;i<xs.length;i++){
      const x=checked(xs[i]),y=checked(ys[i]),dx=x-meanX,dy=y-meanY;
      meanX+=dx/(i+1);meanY+=dy/(i+1);sxx+=dx*(x-meanX);syy+=dy*(y-meanY);sxy+=dx*(y-meanY);
    }
    const slope=sxx===0?null:finiteResult(sxy/sxx),intercept=slope===null?null:finiteResult(meanY-slope*meanX);
    const correlation=sxx===0||syy===0?null:Math.max(-1,Math.min(1,finiteResult(sxy/(Math.sqrt(sxx)*Math.sqrt(syy)))));
    return {n:xs.length,meanX,meanY,slope,intercept,correlation,r2:correlation===null?null:correlation*correlation,sampleCovariance:finiteResult(sxy/(xs.length-1))};
  }
  function transformPoint(x,y,kind,a=0,b=0,cx=0,cy=0){
    [x,y,a,b,cx,cy]=[x,y,a,b,cx,cy].map(checked);let nx,ny;
    if(kind==='translation'){nx=x+a;ny=y+b;}
    else if(kind==='dilation'){nx=cx+a*(x-cx);ny=cy+a*(y-cy);}
    else if(kind==='rotation'){
      if(Math.abs(a)>1e8)throw Error('Sudut rotasi maksimal 100.000.000°.');
      const angle=((a%360)+360)%360,turns=angle/90;
      const cos=Number.isInteger(turns)?[1,0,-1,0][turns%4]:Math.cos(angle*Math.PI/180);
      const sin=Number.isInteger(turns)?[0,1,0,-1][turns%4]:Math.sin(angle*Math.PI/180);
      nx=cx+(x-cx)*cos-(y-cy)*sin;ny=cy+(x-cx)*sin+(y-cy)*cos;
    }else if(kind==='reflect-x'){nx=x;ny=-y;}else if(kind==='reflect-y'){nx=-x;ny=y;}else if(kind==='reflect-line'){nx=y;ny=x;}else if(kind==='reflect-origin'){nx=-x;ny=-y;}else throw Error('Transformasi tidak dikenal.');
    return {x:finiteResult(nx),y:finiteResult(ny)};
  }
  function linearSystem(matrix,constants){
    const a=validateMatrix(matrix);if(a.length<2||a[0].length!==a.length||!Array.isArray(constants)||constants.length!==a.length)throw Error('Gunakan sistem persegi 2 × 2 atau 3 × 3 dengan jumlah konstanta yang sama.');
    const b=constants.map(checked);let inverse;
    try{inverse=elimination(a,true);}catch(error){if(/singular/.test(error.message))throw Error('Tidak ada solusi unik atau sistem terlalu dekat singular; perlu analisis lanjutan.');throw error;}
    return inverse.map(row=>finiteResult(row.reduce((sum,value,i)=>sum+value*b[i],0)));
  }
  function complex(a,b,c,d){
    [a,b,c,d]=[a,b,c,d].map(checked);
    const sum=[a+c,b+d],difference=[a-c,b-d],product=[a*c-b*d,a*d+b*c].map(finiteResult);
    let quotient=null;if(c!==0||d!==0){let real,imag;
      if(Math.abs(c)>=Math.abs(d)){const ratio=d/c,denom=c+d*ratio;real=(a+b*ratio)/denom;imag=(b-a*ratio)/denom;}
      else{const ratio=c/d,denom=d+c*ratio;real=(a*ratio+b)/denom;imag=(b*ratio-a)/denom;}
      quotient=[finiteResult(real),finiteResult(imag)];
    }
    return {sum,difference,product,quotient,modulus:Math.hypot(a,b),argument:a===0&&b===0?null:Math.atan2(b,a)*180/Math.PI};
  }
  function parseInequalities(text){
    if(typeof text!=='string'||!text.trim())throw Error('Masukkan pertidaksamaan.');
    const rows=text.trim().split(/[;\n]+/);if(rows.length>8)throw Error('Maksimal 8 pertidaksamaan.');
    return rows.map(row=>{
      const parts=row.split(',').map(s=>s.trim());if(parts.length!==4)throw Error('Gunakan a,b,operator,c untuk setiap baris.');
      const op=parts[2].replace('≤','<=').replace('≥','>=');if(!['<','<=','>','>='].includes(op))throw Error('Operator harus <, ≤, >, atau ≥.');
      function number(t){const p=parseNumbers(t);if(p.length!==1)throw Error('Setiap koefisien harus satu angka.');return p[0];}
      return {a:number(parts[0]),b:number(parts[1]),op,c:number(parts[3])};
    });
  }
  function inequalityContains(constraints,x,y){
    if(!Array.isArray(constraints)||!constraints.length||constraints.length>8)throw Error('Masukkan 1–8 pertidaksamaan.');checked(x);checked(y);
    return constraints.every(({a,b,op,c})=>{checked(a);checked(b);checked(c);const v=finiteResult(a*x+b*y);switch(op){case '<':return v<c;case '<=':return v<=c;case '>':return v>c;case '>=':return v>=c;default:throw Error('Operator tidak valid.');}});
  }
  const api={parseNumbers,statistics,solveQuadratic,parseMatrix,matrixAdd,matrixMultiply,matrixDeterminant:a=>elimination(a,false),matrixInverse:a=>elimination(a,true),polynomial,binomial,vectors,circle,sequence,combinatorics,bivariate,transformPoint,linearSystem,complex,parseInequalities,inequalityContains};if(typeof module!=='undefined'&&module.exports)module.exports=api;root.SchoolMath=api;
})(typeof globalThis==='undefined'?this:globalThis);
