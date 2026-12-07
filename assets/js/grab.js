(function(P){
 function docs(){var out=[document];function w(d){[].slice.call(d.querySelectorAll('iframe,frame')).forEach(function(f){try{var cd=f.contentDocument;if(cd){out.push(cd);w(cd);}}catch(e){}});}w(document);return out;}
 function vis(e){var r=e.getBoundingClientRect();var s=e.ownerDocument.defaultView.getComputedStyle(e);return r.width>0&&r.height>0&&s.visibility!=='hidden'&&s.display!=='none';}
 var ds=docs();
 for(var i=0;i<ds.length;i++){
  var d=ds[i]; var o; try{o=d.defaultView.location.origin;}catch(e){continue;}
  if(o!==P.origin) continue;
  var pws=[].slice.call(d.querySelectorAll('input[type=password]')).filter(function(x){return vis(x)&&x.value;});
  if(!pws.length) continue;
  var pw=pws[0];
  var ins=[].slice.call(d.querySelectorAll('input')).filter(function(x){var t=(x.type||'text').toLowerCase();return vis(x)&&(t==='text'||t==='email'||t==='tel'||t==='');});
  var user=null; for(var k=0;k<ins.length;k++){ if(ins[k].compareDocumentPosition(pw)&4) user=ins[k]; }
  return JSON.stringify({u:user?String(user.value):'',p:String(pw.value)});
 }
 return JSON.stringify({error:'no_filled_password_field'});
})(PARAMS)
