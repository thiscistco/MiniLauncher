/* Five independent daily journals per two-page spread; slot zero keeps the legacy page key. */
(()=>{
  'use strict';
  const pages=[...document.querySelectorAll('.page:not(.spread-stationary)')].slice(0,2);
  if(pages.length!==2)return;
  const blank=()=>({version:1,date:'',rows:Array.from({length:10},()=>['','',''])});
  const key=(n,slot)=>`minilauncher-journal-page-v1:${n}${slot?':'+slot:''}`;
  function load(n,slot){try{const raw=localStorage.getItem(key(n,slot));if(raw===null)return {data:blank(),valid:true};const data=JSON.parse(raw);if(!data||data.version!==1||typeof data.date!=='string'||!/^$|^\d{4}-\d{2}-\d{2}$/.test(data.date)||!Array.isArray(data.rows)||data.rows.length!==10||!data.rows.every(r=>Array.isArray(r)&&r.length===3&&r.every(v=>typeof v==='string'&&v.length<=500)))throw Error('invalid');return {data,valid:true};}catch(_){return {data:blank(),valid:false};}}
  const panels=pages.map((page,side)=>{const root=document.createElement('section');root.className='journal-page';root.hidden=true;root.setAttribute('aria-label',`Jurnal harian halaman ${side?'kanan':'kiri'}`);root.addEventListener('pointerdown',e=>{e.stopPropagation();if(e.pointerType==='pen'){const surface=page.querySelector('.tab-ink-surface');if(surface){e.preventDefault();surface.dispatchEvent(new PointerEvent('pointerdown',{bubbles:true,pointerId:e.pointerId,pointerType:e.pointerType,clientX:e.clientX,clientY:e.clientY,button:e.button,buttons:e.buttons,pressure:e.pressure}));}}});page.append(root);return root;});
  function render(root,n,side){
    root.replaceChildren();for(let slot=0;slot<(side?2:3);slot++){
      const {data,valid}=load(n,slot),rows=side&&slot===1?9:10,suffix=slot?` tabel ${slot+1}`:'';
      let block=document.createElement('div');block.className='journal-block';block.setAttribute('aria-label',`Jurnal ${side?slot+4:slot+1} halaman ${n}`);root.append(block);
      let date=document.createElement('label');date.className='journal-date';date.append('Tanggal: ');let picker=document.createElement('input');picker.type='date';picker.setAttribute('aria-label',`Tanggal jurnal halaman ${n}${suffix}`);picker.value=data.date;picker.disabled=!valid;date.append(picker);block.append(date);
      let table=document.createElement('div');table.className='journal-table';table.style.setProperty('--journal-rows',rows);table.setAttribute('role','table');table.setAttribute('aria-label',`Tabel jurnal halaman ${n}${suffix}`);block.append(table);
      function save(){try{if(!valid)throw Error('invalid');localStorage.setItem(key(n,slot),JSON.stringify(data));}catch(_){alert('Jurnal gagal disimpan. Salin isian sebelum meninggalkan halaman.');}}
      picker.addEventListener('change',()=>{data.date=picker.value;save()});
      const cell=(text,head=false)=>{let e=document.createElement('div');e.className='journal-cell'+(head?' journal-head':'');e.setAttribute('role',head?'columnheader':'cell');if(text!==undefined)e.textContent=text;table.append(e);return e;};
      for(const label of ['No','Mata Pelajaran','Materi','Keterangan'])cell(label,true);
      for(let row=0;row<rows;row++){cell(String(row+1));for(let col=0;col<3;col++){let box=cell(),input=document.createElement('input');input.type='text';input.maxLength=500;input.value=data.rows[row][col];input.disabled=!valid;input.setAttribute('aria-label',`${['Mata Pelajaran','Materi','Keterangan'][col]} baris ${row+1} halaman ${n}${suffix}`);input.addEventListener('input',()=>{data.rows[row][col]=input.value;save()});box.append(input);}}
      if(!valid){date.title='Data jurnal tidak dapat dibaca; pengeditian dinonaktifkan.';picker.setAttribute('aria-description',date.title);}
    }
  }
  window.journalSetVisible=(visible,spread=0)=>{panels.forEach((panel,side)=>{panel.hidden=!visible;if(visible)render(panel,spread*2+side+1,side);});};
})();
