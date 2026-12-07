(function(P){
 function docs(){var out=[document];function w(d){[].slice.call(d.querySelectorAll('iframe,frame')).forEach(function(f){try{var cd=f.contentDocument;if(cd){out.push(cd);w(cd);}}catch(e){}});}w(document);return out;}
 function findRef(r){r=String(r||'').replace(/[^a-z0-9]/gi,'');var ds=docs();for(var i=0;i<ds.length;i++){var e=ds[i].querySelector('[data-pa-ref="'+r+'"]');if(e)return e;}return null;}
 function vis(e){var r=e.getBoundingClientRect();var s=getComputedStyle(e);return r.width>0&&r.height>0&&s.visibility!=='hidden'&&s.display!=='none';}
 var sel='a[href],button,input,textarea,select,[role=button],[role=link],[onclick],summary';
 var els=[];docs().forEach(function(d,di){[].slice.call(d.querySelectorAll(sel)).filter(vis).forEach(function(e){e.__fr=di;els.push(e);});
  if(P.hidden){[].slice.call(d.querySelectorAll('a,[onclick],button')).forEach(function(e){if(!vis(e)&&els.indexOf(e)<0){e.__fr=di;e.__h=1;els.push(e);}});}
 });
 var out=[];var i=0;
 els.forEach(function(e){ if(out.length>=(P.hidden?300:150))return; var ref='n'+(++i); e.setAttribute('data-pa-ref',ref);
  var t=(e.innerText||e.value||e.getAttribute('aria-label')||e.placeholder||e.title||'').trim().slice(0,100);
  if(e.type==='password'||e.getAttribute('data-pa-secret'))t='';
  var o={ref:ref,tag:e.tagName.toLowerCase(),text:t}; if(e.__fr)o.frame=e.__fr; if(e.__h){o.hidden=true;o.text=String(e.textContent||'').trim().slice(0,100);} var oc=e.getAttribute&&e.getAttribute('onclick'); if(oc)o.onclick=oc.slice(0,80);
  if(e.type)o.type=e.type; if(e.name)o.name=e.name; if(e.href)o.href=String(e.href).slice(0,200);
  if(e.placeholder)o.placeholder=e.placeholder;
  if(e.tagName==='INPUT'||e.tagName==='TEXTAREA'){ o.value=(e.type==='password'||e.getAttribute('data-pa-secret'))?'***':String(e.value||'').slice(0,100); }
  out.push(o);});
 var text='';docs().forEach(function(d){if(d.body&&d.body.innerText)text+=d.body.innerText+'\n';});text=text.slice(0,60000);var snip=text?'':((document.documentElement.outerHTML||'').slice(0,3000));
 return JSON.stringify({url:location.href,title:document.title,text:text,elements:out,scrollY:Math.round(scrollY),height:document.documentElement.scrollHeight,frames:docs().length-1,html_snippet:snip});
})(PARAMS)
