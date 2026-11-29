import { createClient } from "https://esm.sh/@supabase/supabase-js@2.90.1";

const SUPABASE_URL = "https://ulhnkrtbswolpywesbgx.supabase.co";
const SUPABASE_PUBLISHABLE_KEY = "sb_publishable_TbdpsU_kyvXHuc9bo2R-bQ_QjFoFaW7";

const DB_NAME = "biz-fox-erp-offline";
const DB_VERSION = 1;
const nativeFetch = window.fetch.bind(window);
let serverReachable = navigator.onLine;

function openOfflineDb() {
  return new Promise((resolve, reject) => {
    const request = indexedDB.open(DB_NAME, DB_VERSION);
    request.onupgradeneeded = () => {
      const db = request.result;
      if (!db.objectStoreNames.contains("responses")) db.createObjectStore("responses", { keyPath: "key" });
      if (!db.objectStoreNames.contains("outbox")) db.createObjectStore("outbox", { keyPath: "id" });
    };
    request.onsuccess = () => resolve(request.result);
    request.onerror = () => reject(request.error);
  });
}
async function dbAction(storeName, mode, action) {
  const db = await openOfflineDb();
  return new Promise((resolve, reject) => {
    const tx = db.transaction(storeName, mode);
    const store = tx.objectStore(storeName);
    const result = action(store);
    tx.oncomplete = () => { db.close(); resolve(result?.result); };
    tx.onerror = () => { db.close(); reject(tx.error); };
  });
}
function jwtSubject(headers) {
  const token = headers.get("Authorization")?.replace(/^Bearer\s+/i, "");
  try {
    const part = token?.split(".")[1];
    return part ? JSON.parse(atob(part.replace(/-/g, "+").replace(/_/g, "/"))).sub || "guest" : "guest";
  } catch { return "guest"; }
}
const responseKey = (url, headers) => jwtSubject(headers) + ":" + url;
async function cachedResponse(key) {
  const db = await openOfflineDb();
  return new Promise((resolve, reject) => {
    const request = db.transaction("responses", "readonly").objectStore("responses").get(key);
    request.onsuccess = () => { const item = request.result; db.close(); resolve(item || null); };
    request.onerror = () => { db.close(); reject(request.error); };
  });
}
async function storeResponse(key, response) {
  const item = { key, body: await response.clone().text(), status: response.status, statusText: response.statusText, headers: [...response.headers.entries()], savedAt: Date.now() };
  await dbAction("responses", "readwrite", store => store.put(item));
}
async function mergePendingRows(url, cachedBody) {
  let parsed;
  try { parsed = JSON.parse(cachedBody); } catch { return cachedBody; }
  if (!Array.isArray(parsed)) return cachedBody;
  const table = new URL(url).pathname.split("/").pop();
  const items = await outboxItems().catch(() => []);
  for (const item of items) {
    const pendingUrl = new URL(item.url);
    if (pendingUrl.pathname.split("/").pop() !== table) continue;
    if (item.method === "POST") {
      try {
        const body = JSON.parse(item.body);
        const rows = Array.isArray(body) ? body : [body];
        rows.forEach(row => {
          if (row && !parsed.some(existing => existing.id && existing.id === row.id)) {
            if (!row.created_at) row.created_at = new Date(item.createdAt).toISOString();
            parsed.push(row);
          }
        });
      } catch {}
    } else if (pendingUrl.searchParams.get("id")?.startsWith("eq.")) {
      const id = pendingUrl.searchParams.get("id").slice(3);
      const index = parsed.findIndex(row => row.id === id);
      if (item.method === "PATCH" && index >= 0) {
        try { Object.assign(parsed[index], JSON.parse(item.body)); } catch {}
      } else if (item.method === "DELETE" && index >= 0) parsed.splice(index, 1);
    }
  }
  return JSON.stringify(parsed);
}
async function queueStorageUpload(url, method, headers, body) {
  let bytes;
  if (body instanceof Blob) bytes = await body.arrayBuffer();
  else if (body instanceof ArrayBuffer) bytes = body;
  else if (ArrayBuffer.isView(body)) bytes = body.buffer.slice(body.byteOffset, body.byteOffset + body.byteLength);
  else throw new Error("This file type cannot be stored for offline upload.");
  const id = crypto.randomUUID();
  const createdAt = await nextQueueTime();
  await dbAction("outbox", "readwrite", store => store.put({
    id, kind: "storage", url, method, headers: [...headers.entries()], body: bytes, createdAt, attempts: 0
  }));
  await setOfflineState();
  const key = new URL(url).pathname.split("/storage/v1/object/")[1] || "";
  return new Response(JSON.stringify({ Key: key, Id: "offline-" + id }), { status: 200, headers: { "Content-Type": "application/json" } });
}
let lastQueueTime = 0;
async function nextQueueTime() {
  if (!lastQueueTime) {
    const existing = await outboxItems().catch(() => []);
    lastQueueTime = existing.length ? existing[existing.length - 1].createdAt : 0;
  }
  lastQueueTime = Math.max(Date.now(), lastQueueTime + 1);
  return lastQueueTime;
}
async function outboxItems() {
  const db = await openOfflineDb();
  return new Promise((resolve, reject) => {
    const request = db.transaction("outbox", "readonly").objectStore("outbox").getAll();
    request.onsuccess = () => { db.close(); resolve((request.result || []).sort((a,b)=>a.createdAt-b.createdAt)); };
    request.onerror = () => { db.close(); reject(request.error); };
  });
}
async function setOfflineState() {
  let items = [];
  try { items = await outboxItems(); } catch {}
  window.BizFoxOfflineState = { online: navigator.onLine && serverReachable, pending: items.length, failed: items.filter(item => item.lastError).length };
  window.dispatchEvent(new CustomEvent("bizfox:syncstate", { detail: window.BizFoxOfflineState }));
}
async function queueRequest(url, method, headers, body) {
  const parsed = JSON.parse(body || "null");
  let queuedBody = body || "";
  let localRecord = null;
  if (method === "POST" && parsed && typeof parsed === "object") {
    const addId = row => {
      if (row && typeof row === "object" && !Array.isArray(row)) {
        if (!row.id) row.id = crypto.randomUUID();
        if (!row.created_at) row.created_at = new Date().toISOString();
        if (!row.updated_at) row.updated_at = row.created_at;
        return row;
      }
      return row;
    };
    const prepared = Array.isArray(parsed) ? parsed.map(addId) : addId(parsed);
    queuedBody = JSON.stringify(prepared);
    localRecord = Array.isArray(prepared) ? prepared[0] : prepared;
  }
  const id = crypto.randomUUID();
  const createdAt = await nextQueueTime();
  await dbAction("outbox", "readwrite", store => store.put({
    id, url, method, headers: [...headers.entries()], body: queuedBody, createdAt, attempts: 0
  }));
  await setOfflineState();
  return localRecord;
}
let syncRunning = false;
async function syncOutbox() {
  if (!navigator.onLine || syncRunning) return;
  syncRunning = true;
  let syncedCount = 0;
  try {
    const items = await outboxItems();
    for (const item of items) {
      const headers = new Headers(item.headers);
      try {
        const sessionResult = await supabase.auth.getSession();
        if (sessionResult.data?.session?.access_token) headers.set("Authorization", "Bearer " + sessionResult.data.session.access_token);
        const response = await nativeFetch(item.url, { method: item.method, headers, body: item.body || undefined });
        serverReachable = true;
        let alreadyApplied = false;
        if (response.status === 409 && item.method === "POST") {
          try {
            const posted = JSON.parse(item.body);
            const first = Array.isArray(posted) ? posted[0] : posted;
            if (first?.id) {
              const verifyUrl = new URL(item.url);
              verifyUrl.search = "";
              verifyUrl.searchParams.set("id", "eq." + first.id);
              verifyUrl.searchParams.set("select", "id");
              const verify = await nativeFetch(verifyUrl.href, { headers });
              if (verify.ok) {
                const found = await verify.json();
                alreadyApplied = Array.isArray(found) && found.some(row => row.id === first.id);
              }
            }
          } catch {}
        }
        if (response.ok || alreadyApplied) {
          if (response.ok && item.method === "POST") {
            const changedTable = new URL(item.url).pathname.split("/").pop();
            if (changedTable === "tasks" || changedTable === "chat_messages") {
              await notifyBizFoxPushMutation(new URL(item.url), item.method, item.body, response.clone());
            }
          }
          await dbAction("outbox", "readwrite", store => store.delete(item.id));
          await dbAction("responses", "readwrite", store => store.clear());
          syncedCount++;
          continue;
        }
        const message = await response.clone().text();
        await dbAction("outbox", "readwrite", store => store.put({ ...item, attempts: (item.attempts || 0) + 1, lastError: message.slice(0, 500) }));
        break;
      } catch (error) {
        serverReachable = false;
        await dbAction("outbox", "readwrite", store => store.put({ ...item, attempts: (item.attempts || 0) + 1, lastError: String(error).slice(0, 500) }));
        break;
      }
    }
  } catch (error) { console.warn("Offline sync is waiting", error); }
  finally {
    syncRunning = false;
    await setOfflineState();
    const state = window.BizFoxOfflineState;
    if (state.online && state.pending === 0 && syncedCount > 0) {
      window.dispatchEvent(new CustomEvent("bizfox:synccomplete", { detail: { synced: syncedCount } }));
    }
  }
}
window.BizFoxOffline = {
  syncNow: syncOutbox,
  async getStatus() { await setOfflineState(); return window.BizFoxOfflineState; },

};
window.addEventListener("online", syncOutbox);
window.addEventListener("online", setOfflineState);
window.addEventListener("online", () => window.dispatchEvent(new CustomEvent("bizfox:online")));
window.addEventListener("offline", setOfflineState);
window.addEventListener("load", () => { setOfflineState(); if (navigator.onLine) syncOutbox(); });
window.setInterval?.(() => { if (navigator.onLine) syncOutbox(); }, 60000);

window.fetch = async (input, init = {}) => {
  const requestUrl = typeof input === "string" ? input : input.url;
  const method = String(init.method || (typeof input === "string" ? "GET" : input.method) || "GET").toUpperCase();
  const url = new URL(requestUrl, location.href);
  const isDatabaseApi = url.origin === SUPABASE_URL && url.pathname.startsWith("/rest/v1/");
  const isStorageUpload = url.origin === SUPABASE_URL && url.pathname.startsWith("/storage/v1/object/") && ["POST","PUT"].includes(method);
  if (!isDatabaseApi && !isStorageUpload) return nativeFetch(input, init);
  const headers = new Headers(init.headers || (typeof input === "string" ? undefined : input.headers));
  const key = responseKey(url.href, headers);

  if (isStorageUpload) {
    try { const response = await nativeFetch(input, init); serverReachable = true; return response; }
    catch (error) {
      serverReachable = false;
      await setOfflineState();
      return queueStorageUpload(url.href, method, headers, init.body);
    }
  }

  if (method === "GET") {
    try {
      const response = await nativeFetch(input, init);
      serverReachable = true;
      if (response.ok) { try { await storeResponse(key, response); } catch (error) { console.warn("Offline cache write failed", error); } }
      return response;
    } catch (error) {
      serverReachable = false;
      await setOfflineState();
      const cached = await cachedResponse(key).catch(() => null);
      if (cached) {
        const body = await mergePendingRows(url.href, cached.body).catch(() => cached.body);
        return new Response(body, { status: cached.status, statusText: cached.statusText, headers: cached.headers });
      }
      throw error;
    }
  }

  if (["POST", "PATCH", "PUT", "DELETE"].includes(method)) {
    try {
      let requestInit = init;
      const mutationTable = url.pathname.split("/").pop();
      if (method === "POST" && ["tasks", "chat_messages"].includes(mutationTable)) {
        const prefer = headers.get("Prefer") || "";
        const forcedPrefer = prefer.replace(/return=(minimal|headers-only)/i, "return=representation");
        headers.set("Prefer", forcedPrefer || "return=representation");
        requestInit = { ...init, headers };
      }
      const response = await nativeFetch(input, requestInit);
      serverReachable = true;
      if (response.ok && method !== "DELETE") void notifyBizFoxPushMutation(url, method, requestInit.body, response.clone());
      return response;
    }
    catch (error) {
      serverReachable = false;
      await setOfflineState();
      const body = init.body;
      if (typeof body !== "string" || !url.pathname.startsWith("/rest/v1/")) throw error;
      const localRecord = await queueRequest(url.href, method, headers, body);
      const wantsRepresentation = (headers.get("Prefer") || "").includes("return=representation");
      if (wantsRepresentation && method === "POST" && localRecord) {
        const accept = headers.get("Accept") || "";
        const result = accept.includes("vnd.pgrst.object") ? localRecord : [localRecord];
        return new Response(JSON.stringify(result), { status: 201, headers: { "Content-Type": "application/json" } });
      }
      return new Response(null, { status: method === "POST" ? 201 : 204 });
    }
  }
  return nativeFetch(input, init);
};

export const supabase = createClient(SUPABASE_URL, SUPABASE_PUBLISHABLE_KEY, {
  auth: { autoRefreshToken: true, persistSession: true, detectSessionInUrl: true }
});


async function notifyBizFoxPushMutation(url, method, requestBody, response) {
  try {
    const table = url.pathname.split("/").pop();
    if (table !== "tasks" && table !== "chat_messages") return;
    const parsedPayload = typeof requestBody === "string" ? JSON.parse(requestBody) : null;
    const payload = Array.isArray(parsedPayload) ? parsedPayload[0] : parsedPayload;
    if (table === "tasks" && (!payload || !("assigned_to" in payload) || !payload.assigned_to)) return;
    if (table === "chat_messages" && method !== "POST") return;
    let returned = null;
    try { returned = await response.json(); } catch {}
    const row = Array.isArray(returned) ? returned[0] : returned;
    let id = row?.id || payload?.id || null;
    if (!id && method === "PATCH") id = url.searchParams.get("id")?.replace(/^eq\./, "") || null;
    if (!id) return;
    const sessionResult = await supabase.auth.getSession();
    if (!sessionResult.data?.session) return;
    const action = table === "tasks" ? "task_event" : "chat_event";
    const args = table === "tasks" ? { action, task_id: id } : { action, message_id: id };
    const { error } = await supabase.functions.invoke("bizfox-push", { body: args });
    if (error) console.warn("Biz FOX push notification could not be sent", error.message);
  } catch (error) {
    console.warn("Biz FOX push notification dispatch skipped", error);
  }
}

async function syncBizFoxPushDevice() {
  try {
    const token = window.BizFoxAndroid?.getPushToken?.();
    if (!token || token.length < 40) return;
    const { data: sessionData } = await supabase.auth.getSession();
    const session = sessionData?.session;
    if (!session?.user) return;
    const { data: membership, error: membershipError } = await supabase
      .from("organization_members")
      .select("organization_id")
      .eq("user_id", session.user.id)
      .eq("status", "active")
      .limit(1)
      .maybeSingle();
    let organizationId = membership?.organization_id || null;
    if (!organizationId && !membershipError) {
      const { data: customer } = await supabase.from("customers")
        .select("organization_id")
        .eq("user_id", session.user.id)
        .limit(1)
        .maybeSingle();
      organizationId = customer?.organization_id || null;
    }
    if (!organizationId) return;
    const { error } = await supabase.functions.invoke("bizfox-push", {
      body: {
        action: "register",
        token,
        organization_id: organizationId,
        device_label: "Biz FOX Android"
      }
    });
    if (error) console.warn("Biz FOX device registration failed", error.message);
  } catch (error) {
    console.warn("Biz FOX device registration skipped", error);
  }
}
window.BizFoxPushSync = syncBizFoxPushDevice;
supabase.auth.onAuthStateChange(() => {
  window.setTimeout(() => { void syncBizFoxPushDevice(); }, 250);
});
window.addEventListener("load", () => { void syncBizFoxPushDevice(); });
