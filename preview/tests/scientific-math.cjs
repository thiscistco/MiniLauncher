const assert = require('assert');
const { evaluate } = require('../calculator.js');
const close = (a,b) => assert(Math.abs(a-b)<1e-10, `${a} != ${b}`);
close(evaluate('2+3*4'),14); close(evaluate('-2^2'),-4); close(evaluate('2^3^2'),512);
close(evaluate('2^-2'),.25);close(evaluate('1e-3'),.001);
close(evaluate('sin(90)',true),1);close(evaluate('sin(π/2)',false),1);close(evaluate('acos(0.5)',true),60);
close(evaluate('sqrt(9)+log(100)'),5);
for(const text of ['1/0','sqrt(-1)','sin(','1+','foo(1)','2..1'])assert.throws(()=>evaluate(text));
console.log('scientific arithmetic, angle modes and invalid input passed');
