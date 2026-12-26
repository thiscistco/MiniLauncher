const assert=require('assert'),m=require('../school-math.js');const near=(a,b)=>assert(Math.abs(a-b)<1e-9,`${a} != ${b}`);
let v=m.vectors([3,4],[4,-3]);assert.deepEqual(v.sum,[7,1]);assert.deepEqual(v.difference,[-1,7]);near(v.normA,5);near(v.normB,5);near(v.dot,0);near(v.angle,90);assert.equal(v.cross,null);assert.equal(m.vectors([0,0],[1,0]).angle,null);assert.deepEqual(m.vectors([1,0,0],[0,1,0]).cross,[0,0,1]);near(m.vectors([1e-300,0],[1e-300,0]).angle,0);
let c=m.circle(2,-3,6,90);near(c.circumference,12*Math.PI);near(c.area,36*Math.PI);near(c.arc,3*Math.PI);near(c.sector,9*Math.PI);assert.equal(m.circle(0,0,0,360).area,0);
for(const f of [()=>m.vectors([1],[1]),()=>m.vectors([1,2],[1,2,3]),()=>m.circle(0,0,-1,90),()=>m.circle(0,0,1,361),()=>m.circle(0,0,1e101,0)])assert.throws(f);
console.log('vectors, angle, cross product, circle, arcs, sectors and validation passed');
