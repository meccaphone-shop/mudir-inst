(function(P){
 function docs(){var out=[document];function w(d){[].slice.call(d.querySelectorAll('iframe,frame')).forEach(function(f){try{var cd=f.contentDocument;if(cd){out.push(cd);w(cd);}}catch(e){}});}w(document);return out;}
 function vis(e){var r=e.getBoundingClientRect();var s=e.ownerDocument.defaultView.getComputedStyle(e);return r.width>0&&r.height>0&&s.visibility!=='hidden'&&s.display!=='none';}
 function setv(el,v){var w=el.ownerDocument.defaultView;var d=Object.getOwnPropertyDescriptor(w.HTMLInputElement.prototype,'value');el.focus();d.set.call(el,v);el.dispatchEvent(new w.Event('input',{bubbles:true}));el.dispatchEvent(new w.Event('change',{bubbles:true}));el.setAttribute('data-pa-secret','1');}
 var ds=docs();
 for(var i=0;i<ds.length;i++){
  var d=ds[i], w=d.defaultView; var o; try{o=w.location.origin;}catch(e){continue;}
  if(o!==P.origin) continue;
  var pws=[].slice.call(d.querySelectorAll('input[type=password]')).filter(vis);
  if(!pws.length) continue;
  var pw=pws[0];
  var ins=[].slice.call(d.querySelectorAll('input')).filter(function(x){var t=(x.type||'text').toLowerCase();return vis(x)&&(t==='text'||t==='email'||t==='tel'||t==='');});
  var user=null; for(var k=0;k<ins.length;k++){ if(ins[k].compareDocumentPosition(pw)&4) user=ins[k]; }
  if(user&&P.u!=null) setv(user,String(P.u));
  setv(pw,String(P.p));
  var submitted=false;
  if(P.submit){
   var f=pw.form;
   var btn=[].slice.call(d.querySelectorAll('button,input[type=submit],input[type=button],a,[onclick],div,span')).filter(function(b){
     if(!vis(b))return false; var t=(b.innerText||b.value||'').trim(); return t.length<24&&/^(log\s?in|sign\s?in|submit|login|دخول|تسجيل الدخول|ok)$/i.test(t);})[0];
   if(btn){btn.click();submitted=true;}
   else if(f&&f.requestSubmit){f.requestSubmit();submitted=true;}
  }
  return JSON.stringify({filled:true,user_field:!!user,submitted:submitted});
 }
 return JSON.stringify({filled:false,reason:'no_login_form_on_this_page'});
})(PARAMS)
