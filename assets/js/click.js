(function(P){
 function docs(){var out=[document];function w(d){[].slice.call(d.querySelectorAll('iframe,frame')).forEach(function(f){try{var cd=f.contentDocument;if(cd){out.push(cd);w(cd);}}catch(e){}});}w(document);return out;}
 function findRef(r){r=String(r||'').replace(/[^a-z0-9]/gi,'');var ds=docs();for(var i=0;i<ds.length;i++){var e=ds[i].querySelector('[data-pa-ref="'+r+'"]');if(e)return e;}return null;}
 function vis(e){var r=e.getBoundingClientRect();var s=getComputedStyle(e);return r.width>0&&r.height>0&&s.visibility!=='hidden'&&s.display!=='none';}
 var el=null;
 if(P.ref){ el=findRef(P.ref); }
 else if(P.text){ var q=String(P.text).toLowerCase();
  var c=[];docs().forEach(function(d){c=c.concat([].slice.call(d.querySelectorAll('a,button,[role=button],[role=link],input[type=submit],input[type=button],summary,[onclick]')).filter(P.hidden?function(){return true;}:vis));});
  el=c.find(function(e){return (e.innerText||e.value||e.getAttribute('aria-label')||'').toLowerCase().indexOf(q)>=0;}); }
 if(!el) return JSON.stringify({error:'element not found'});
 try{el.scrollIntoView({block:'center'});}catch(x){}
 var info={tag:el.tagName.toLowerCase(),text:String(el.innerText||el.value||'').trim().slice(0,80)};
 try{var W=el.ownerDocument.defaultView;['mouseover','mouseenter','mousedown','mouseup'].forEach(function(t){el.dispatchEvent(new W.MouseEvent(t,{bubbles:true,cancelable:true,view:W}));});}catch(x){}
 el.click(); return JSON.stringify({clicked:info});
})(PARAMS)
