(function(P){
 function docs(){var out=[document];function w(d){[].slice.call(d.querySelectorAll('iframe,frame')).forEach(function(f){try{var cd=f.contentDocument;if(cd){out.push(cd);w(cd);}}catch(e){}});}w(document);return out;}
 function findRef(r){r=String(r||'').replace(/[^a-z0-9]/gi,'');var ds=docs();for(var i=0;i<ds.length;i++){var e=ds[i].querySelector('[data-pa-ref="'+r+'"]');if(e)return e;}return null;}

 var el=findRef(P.ref);
 if(!el)return JSON.stringify({error:'element not found'});
 var tag=el.tagName; if(tag!=='INPUT'&&tag!=='TEXTAREA'&&!el.isContentEditable) return JSON.stringify({error:'not a text field'});
 var ty=(el.type||'').toLowerCase();
 var hint=((el.name||'')+' '+(el.id||'')+' '+(el.autocomplete||'')+' '+(el.getAttribute('aria-label')||'')).toLowerCase();
 if(ty==='password'||/pass|cvv|cvc|card|cc-|\botp\b|\bpin\b/.test(hint)) return JSON.stringify({error:'refused: sensitive field'});
 el.focus(); var text=String(P.text||'');
 if(el.isContentEditable){el.textContent=text;} else {
  var proto=tag==='TEXTAREA'?el.ownerDocument.defaultView.HTMLTextAreaElement.prototype:el.ownerDocument.defaultView.HTMLInputElement.prototype;
  Object.getOwnPropertyDescriptor(proto,'value').set.call(el,text);}
 el.dispatchEvent(new el.ownerDocument.defaultView.Event('input',{bubbles:true})); el.dispatchEvent(new el.ownerDocument.defaultView.Event('change',{bubbles:true}));
 if(P.submit){ var f=el.form; if(f&&f.requestSubmit)f.requestSubmit(); else el.dispatchEvent(new KeyboardEvent('keydown',{key:'Enter',keyCode:13,bubbles:true})); }
 return JSON.stringify({typed:true,length:text.length});
})(PARAMS)
