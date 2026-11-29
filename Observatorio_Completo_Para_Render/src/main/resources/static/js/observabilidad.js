(()=>{'use strict';
const valid=new Set([
 'consulta_indicador','aplicar_filtro','descargar_datos','comparar_territorios',
 'usar_geolocalizacion','cambiar_capa_mapa','restablecer_filtros','cambiar_vista',
 'preferencia_accesibilidad','navegar','accion_interfaz'
]);
let ga4Ready=false;
const queuedEvents=[];
window.dataLayer=window.dataLayer||[];
window.gtag=window.gtag||function(){window.dataLayer.push(arguments)};
window.gtag('js',new Date());

const clean=(value,fallback)=>{
 const text=String(value||'').normalize('NFD').replace(/[\u0300-\u036f]/g,'').toLowerCase()
  .replace(/[^a-z0-9/_-]+/g,'_').replace(/^_+|_+$/g,'').slice(0,80);
 return text||fallback;
};
const actionOf=el=>clean(el?.dataset?.analyticsAction||el?.id||el?.getAttribute?.('aria-label')||el?.getAttribute?.('href')||el?.textContent,'accion_sin_id');
const pagePath=()=>location.pathname.slice(0,120)||'/';

window.registrarAnalitica=(event,requestId=crypto.randomUUID(),action='accion_sin_id')=>{
 if(!valid.has(event))return requestId;
 const path=pagePath(),safeAction=clean(action,'accion_sin_id');
 fetch('/api/observabilidad/evento',{method:'POST',headers:{'Content-Type':'application/json','X-Request-ID':requestId},body:JSON.stringify({event,pagePath:path,action:safeAction}),keepalive:true}).then(r=>{if(!r.ok)console.warn('No se guardó el evento de observabilidad',event,path,r.status)}).catch(()=>console.warn('No se pudo enviar el evento de observabilidad',event,path));
 const params={page_path:path,accion:safeAction};
 if(ga4Ready)window.gtag('event',event,params);else queuedEvents.push({event,params});
 return requestId;
};
const track=(el,event,action=actionOf(el))=>{const id=crypto.randomUUID();if(el?.dataset)el.dataset.telemetryRequestId=id;window.registrarAnalitica(event,id,action);return id;};

// Registra interacciones reales sin guardar valores escritos ni el contenido de los filtros.
document.addEventListener('change',e=>{
 if(!e.isTrusted)return;
 const el=e.target;
 if(!(el instanceof HTMLSelectElement||el instanceof HTMLInputElement||el instanceof HTMLTextAreaElement)||el.type==='file'||el.type==='password')return;
 track(el,'aplicar_filtro');
},true);

document.addEventListener('submit',e=>{
 const form=e.target;
 if(!(form instanceof HTMLFormElement))return;
 if(form.id==='consulta-real')track(form,'consulta_indicador');
 else if(form.id==='form-comparar')track(form,'comparar_territorios');
},true);

document.addEventListener('click',e=>{
 if(!e.isTrusted)return;
 const el=e.target instanceof Element?e.target.closest('button,a,[role="button"]'):null;
 if(!el||el.hasAttribute('disabled')||el.getAttribute('aria-disabled')==='true')return;
 const id=el.id||'',action=actionOf(el);
 if(el.hasAttribute('download'))track(el,'descargar_datos',id||'descarga');
 else if(id==='descargar'||id.startsWith('exportar-'))return; // Los handlers registran solo cuando crean el archivo.
 else if(id==='mapa-consultar')track(el,'consulta_indicador');
 else if(id==='comparar-dos')track(el,'comparar_territorios');
 else if(id.startsWith('usar-ubicacion'))track(el,'usar_geolocalizacion');
 else if(el.matches('[data-mapa-capa]'))track(el,'cambiar_capa_mapa',el.dataset.mapaCapa||id);
 else if(id==='restablecer-filtros'||id==='mapa-restablecer'||id==='limpiar')track(el,'restablecer_filtros');
 else if(id==='vista-mensual'||id==='vista-anual')track(el,'cambiar_vista');
 else if(['texto-mas','texto-menos','contraste','restablecer'].includes(id))track(el,'preferencia_accesibilidad');
 else if(el instanceof HTMLAnchorElement&&!el.getAttribute('href')?.startsWith('#'))track(el,'navegar',el.origin===location.origin?el.pathname:el.hostname);
 else if(el instanceof HTMLAnchorElement)track(el,'accion_interfaz',action);
 else if(el instanceof HTMLButtonElement||el.getAttribute('role')==='button')track(el,'accion_interfaz',action);
},true);

fetch('/api/observabilidad/config').then(r=>r.ok?r.json():null).then(c=>{
 const ga4=(c?.ga4MeasurementId||'').trim();
 if(!/^G-[A-Z0-9]+$/.test(ga4))return;
 window.gtag('config',ga4,{send_page_view:true});
 ga4Ready=true;
 while(queuedEvents.length){const item=queuedEvents.shift();window.gtag('event',item.event,item.params)}
 const s=document.createElement('script');s.async=true;s.src='https://www.googletagmanager.com/gtag/js?id='+encodeURIComponent(ga4);document.head.append(s);
}).catch(()=>{});
})();
