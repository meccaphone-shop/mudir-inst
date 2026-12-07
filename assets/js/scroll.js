(function(P){
 var to=String(P.to||'down'); var h=window.innerHeight*0.8;
 if(to==='top')scrollTo(0,0); else if(to==='bottom')scrollTo(0,document.documentElement.scrollHeight);
 else if(to==='up')scrollBy(0,-h); else scrollBy(0,h);
 return JSON.stringify({scrollY:Math.round(scrollY),height:document.documentElement.scrollHeight});
})(PARAMS)
