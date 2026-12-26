/* Geometry instruments for the preview. The compass writes normal page strokes. */
(() => {
  const right=document.querySelector('.page--right'),toolbar=right.querySelector('.geometry-toolbar');
  const surface=right.querySelector('.tab-ink-surface');
  if(!toolbar||!surface||!window.previewGeometry)return;
  function tool(label,icon){const b=document.createElement('button');b.type='button';b.title=label;b.setAttribute('aria-label',label);b.setAttribute('aria-pressed','false');b.innerHTML=icon;toolbar.insertBefore(b,toolbar.querySelector('[data-ink-tool="insert"]'));return b;}
  const protractor=tool('Busur derajat','<svg viewBox="0 0 22 22" aria-hidden="true"><path d="M2 17a9 9 0 0 1 18 0H2 M5 16v-2 M8 10l1 2 M11 8v2 M15 10l-1 2 M18 14v2"/></svg>');
  const compass=tool('Jangka pembuat lingkaran','<svg viewBox="0 0 22 22" aria-hidden="true"><path d="M11 3v4 M9 5h4 M10 7 4 19 M12 7l6 12 M7 13h8 M17 17l1 2"/><circle cx="11" cy="7" r="1.5"/></svg>');
  const meter=document.createElement('div');meter.className='protractor';meter.hidden=true;
  meter.innerHTML='<svg viewBox="0 0 200 110" role="img" aria-label="Busur derajat, geser untuk memindahkan"><g class="protractor-shape"><path d="M5 100 A95 95 0 0 1 195 100 Z" fill="#e6e2cbcc" stroke="#333"/><path d="M72 100 A28 28 0 0 1 128 100" fill="none" stroke="#333"/><path d="M95 100h10 M100 95v10" stroke="#333"/></g></svg><div class="protractor-controls"><span>Sudut</span><input type="range" min="-180" max="180" step="1" value="0" aria-label="Putar busur derajat"><output>0°</output></div>';
  right.append(meter);
  const svg=meter.querySelector('svg'),shape=svg.querySelector('g');
  for(let deg=0;deg<=180;deg+=10){const radians=deg*Math.PI/180,c=Math.cos(radians),s=Math.sin(radians),major=deg%30===0;const line=document.createElementNS('http://www.w3.org/2000/svg','line');for(const [name,val] of Object.entries({x1:100+95*c,y1:100-95*s,x2:100+(major?84:89)*c,y2:100-(major?84:89)*s,stroke:'#333','stroke-width':'.7'}))line.setAttribute(name,val);shape.append(line);if(major){const text=document.createElementNS('http://www.w3.org/2000/svg','text');text.setAttribute('x',100+76*c);text.setAttribute('y',102-76*s);text.setAttribute('font-size','7');text.setAttribute('text-anchor','middle');text.textContent=deg;shape.append(text);}}
  const rotate=meter.querySelector('input'),output=meter.querySelector('output');
  rotate.addEventListener('input',()=>{shape.setAttribute('transform',`rotate(${rotate.value} 100 100)`);output.value=`${rotate.value}°`;});
  let drag;
  svg.addEventListener('pointerdown',e=>{if(e.button!==0)return;e.preventDefault();e.stopPropagation();const p=right.getBoundingClientRect(),m=meter.getBoundingClientRect();drag={id:e.pointerId,x:e.clientX,y:e.clientY,left:(m.left-p.left)/p.width*100,top:(m.top-p.top)/p.height*100};svg.setPointerCapture(e.pointerId);});
  svg.addEventListener('pointermove',e=>{if(!drag||drag.id!==e.pointerId)return;const p=right.getBoundingClientRect();meter.style.left=Math.max(0,Math.min(70,drag.left+100*(e.clientX-drag.x)/p.width))+'%';meter.style.top=Math.max(0,Math.min(75,drag.top+100*(e.clientY-drag.y)/p.height))+'%';});
  const endDrag=e=>{if(drag&&drag.id===e.pointerId)drag=null;};svg.addEventListener('pointerup',endDrag);svg.addEventListener('pointercancel',endDrag);
  protractor.addEventListener('click',()=>{meter.hidden=!meter.hidden;protractor.setAttribute('aria-pressed',String(!meter.hidden));});
  const status=document.createElement('div');status.className='geometry-status';status.setAttribute('role','status');right.append(status);
  const overlay=document.createElementNS('http://www.w3.org/2000/svg','svg');overlay.setAttribute('viewBox','0 0 1000 1000');overlay.setAttribute('preserveAspectRatio','none');overlay.style.cssText='position:absolute;inset:0;width:100%;height:100%;pointer-events:none;z-index:5';surface.append(overlay);
  let enabled=false,gesture=null;
  compass.addEventListener('click',()=>{enabled=!enabled;window.previewGeometry.setCompass(enabled);compass.setAttribute('aria-pressed',String(enabled));status.textContent=enabled?'Jangka: tarik dari pusat ke tepi lingkaran di halaman kanan.':'';if(!enabled){gesture=null;overlay.replaceChildren();}});
  function points(e){const r=surface.getBoundingClientRect(),cx=gesture.x,cy=gesture.y,radius=Math.hypot(e.clientX-cx,e.clientY-cy);if(!radius)return null;
    const result=[];for(let i=0;i<=96;i++){const a=i*Math.PI/48;result.push([(cx+radius*Math.cos(a)-r.left)/r.width*1000,(cy+radius*Math.sin(a)-r.top)/r.height*1000]);}return result;}
  function drawPreview(pts){overlay.replaceChildren();if(!pts)return;const poly=document.createElementNS('http://www.w3.org/2000/svg','polyline');poly.setAttribute('points',pts.map(p=>p.join(',')).join(' '));poly.setAttribute('fill','none');poly.setAttribute('stroke','#555');poly.setAttribute('stroke-width','3');overlay.append(poly);}
  surface.addEventListener('pointerdown',e=>{if(!enabled||e.button!==0)return;e.preventDefault();e.stopImmediatePropagation();if(!window.previewGeometry.canDraw()){status.textContent='Data halaman tidak dapat dibaca; jangka dinonaktifkan.';return;}gesture={id:e.pointerId,x:e.clientX,y:e.clientY};surface.setPointerCapture(e.pointerId);},true);
  surface.addEventListener('pointermove',e=>{if(!gesture||e.pointerId!==gesture.id)return;e.preventDefault();e.stopImmediatePropagation();drawPreview(points(e));},true);
  function finish(e,cancel){if(!gesture||gesture.id!==e.pointerId)return;e.preventDefault();e.stopImmediatePropagation();const pts=points(e),valid=pts&&Math.hypot(e.clientX-gesture.x,e.clientY-gesture.y)>=4&&pts.every(p=>p.every(v=>v>=0&&v<=1000));gesture=null;overlay.replaceChildren();if(cancel)return;if(!valid){status.textContent='Lingkaran harus berada seluruhnya di area kerja.';return;}status.textContent=window.previewGeometry.commitCircle(pts)?'Lingkaran disimpan. Tarik lagi untuk membuat lingkaran lain.':'Lingkaran tidak dapat disimpan.';}
  surface.addEventListener('pointerup',e=>finish(e,false),true);surface.addEventListener('pointercancel',e=>finish(e,true),true);
})();
