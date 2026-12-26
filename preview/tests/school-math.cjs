const assert=require('assert'),m=require('../school-math.js');const near=(a,b)=>assert(Math.abs(a-b)<1e-9,`${a} != ${b}`);
const s=m.statistics(m.parseNumbers('1,2;2 3 4'));assert.equal(s.n,5);near(s.mean,2.4);near(s.median,2);near(s.q1,1.5);near(s.q3,3.5);assert.deepEqual(s.modes,[2]);near(s.populationVariance,1.04);near(s.sampleStd,Math.sqrt(1.3));
assert.deepEqual(m.statistics([1,2,3,4]).modes,[]);assert.equal(m.statistics([2]).sampleStd,null);assert.deepEqual(m.statistics([1,1,2,2]).modes,[1,2]);
const roots=m.solveQuadratic(1,-3,2).roots;near(roots[0],1);near(roots[1],2);assert.deepEqual(m.solveQuadratic(0,2,-4).roots,[2]);assert.equal(m.solveQuadratic(0,0,0).kind,'infinite');assert.equal(m.solveQuadratic(0,0,1).kind,'none');const z=m.solveQuadratic(1,0,1);assert.equal(z.kind,'complex');near(z.real,0);near(z.imag,1);assert.equal(m.solveQuadratic(1,2,1).kind,'double');
for(const t of ['', '1,nope','Infinity','1e101',Array(501).fill('1').join(',')])assert.throws(()=>m.parseNumbers(t));
console.log('statistics, quartiles, modes, variance, equations and validation passed');
