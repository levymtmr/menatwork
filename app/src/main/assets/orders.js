'use strict';
(()=>{
 const $=id=>document.getElementById(id),t=s=>window.I18n.t(s),sizes={small:'Pequena',medium:'Média',large:'Grande'};
 let current={},pending=false,signature='',limit=20;
 const dateLabel=date=>new Date(date+'T12:00:00').toLocaleDateString(window.I18n.locale(),{weekday:'short',day:'numeric',month:'short',year:'numeric'});
 function render(counter={},error=''){
  current=counter;const sign=JSON.stringify([counter,error,pending,limit,window.I18n.language()]);if(signature===sign)return;signature=sign;
  $('ordersDate').textContent=counter.date?dateLabel(counter.date):'';for(const [id,key]of [['ordersTotal','total'],['ordersSmall','small'],['ordersMedium','medium'],['ordersLarge','large']])$(id).textContent=String(counter[key]||0);
  $('ordersUndo').disabled=pending||!counter.canUndo||!!error;document.querySelectorAll('.order-add').forEach(b=>b.disabled=pending||!!error);$('ordersError').textContent=t(error);$('ordersStatus').textContent=counter.canUndo?t('Última ordem')+': '+t(sizes[counter.lastSize]||''):'';
  const rows=(counter.history||[]).filter(r=>r.date!==counter.date),list=$('ordersHistory');list.replaceChildren();if(!rows.length){const p=document.createElement('p');p.textContent=t('Nenhuma ordem em dias anteriores.');list.append(p);}for(const r of rows.slice(0,limit)){const card=document.createElement('div');card.className='order-day';const title=document.createElement('strong');title.textContent=dateLabel(r.date)+' · '+t('Total')+': '+r.total;title.dataset.userText='';const detail=document.createElement('p');detail.textContent=t('Pequena')+': '+r.small+' · '+t('Média')+': '+r.medium+' · '+t('Grande')+': '+r.large;card.append(title,detail);list.append(card);}$('ordersMore').classList.toggle('hidden',rows.length<=limit);
 }
 function change(action,size){if(pending)return;if(typeof Android==='undefined'){$('ordersError').textContent=t('Instale o APK para contar ordens.');return;}pending=true;render(current);Android.command(action,JSON.stringify({size}));}
 document.querySelectorAll('.order-add').forEach(b=>b.onclick=()=>change('addOrder',b.dataset.size));$('ordersUndo').onclick=()=>change('undoOrder','');$('ordersMore').onclick=()=>{limit+=20;render(current);};
 window.orderCounterUpdated=counter=>{pending=false;render(counter);};window.orderCounterError=message=>{pending=false;render(current,message||'Não foi possível salvar a ordem. Tente novamente.');};
 window.OrdersUI={render(state){if(pending)return;render(state.orderCounter||{},state.orderCounterError||'');}};
})();
