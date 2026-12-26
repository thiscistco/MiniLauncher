/* Numerical approximations for SMA calculus. This is not a symbolic CAS. */
(function(root){
  'use strict';
  const math=typeof module!=='undefined'&&module.exports?require('./calculator.js'):root.ScientificMath;
  function validateExpression(expression){if(typeof expression!=='string'||!expression.trim()||expression.length>120)throw Error('Masukkan fungsi hingga 120 karakter.');}
  function value(expression,x,degrees){
    if(!Number.isFinite(x)||Math.abs(x)>1e100)throw Error('Titik di luar rentang.');
    try{return math.evaluate(expression.replace(/\bx\b/gi,`(${x})`),degrees);}catch(_){throw Error('Fungsi tidak terdefinisi atau tidak valid pada salah satu titik sampel.');}
  }
  function pair(expression,x,h,degrees){
    validateExpression(expression);
    if(!Number.isFinite(x)||Math.abs(x)>1e100||!Number.isFinite(h)||h<=0||h>1e100||x-h===x||x+h===x)throw Error('Gunakan x dan h > 0 yang dapat dibedakan pada ketelitian angka.');
    return {left:value(expression,x-h,degrees),right:value(expression,x+h,degrees)};
  }
  function derivative(expression,x,h,degrees=true){
    const points=pair(expression,x,h,degrees),center=value(expression,x,degrees);
    const left=(center-points.left)/h,right=(points.right-center)/h,central=(points.right-points.left)/(2*h);
    if(![left,right,central].every(Number.isFinite))throw Error('Hasil di luar rentang.');
    const disagreement=Math.abs(left-right)>1e-3*Math.max(1,Math.abs(left),Math.abs(right));
    return {left,right,central:disagreement?null:central,disagreement};
  }
  function oneSidedSamples(expression,x,h,degrees=true){return pair(expression,x,h,degrees);}
  function integral(expression,a,b,n,degrees=true){
    validateExpression(expression);
    if(!Number.isFinite(a)||!Number.isFinite(b)||Math.abs(a)>1e100||Math.abs(b)>1e100)throw Error('Batas di luar rentang.');
    if(!Number.isInteger(n)||n<4||n>1000||n%4!==0)throw Error('Jumlah subinterval harus kelipatan 4, dari 4 sampai 1000.');
    if(a===b){value(expression,a,degrees);return {estimate:0,refinementDifference:0};}
    const finest=(b-a)/n;if(a+finest===a||b-finest===b)throw Error('Subinterval terlalu kecil untuk ketelitian angka.');
    function simpson(steps){let total=value(expression,a,degrees)+value(expression,b,degrees),step=(b-a)/steps;
      for(let i=1;i<steps;i++)total+=(i%2?4:2)*value(expression,a+step*i,degrees);
      const out=total*step/3;if(!Number.isFinite(out))throw Error('Hasil di luar rentang.');return out;
    }
    const fine=simpson(n),coarse=simpson(n/2),difference=Math.abs(fine-coarse);if(!Number.isFinite(difference))throw Error('Hasil di luar rentang.');return {estimate:fine,refinementDifference:difference};
  }
  const api={derivative,oneSidedSamples,integral};if(typeof module!=='undefined'&&module.exports)module.exports=api;else root.SchoolCalculus=api;
})(typeof globalThis==='undefined'?this:globalThis);
