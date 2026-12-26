const assert=require('assert'),m=require('../school-math'),near=(a,b)=>assert(Math.abs(a-b)<1e-9,`${a} != ${b}`);
let s=m.linearSystem([[2,1],[1,-1]],[5,1]);near(s[0],2);near(s[1],1);s=m.linearSystem([[1,1,1],[2,-1,1],[1,2,-1]],[6,3,2]);near(s[0],1);near(s[1],2);near(s[2],3);for(const f of [()=>m.linearSystem([[1,2],[2,4]],[1,2]),()=>m.linearSystem([[1]],[1]),()=>m.linearSystem([[1,2],[2,3]],[1])])assert.throws(f);
console.log('2×2/3×3 systems and singular validation passed');
