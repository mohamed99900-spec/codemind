/* CodeMind shell cache: instant open on repeat visits, works offline for the UI */
const C='cm-shell-v4';
const ASSETS=['./','./index.html','./icons/favicon.ico','./icons/icon-180.png','./icons/icon-192.png','./icons/icon-512.png','./icons/maskable-192.png','./icons/manifest.webmanifest'];
self.addEventListener('install',e=>{self.skipWaiting();e.waitUntil(caches.open(C).then(c=>Promise.all(ASSETS.map(a=>c.add(a).catch(()=>{})))).catch(()=>{}))});
self.addEventListener('activate',e=>{e.waitUntil(caches.keys().then(ks=>Promise.all(ks.filter(k=>k!==C).map(k=>caches.delete(k)))).then(()=>self.clients.claim()).catch(()=>{}))});
self.addEventListener('fetch',e=>{const r=e.request;if(r.method!=='GET')return;
 let u;try{u=new URL(r.url)}catch(x){return}
 if(u.origin!==location.origin)return;
 const isPage=(r.mode==='navigate'&&(/\/$/.test(u.pathname)||/\/index\.html?$/i.test(u.pathname)));
 if(isPage){
  const fallback=()=>new Response('<h1 dir="rtl" style="font-family:system-ui;padding:24px">التطبيق مش متصل بالنت — افتحه تاني لما النت يرجع.</h1>',{headers:{'Content-Type':'text/html; charset=utf-8'}});
  e.respondWith(caches.open(C).then(c=>c.match('./index.html').then(cached=>{
   const old=cached?cached.clone():null;
   const net=fetch(r.url,{cache:'no-cache'}).then(res=>{
    if(!res||!res.ok)return null;
    const cmp=old?Promise.all([old.text(),res.clone().text()]).then(p=>p[0]!==p[1]).catch(()=>false):Promise.resolve(false);
    return cmp.then(changed=>c.put('./index.html',res.clone()).then(()=>{if(changed)return new Promise(ok=>setTimeout(ok,2500)).then(()=>self.clients.matchAll()).then(cs=>cs.forEach(k=>k.postMessage({cm:'update'}))).then(()=>res);return res}).catch(()=>res))
   }).catch(()=>null);
   if(cached){e.waitUntil(net);return cached}
   return net.then(res=>res||fallback())})));
  return}
 e.respondWith(caches.match(r).then(m=>m||fetch(r).catch(()=>Response.error())))});
