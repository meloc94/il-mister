/* Aspetto del gioco. 'auto' = menu e Carriera di giorno, partita di notte sotto i riflettori; oppure sempre 'giorno' o sempre 'notte'.
   Sta in un file a parte e parte prima di tutto, così la pagina nasce già del colore giusto. */
(()=>{
  const FONDO={giorno:'#edf1ee',notte:'#0b1411'},h=document.documentElement;let scelta='auto';
  try{scelta=localStorage.getItem('ilmister_tema')||'auto'}catch(e){}
  if(scelta!=='auto'&&!FONDO[scelta])scelta='auto';
  const TEMA=window.TEMA={v:'start',ora:'',get scelta(){return scelta},
    scegli(s){scelta=s;try{localStorage.setItem('ilmister_tema',s)}catch(e){}TEMA.vista(TEMA.v)},
    vista(v){
      TEMA.v=v;const t=scelta==='auto'?(v==='game'?'notte':'giorno'):scelta;if(t===TEMA.ora)return;
      h.classList.remove('giorno','notte');h.classList.add(t);TEMA.ora=t;
      const m=document.querySelector('meta[name=theme-color]');if(m)m.content=FONDO[t];
      try{window.Telefono&&Telefono.barre(FONDO[t],t==='giorno')}catch(e){}   // barre di sistema, solo nell'app Android
    }};
  TEMA.vista('start');
})();
