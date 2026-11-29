(()=>{'use strict';
const $ = id => document.getElementById(id);
function initPreferencias(){
 let tam=Number(localStorage.getItem('obs-tam')||16);
 let alto=localStorage.getItem('obs-contraste')==='true';
 function aplicar(){document.documentElement.style.setProperty('--base',tam+'px');document.body.classList.toggle('contraste',alto);$('contraste').setAttribute('aria-pressed',String(alto));$('contraste').textContent=`Alto contraste: ${alto?'activado':'desactivado'}`;localStorage.setItem('obs-tam',String(tam));localStorage.setItem('obs-contraste',String(alto));if(ultima.length&&$('grafico'))dibujar(ultima);}
 $('texto-mas').addEventListener('click',()=>{tam=Math.min(32,tam+2);aplicar();});
 $('texto-menos').addEventListener('click',()=>{tam=Math.max(16,tam-2);aplicar();});
 $('contraste').addEventListener('click',()=>{alto=!alto;aplicar();});
 $('restablecer').addEventListener('click',()=>{tam=16;alto=false;aplicar();});aplicar();
}
initPreferencias();})();