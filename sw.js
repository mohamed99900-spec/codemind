/* CodeMind shell cache: instant open on repeat visits, works offline for the UI */
const C='cm-shell-v3';
const ASSETS=['./','./index.html','./icons/favicon.ico','./icons/icon-180.png','./icons/icon-192.png','./icons/icon-512.png','./icons/maskable-192.png','./icons/manifest.webmanifest'];
self.addEventListener('install',e=>{self.skipWaiting();e.waitUntil(caches.open(C).then(c=>Promise.all(ASSETS.map(a=>c.add(a).catch(()=>{})))).catch(()=>{}))});
self.addEventListener('activate',e=>{e.waitUntil(caches.keys().then(ks=>Promise.all(ks.filter(k=>k!==C).map(k=>caches.delete(k)))).then(()=>self.clients.claim()).catch(()=>{}))});
self.addEventListener('fetch',e=>{const r=e.request;if(r.method!=='GET')return;
 let u;try{u=new URL(r.url)}catch(x){return}
 if(u.origin!==location.origin)return;
 const isPage=r.mode==='navigate'||/\.html?$/i.test(u.pathname);
 if(isPage){
  e.respondWith(fetch(r).then(res=>{try{const cp=res.clone();caches.open(C).then(c=>c.put('./index.html',cp)).catch(()=>{})}catch(x){}return res})
   .catch(()=>caches.match('./index.html').then(m=>m||caches.match('./')).then(m=>m||new Response('<h1 dir="rtl" style="font-family:system-ui;padding:24px">التطبيق مش متصل بالنت — افتحه تاني لما النت يرجع.</h1>',{headers:{'Content-Type':'text/html; charset=utf-8'}}))));
  return}
 e.respondWith(caches.match(r).then(m=>m||fetch(r).catch(()=>Response.error())))});
