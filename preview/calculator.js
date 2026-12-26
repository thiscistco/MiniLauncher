/* Bounded arithmetic parser shared by the preview and its Node tests. */
(function (root) {
  'use strict';
  function evaluate(expression, degrees = true) {
    if (typeof expression !== 'string' || expression.length > 256) throw Error('Ekspresi terlalu panjang');
    let pos = 0, depth = 0;
    function skip() { while (/\s/.test(expression[pos] || '') && pos < expression.length) pos++; }
    function take(ch) { skip(); if (expression[pos] === ch) { pos++; return true; } return false; }
    function sum() { let v = product(); for (;;) { if (take('+')) v += product(); else if (take('-')) v -= product(); else return v; } }
    function product() { let v = unary(); for (;;) { if (take('*') || take('×')) v *= unary(); else if (take('/') || take('÷')) v /= unary(); else return v; } }
    function unary() { if (take('+')) return unary(); if (take('-')) return -unary(); return power(); }
    function power() { const v = primary(); return take('^') ? Math.pow(v, unary()) : v; }
    function primary() {
      if (++depth > 64) throw Error('Ekspresi terlalu dalam');
      try {
        skip();
        if (take('(')) { const value=sum(); if(!take(')')) throw Error('Kurung belum ditutup'); return value; }
        const number=expression.slice(pos).match(/^(?:\d+(?:\.\d*)?|\.\d+)(?:[eE][+-]?\d+)?/);
        if(number){pos+=number[0].length;return Number(number[0]);}
        const name=expression.slice(pos).match(/^(?:[A-Za-z]+|π)/)?.[0].toLowerCase();
        if(!name)throw Error('Angka diperlukan');pos+=name.length;
        if(name==='pi'||name==='π')return Math.PI;if(name==='e')return Math.E;
        if(!take('('))throw Error('Gunakan kurung untuk fungsi');
        const value=sum();if(!take(')'))throw Error('Kurung belum ditutup');
        const rad=degrees?value*Math.PI/180:value, angle=v=>degrees?v*180/Math.PI:v;
        switch(name){
          case 'sin':return Math.sin(rad);case 'cos':return Math.cos(rad);case 'tan':return Math.tan(rad);
          case 'asin':return angle(Math.asin(value));case 'acos':return angle(Math.acos(value));case 'atan':return angle(Math.atan(value));
          case 'sqrt':return Math.sqrt(value);case 'ln':return Math.log(value);case 'log':return Math.log10(value);case 'abs':return Math.abs(value);
          default:throw Error('Fungsi tidak dikenal');
        }
      } finally {depth--;}
    }
    const result=sum();skip();if(pos!==expression.length||!Number.isFinite(result))throw Error('Ekspresi tidak valid');return result;
  }
  const api={evaluate};if(typeof module!=='undefined'&&module.exports)module.exports=api;else root.ScientificMath=api;
})(typeof globalThis==='undefined'?this:globalThis);
