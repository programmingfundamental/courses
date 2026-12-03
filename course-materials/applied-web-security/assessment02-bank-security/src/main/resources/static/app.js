'use strict';
document.querySelectorAll('[data-copy]').forEach(button=>button.addEventListener('click',async()=>{
  try { await navigator.clipboard.writeText(button.dataset.copy);button.textContent='Копирано'; }
  catch { button.textContent='Маркирайте и копирайте текста'; }
}));
const report=document.getElementById('report-form');
if(report){
  const status=document.getElementById('save-status');
  let dirty=false,revision=0,timer,queue=Promise.resolve();
  function payload(){return Object.fromEntries([1,2,3].map(n=>['answer'+n,report.elements['answer'+n].value]));}
  function save(){
    clearTimeout(timer);if(!dirty)return queue;
    const snapshot=payload(),version=revision;
    queue=queue.catch(()=>{}).then(async()=>{
      const response=await fetch('/api/answers',{method:'POST',headers:{'Content-Type':'application/json','X-CSRF-Token':report.elements.csrf.value},body:JSON.stringify(snapshot)});
      if(!response.ok||!response.headers.get('Content-Type')?.includes('application/json'))throw new Error('Връзката или сесията е прекъсната. Запазете текста си и влезте отново.');
      const data=await response.json();if(!data.saved)throw new Error('Записването не е потвърдено.');
      if(version===revision){dirty=false;status.textContent='Запазено';}
    }).catch(error=>{status.textContent='Не е запазено: '+error.message;throw error;});return queue;
  }
  report.querySelectorAll('textarea').forEach(area=>area.addEventListener('input',()=>{dirty=true;revision++;status.textContent='Запазване…';clearTimeout(timer);timer=setTimeout(()=>save().catch(()=>{}),650);}));
  report.addEventListener('submit',async event=>{
    event.preventDefault();const button=event.submitter;button.disabled=true;
    try { await save();dirty=false;HTMLFormElement.prototype.submit.call(report); }
    catch { button.disabled=false; }
  });
  document.getElementById('download-ready')?.addEventListener('click',async event=>{
    event.preventDefault();try{await save();window.location.assign('/api/export');}catch{}
  });
  document.getElementById('print').addEventListener('click',async()=>{
    try{await save();document.querySelectorAll('.print-only').forEach(n=>n.remove());report.querySelectorAll('textarea').forEach(area=>{const p=document.createElement('p');p.className='print-only';p.textContent=area.value;area.after(p);});document.querySelectorAll('.evidence').forEach(e=>e.open=true);window.print();}catch{}
  });
  window.addEventListener('beforeunload',event=>{if(dirty){event.preventDefault();event.returnValue='';}});
}
