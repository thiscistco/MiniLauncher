const assert=require('assert'),m=require('../school-calculus'),near=(a,b,t=1e-7)=>assert(Math.abs(a-b)<t,`${a} != ${b}`);
let d=m.derivative('x^2',2,1e-5);near(d.central,4);d=m.derivative('sin(x)',0,1e-5,false);near(d.central,1);d=m.derivative('sin(x)',0,1e-4,true);near(d.central,Math.PI/180);d=m.derivative('abs(x)',0,1e-5);assert.equal(d.central,null);near(d.left,-1);near(d.right,1);
let l=m.oneSidedSamples('1/x',0,.01);near(l.left,-100);near(l.right,100);let i=m.integral('x^2',0,3,100);near(i.estimate,9);near(i.refinementDifference,0);near(m.integral('x',2,0,100).estimate,-2);near(m.integral('x',1,1,4).estimate,0);
for(const f of [()=>m.derivative('x',1,0),()=>m.derivative('sqrt(x)',0,.01),()=>m.oneSidedSamples('x',1,1e-100),()=>m.integral('1/x',-1,1,100),()=>m.integral('x',0,1,6),()=>m.integral('1/x',0,0,4),()=>m.derivative('foo(x)',1,.01)])assert.throws(f);
console.log('numerical slopes, one-sided samples, Simpson integration and domain validation passed');
