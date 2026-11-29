import { supabase } from "./supabase.js";

export function initNotificationCenter({user, organizationId, mount}) {
  if (!user?.id || !organizationId || !mount || mount.dataset.notificationReady) return;
  mount.dataset.notificationReady = "1";
  const trigger = document.createElement("button");
  trigger.type = "button";
  trigger.className = "notification-center-trigger";
  trigger.setAttribute("aria-label", "Open notification centre");
  trigger.innerHTML = '<span class="notification-trigger-label">Notifications</span><span class="notification-count" hidden>0</span>';
  const panel = document.createElement("section");
  panel.className = "notification-center-panel";
  panel.hidden = true;
  panel.innerHTML = '<div class="notification-center-head"><div><strong>Notification centre</strong><small>Updates about tasks, reports and approvals</small></div><button type="button" class="notification-mark-all">Mark all as read</button></div><div class="notification-filter-row"><button type="button" class="notification-filter active" data-filter="all">All</button><button type="button" class="notification-filter" data-filter="unread">Unread</button></div><div class="notification-center-list" aria-live="polite"><p class="notification-empty">Loading updates…</p></div><div class="notification-center-foot">Showing your latest 50 updates</div>';
  mount.append(trigger, panel);
  const list = panel.querySelector(".notification-center-list");
  const count = trigger.querySelector(".notification-count");
  let rows = [];
  let filter = "all";
  const escape = value => String(value ?? "").replace(/[&<>"']/g, c => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));
  const category = type => {
    const value = String(type || "").toLowerCase();
    if (value.includes("task")) return "Task";
    if (value.includes("report")) return "Report";
    if (value.includes("approv")) return "Approval";
    if (value.includes("message") || value.includes("chat")) return "Message";
    if (value.includes("customer")) return "Customer";
    return "Update";
  };
  function render() {
    const unread = rows.filter(row => !row.read_at).length;
    count.textContent = unread > 99 ? "99+" : String(unread);
    count.hidden = unread === 0;
    const visible = filter === "unread" ? rows.filter(row => !row.read_at) : rows;
    panel.querySelectorAll(".notification-filter").forEach(button => button.classList.toggle("active", button.dataset.filter === filter));
    list.innerHTML = visible.length ? visible.map(row => {
      const date = new Date(row.created_at);
      const when = Number.isNaN(date.getTime()) ? "" : date.toLocaleString([], {dateStyle:"medium",timeStyle:"short"});
      return '<button type="button" class="notification-row '+(!row.read_at?'unread':'')+'" data-notification-id="'+escape(row.id)+'"><span class="notification-row-top"><span class="notification-category">'+escape(category(row.type))+'</span><time>'+escape(when)+'</time></span><strong class="notification-row-title">'+escape(row.title)+'</strong><span class="notification-row-body">'+escape(row.body)+'</span><span class="notification-row-state">'+(row.read_at?'Read':'New update')+'</span></button>';
    }).join("") : '<p class="notification-empty">'+(filter === "unread" ? "You have no unread updates." : "No updates yet. New task and workflow activity will appear here.")+'</p>';
  }
  async function load() {
    const {data,error} = await supabase.from("notifications").select("id,title,body,type,target_page,target_id,read_at,created_at").eq("organization_id",organizationId).eq("recipient_id",user.id).order("created_at",{ascending:false}).limit(50);
    if (error) { list.innerHTML = '<p class="notification-empty">Updates could not be loaded. Please try again.</p>'; return; }
    rows = data || []; render();
  }
  trigger.addEventListener("click", async () => { panel.hidden = !panel.hidden; if (!panel.hidden) await load(); });
  panel.querySelectorAll(".notification-filter").forEach(button => button.addEventListener("click", () => { filter = button.dataset.filter; render(); }));
  panel.querySelector(".notification-mark-all").addEventListener("click", async () => {
    const ids = rows.filter(row => !row.read_at).map(row => row.id);
    if (!ids.length) return;
    const {error} = await supabase.from("notifications").update({read_at:new Date().toISOString()}).in("id",ids).eq("recipient_id",user.id);
    if (!error) { rows = rows.map(row => row.read_at ? row : {...row,read_at:new Date().toISOString()}); render(); }
  });
  list.addEventListener("click", async event => {
    const item = event.target.closest("[data-notification-id]"); if (!item) return;
    const row = rows.find(value => value.id === item.dataset.notificationId); if (!row) return;
    if (!row.read_at) {
      const readAt = new Date().toISOString();
      await supabase.from("notifications").update({read_at:readAt}).eq("id",row.id).eq("recipient_id",user.id);
      row.read_at = readAt;
    }
    panel.hidden = true; render();
    if (row.target_page && typeof window.bizFoxOpenNotificationTarget === "function") window.bizFoxOpenNotificationTarget(row.target_page,row.target_id);
  });
  document.addEventListener("click", event => { if (!panel.contains(event.target) && !trigger.contains(event.target)) panel.hidden = true; });
  const channel = supabase.channel("bizfox-notifications-"+user.id).on("postgres_changes",{event:"INSERT",schema:"public",table:"notifications",filter:"recipient_id=eq."+user.id},payload=>{
    const row=payload.new; if (row.organization_id!==organizationId) return;
    rows=[row,...rows.filter(existing=>existing.id!==row.id)].slice(0,50); render();
  }).subscribe();
  load();
  window.addEventListener("beforeunload",()=>{supabase.removeChannel(channel);},{once:true});
}
