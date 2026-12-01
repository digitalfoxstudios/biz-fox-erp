const CACHE_NAME="biz-fox-erp-shell-v73";
const APP_SHELL=["./","./index.html","./login.html","./reset-password.html","./change-password.html","./staff.html","./customer.html","./setup-company.html","./register-company.html","./staff.webmanifest","./offline.html","./manifest.webmanifest","./assets/js/supabase.js","./assets/js/messaging.js","./assets/icon.svg","./assets/biz-fox-erp-logo.png","./assets/css/app-update.css?v=1","./assets/css/app.css?v=38","./assets/css/redesign.css?v=4","./assets/js/app.js?v=47","./assets/js/supabase.js","./assets/js/auth.js?v=15","./assets/js/change-password.js?v=4","./assets/css/staff.css?v=17","./assets/js/staff.js?v=35","./assets/js/customer.js?v=5","./assets/js/company-setup.js?v=1","./assets/js/company-register.js?v=1","./assets/js/app-update.js?v=2"];
self.addEventListener("install",event=>event.waitUntil(caches.open(CACHE_NAME).then(cache=>cache.addAll(APP_SHELL))));
self.addEventListener("activate",event=>event.waitUntil(caches.keys().then(keys=>Promise.all(keys.filter(key=>key!==CACHE_NAME).map(key=>caches.delete(key)))).then(()=>self.clients.claim())));
self.addEventListener("fetch",event=>{
  if(event.request.method!=="GET"||new URL(event.request.url).origin!==self.location.origin)return;
  if(event.request.mode==="navigate"){
    event.respondWith(fetch(event.request).then(response=>{
      if(response.ok){const copy=response.clone();caches.open(CACHE_NAME).then(cache=>cache.put(event.request,copy));}
      return response;
    }).catch(()=>caches.match(event.request).then(cached=>cached||caches.match("./index.html")||caches.match("./offline.html"))));
    return;
  }
  event.respondWith(caches.match(event.request).then(cached=>cached||fetch(event.request).then(response=>{
    if(response.ok){const copy=response.clone();caches.open(CACHE_NAME).then(cache=>cache.put(event.request,copy));}
    return response;
  }).catch(()=>caches.match("./offline.html"))));
});
self.addEventListener("message",event=>{if(event.data?.type==="SKIP_WAITING")self.skipWaiting();});
