import { supabase } from "./supabase.js";
const $ = id => document.getElementById(id);
const esc = value => String(value ?? "").replace(/[&<>"']/g, c => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));
let customer, sites = [];
const tab = document.createElement("button");
tab.className = "nav-item";
tab.type = "button";
tab.dataset.customerTab = "complaints";
tab.innerHTML = "⚑ <span>My complaints</span>";
const nav = document.querySelector("#customerSidebar nav");
if (nav) {
  const accountLabel = Array.from(nav.querySelectorAll(".nav-label")).find(x => x.textContent.trim() === "ACCOUNT");
  nav.insertBefore(tab, accountLabel || null);
}
const originalTabHandler = () => render();
tab.addEventListener("click", () => {
  document.querySelectorAll("[data-customer-tab]").forEach(x => x.classList.toggle("active", x === tab));
  $("customerSidebar")?.classList.remove("open");
  $("customerPageTitle").textContent = "My complaints";
  void render();
});
async function loadContext() {
  const { data: { session } } = await supabase.auth.getSession();
  if (!session) return;
  const { data } = await supabase.from("customers").select("id,organization_id,customer_name,phone").eq("user_id", session.user.id).maybeSingle();
  if (data) customer = data;
}
function formMarkup() {
  return `<form id="customerComplaintForm" class="record-form">
    <h3>Submit a complaint</h3>
    <div class="form-grid">
      <label>Category<select name="category" required><option>General service</option><option>Installation</option><option>Repair / maintenance</option><option>Software / application</option><option>Billing / payment</option><option>Other</option></select></label>
      <label>Related work site<select name="site_id"><option value="">Not site-specific</option>${sites.map(s=>'<option value="'+esc(s.id)+'">'+esc(s.site_name)+'</option>').join("")}</select></label>
      <label class="wide-field">Subject<input name="subject" required minlength="3" maxlength="180" placeholder="Briefly describe the issue"></label>
      <label class="wide-field">Description<textarea name="description" required minlength="10" rows="4" placeholder="Explain the issue and when it occurred"></textarea></label>
      <div class="wide-field"><b>Photos (optional)</b><div class="record-form-actions"><label class="secondary-button">Take photo<input name="photos" type="file" accept="image/*" capture="environment" hidden multiple></label><label class="secondary-button">Choose from gallery<input name="photos" type="file" accept="image/*" hidden multiple></label></div><small>Attach up to 5 images, maximum 10 MB each.</small></div>
    </div>
    <div class="record-form-actions"><button class="primary-button" type="submit">Submit complaint</button></div>
    <p class="form-message" id="customerComplaintMessage" role="status"></p>
  </form>`;
}
async function render() {
  if (!customer) await loadContext();
  if (!customer) return;
  const [siteResult, complaintResult] = await Promise.all([
    supabase.from("customer_sites").select("id,site_name").eq("customer_id", customer.id).order("site_name"),
    supabase.from("grievances").select("id,tracking_number,category,subject,description,status,priority,created_at,updated_at,resolution_notes,completion_report,photo_paths").eq("customer_id", customer.id).eq("organization_id", customer.organization_id).order("created_at", {ascending:false})
  ]);
  if (siteResult.error || complaintResult.error) {
    $("customerContent").innerHTML = '<section class="dashboard-panel"><h2>My complaints</h2><p class="staff-empty">'+esc(siteResult.error?.message || complaintResult.error?.message)+'</p></section>';
    return;
  }
  sites = siteResult.data || [];
  const rows = complaintResult.data || [];
  $("customerContent").innerHTML = '<section class="dashboard-panel"><div class="panel-heading"><div><h2>My complaints</h2><p>Submit an issue and follow its progress.</p></div><button class="secondary-button" id="refreshCustomerComplaints" type="button">Refresh</button></div>'+formMarkup()+
    (rows.length ? rows.map(r=>'<article class="staff-report-card"><div class="staff-task-top"><div><span class="staff-chip">'+esc(r.status.replaceAll("_"," "))+'</span> <span class="staff-chip">'+esc(r.priority)+' priority</span><small> · '+esc(new Date(r.created_at).toLocaleString())+'</small><h3>'+esc(r.subject)+'</h3><p>'+esc(r.category)+' · Tracking: <b>'+esc(r.tracking_number)+'</b></p><p>'+esc(r.description)+'</p>'+((r.status==="resolved"||r.status==="closed")&&r.completion_report?'<p><b>Work completion report:</b> '+esc(r.completion_report)+'</p>':(r.status==="resolved"||r.status==="closed")&&r.resolution_notes?'<p><b>Resolution:</b> '+esc(r.resolution_notes)+'</p>':'')+'</div></div></article>').join("") : '<p class="staff-empty">No complaints have been submitted yet.</p>')+'</section>';
  $("refreshCustomerComplaints").addEventListener("click", render);
  $("customerComplaintForm").addEventListener("submit", submitComplaint);
}
async function submitComplaint(event) {
  event.preventDefault();
  const form = event.currentTarget, button = form.querySelector('[type="submit"]'), message = $("customerComplaintMessage"), fd = new FormData(form);
  const files = Array.from(fd.getAll("photos")).filter(f => f instanceof File && f.size);
  if (files.length > 5 || files.some(f => !f.type.startsWith("image/") || f.size > 10 * 1024 * 1024)) {
    message.textContent = "Choose up to 5 images, each no larger than 10 MB."; return;
  }
  button.disabled = true; button.textContent = "Submitting…"; message.textContent = "Saving your complaint…";
  const tracking = "BFX-" + new Date().toISOString().slice(0,10).replaceAll("-","") + "-" + crypto.randomUUID().slice(0,8).toUpperCase();
  const { data: userData } = await supabase.auth.getUser();
  const record = { organization_id: customer.organization_id, customer_id: customer.id, tracking_number: tracking,
    applicant_name: customer.customer_name, contact: customer.phone || null, category: String(fd.get("category")),
    subject: String(fd.get("subject")).trim(), description: String(fd.get("description")).trim(),
    site_id: String(fd.get("site_id") || "") || null, status: "received", priority: "normal", photo_paths: [], source: "customer_portal" };
  try {
    const created = await supabase.from("grievances").insert(record).select("id").single();
    if (created.error) throw created.error;
    const paths = [];
    for (let i=0; i<files.length; i++) {
      const f=files[i], path=customer.organization_id+"/"+userData.user.id+"/"+created.data.id+"/"+crypto.randomUUID()+"-"+f.name.replace(/[^a-zA-Z0-9._-]/g,"_").slice(-70);
      const upload=await supabase.storage.from("customer-complaints").upload(path,f,{contentType:f.type,upsert:false});
      if(upload.error) throw upload.error;
      paths.push(path);
    }
    if(paths.length) {
      const linked=await supabase.from("grievances").update({photo_paths:paths}).eq("id",created.data.id).eq("customer_id",customer.id);
      if(linked.error) throw linked.error;
    }
    message.textContent = "Complaint submitted. Tracking number: "+tracking;
    message.style.color="#21734a";
    form.reset();
    await render();
  } catch(error) {
    message.textContent = "Complaint could not be fully submitted: "+(error.message || "Unknown error");
    message.style.color="#b34a38";
    button.disabled=false; button.textContent="Retry submission";
  }
}
void loadContext();
