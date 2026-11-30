import { supabase } from "./supabase.js";
const nav = document.getElementById("navigation");
const content = document.getElementById("pageContent");
if (nav && content) {
  const button = document.createElement("button");
  button.type = "button";
  button.className = "nav-item";
  button.innerHTML = "⚑ <span>Customer complaints</span>";
  nav.insertBefore(button, nav.querySelector('[data-page="reports"]') || null);
  let organizationId = null;
  let employees = [];
  const esc = v => String(v ?? "").replace(/[&<>"']/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));
  const statuses = ["received","under_review","assigned","in_progress","resolved","closed"];
  async function initialize() {
    const {data:{session}} = await supabase.auth.getSession();
    if (!session) return;
    const {data:members} = await supabase.from("organization_members").select("organization_id,role,status").eq("user_id",session.user.id).eq("status","active");
    const member = (members||[]).find(m=>["owner","admin","manager"].includes(m.role));
    if (!member) { button.hidden=true; return; }
    organizationId=member.organization_id;
    const {data:staff} = await supabase.from("employees").select("id,user_id,full_name,employee_code,designation").eq("organization_id",organizationId).eq("employment_status","active").order("full_name");
    employees=(staff||[]).filter(e=>e.user_id);
  }
  async function render() {
    if (!organizationId) await initialize();
    if (!organizationId) return;
    document.querySelectorAll("[data-page]").forEach(x=>x.classList.remove("active"));
    button.classList.add("active");
    document.getElementById("pageTitle").textContent="Customer complaints";
    content.innerHTML='<div class="dashboard-panel"><h2>Customer complaints</h2><p>Loading complaints…</p></div>';
    const {data:rows,error}=await supabase.from("grievances").select("id,tracking_number,applicant_name,contact,category,subject,description,status,assigned_to,priority,photo_paths,resolution_notes,created_at,customer_id").eq("organization_id",organizationId).order("created_at",{ascending:false});
    if(error){content.innerHTML='<div class="dashboard-panel"><h2>Customer complaints</h2><p class="staff-empty">'+esc(error.message)+'</p></div>';return;}
    const cards=await Promise.all((rows||[]).map(async r=>{
      const links=await Promise.all((r.photo_paths||[]).map(async p=>{const {data}=await supabase.storage.from("customer-complaints").createSignedUrl(p,3600);return data?.signedUrl||null;}));
      return '<article class="dashboard-panel" style="margin-bottom:16px"><div class="panel-heading"><div><span class="staff-chip">'+esc(r.tracking_number)+'</span><h3>'+esc(r.subject)+'</h3><p>'+esc(r.applicant_name)+' · '+esc(r.contact||"No contact")+' · '+esc(new Date(r.created_at).toLocaleString())+'</p></div></div><p><b>Category:</b> '+esc(r.category)+'</p><p>'+esc(r.description)+'</p>'+(links.some(Boolean)?'<div class="staff-saved-photos">'+links.filter(Boolean).map(url=>'<a href="'+esc(url)+'" target="_blank" rel="noopener"><img src="'+esc(url)+'" alt="Customer complaint photo"></a>').join("")+'</div>':'')+
      '<form data-complaint-id="'+r.id+'" class="record-form"><div class="form-grid"><label>Priority<select name="priority"><option value="low" '+(r.priority==="low"?"selected":"")+'>Low</option><option value="normal" '+(r.priority==="normal"?"selected":"")+'>Normal</option><option value="high" '+(r.priority==="high"?"selected":"")+'>High</option><option value="urgent" '+(r.priority==="urgent"?"selected":"")+'>Urgent</option></select></label><label>Assign employee<select name="assigned_to"><option value="">Unassigned</option>'+employees.map(e=>'<option value="'+esc(e.user_id)+'" '+(r.assigned_to===e.user_id?"selected":"")+'>'+esc(e.full_name)+' · '+esc(e.employee_code||"")+'</option>').join("")+'</select></label><label>Status<select name="status">'+statuses.map(s=>'<option value="'+s+'" '+(r.status===s?"selected":"")+'>'+s.replaceAll("_"," ")+'</option>').join("")+'</select></label><label class="wide-field">Resolution / internal update<textarea name="resolution_notes" rows="2">'+esc(r.resolution_notes||"")+'</textarea></label></div><div class="record-form-actions"><button class="primary-button" type="submit" data-action="assign">Assign &amp; Take Action</button><button class="secondary-button" type="submit" data-action="save">Save complaint update</button></div><p class="form-message" role="status"></p></form></article>';
    }));
    content.innerHTML='<section><div class="panel-heading"><div><h2>Customer complaints</h2><p>'+(rows||[]).length+' complaint(s) · Assign, prioritize and update resolution status.</p></div><button id="refreshComplaints" class="secondary-button" type="button">Refresh</button></div>'+(cards.join("")||'<div class="dashboard-panel">No customer complaints received yet.</div>')+'</section>';
    content.querySelector("#refreshComplaints").addEventListener("click",render);
    content.querySelectorAll("form[data-complaint-id]").forEach(form=>form.addEventListener("submit",async e=>{
      e.preventDefault();const btn=e.submitter||form.querySelector('[type="submit"]'),msg=form.querySelector(".form-message"),fd=new FormData(form);
      const assignee=String(fd.get("assigned_to")||"");
      const action=btn.dataset.action||"save";
      if(action==="assign"&&!assignee){msg.textContent="Select an employee before assigning this complaint.";msg.style.color="#b34a38";return;}
      const allButtons=Array.from(form.querySelectorAll('[type="submit"]'));
      allButtons.forEach(b=>{b.disabled=true;});
      btn.textContent=action==="assign"?"Assigning…":"Saving…";
      const status=action==="assign"?"assigned":String(fd.get("status"));
      const update={priority:String(fd.get("priority")),assigned_to:assignee||null,status,resolution_notes:String(fd.get("resolution_notes")||"").trim()||null,updated_at:new Date().toISOString()};
      if(status==="resolved"||status==="closed")update.resolved_at=new Date().toISOString();
      else update.resolved_at=null;
      const {error:saveError}=await supabase.from("grievances").update(update).eq("id",form.dataset.complaintId).eq("organization_id",organizationId);
      if(saveError){msg.textContent="Update failed: "+saveError.message;btn.disabled=false;btn.textContent="Save complaint update";return;}
      msg.textContent="Complaint updated.";msg.style.color="#21734a";await render();
    }));
  }
  button.addEventListener("click",render);
  void initialize();
}
