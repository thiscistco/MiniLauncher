/* Journal preview: each physical page owns its date and ten independent rows. */
(()=>{
  'use strict';
  const pages=[...document.querySelectorAll('.page:not(.spread-stationary)')].slice(0,2);
  if(pages.length!==2)return;
  const blank=()=>({version:1,date:'',rows:Array.from({length:10},()=>['','',''])});
  const key=n=>`minilauncher-journal-page-v1:${n}`;
  function load(n){try{const raw=localStorage.getItem(key(n));if(raw===null)return {data:blank(),valid:true};const data=JSON.parse(raw);if(!data||data.version!==1||typeof data.date!=='string'||!/^$|^\d{4}-\d{2}-\d{2}$/.test(data.date)||!Array.isArray(data.rows)||data.rows.length!==10||!data.rows.every(r=>Array.isArray(r)&&r.length===3&&r.every(v=>typeof v==='string'&&v.length<=500)))throw Error('invalid');return {data,valid:true};}catch(_){return {data:blank(),valid:false};}}
  const panels=pages.map((page,side)=>{const root=document.createElement('section');root.className='journal-page';root.hidden=true;root.setAttribute('aria-label',`Jurnal harian halaman ${side?'kanan':'kiri'}`);root.addEventListener('pointerdown',e=>{e.stopPropagation();if(e.pointerType==='pen'){const surface=page.querySelector('.tab-ink-surface');if(surface){e.preventDefault();surface.dispatchEvent(new PointerEvent('pointerdown',{bubbles:true,pointerId:e.pointerId,pointerType:e.pointerType,clientX:e.clientX,clientY:e.clientY,button:e.button,buttons:e.buttons,pressure:e.pressure}));}}});page.append(root);return root;});
  function render(root,n){
    const {data,valid}=load(n);root.replaceChildren();let date=document.createElement('label');date.className='journal-date';date.append('Tanggal: ');let picker=document.createElement('input');picker.type='date';picker.setAttribute('aria-label',`Tanggal jurnal halaman ${n}`);picker.value=data.date;picker.disabled=!valid;date.append(picker);root.append(date);
    let table=document.createElement('div');table.className='journal-table';table.setAttribute('role','table');table.setAttribute('aria-label',`Tabel jurnal halaman ${n}`);root.append(table);
    function save(){try{if(!valid)throw Error('invalid');localStorage.setItem(key(n),JSON.stringify(data));}catch(_){alert('Jurnal gagal disimpan. Salin isian sebelum meninggalkan halaman.');}}
    picker.addEventListener('change',()=>{data.date=picker.value;save()});
    const cell=(text,head=false)=>{let e=document.createElement('div');e.className='journal-cell'+(head?' journal-head':'');e.setAttribute('role',head?'columnheader':'cell');if(text!==undefined)e.textContent=text;table.append(e);return e;};
    for(const label of ['No','Mata Pelajaran','Materi','Keterangan'])cell(label,true);
    for(let row=0;row<10;row++){cell(String(row+1));for(let col=0;col<3;col++){let box=cell(),input=document.createElement('input');input.type='text';input.maxLength=500;input.value=data.rows[row][col];input.disabled=!valid;input.setAttribute('aria-label',`${['Mata Pelajaran','Materi','Keterangan'][col]} baris ${row+1} halaman ${n}`);input.addEventListener('input',()=>{data.rows[row][col]=input.value;save()});box.append(input);}}
    if(!valid){let status=document.createElement('div');status.textContent='Data jurnal tidak dapat dibaca; pengeditan dinonaktifkan.';root.append(status);}
  }
  window.journalSetVisible=(visible,spread=0)=>{panels.forEach((panel,side)=>{panel.hidden=!visible;if(visible)render(panel,spread*2+side+1);});};
})();
