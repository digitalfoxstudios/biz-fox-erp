import { supabase } from "./supabase.js";
const nav=document.getElementById("navigation"),content=document.getElementById("pageContent");
if(nav&&content){
 const button=document.createElement("button");button.type="button";button.className="nav-item";button.innerHTML="⚑ <span>Customer complaints</span>";nav.insertBefore(button,nav.querySelector('[data-page="reports"]')||null);
 let organizationId=null,currentUser=null,employees=[];
 const esc=v=>String(v??"").replace(/[&<>"']/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));
 const statuses=["received","under_review","assigned","in_progress","awaiting_review","resolved","closed"];
 const tracking=()=>"CMP-"+new Date().toISOString().slice(0,10).replaceAll("-","")+"-"+Math.random().toString(36).slice(2,7).toUpperCase();
 async function initialize(){
  const {data:{session}}=await supabase.auth.getSession();if(!session)return;currentUser=session.user;
  const {data:members}=await supabase.from("organization_members").select("organization_id,role,status").eq("user_id",currentUser.id).eq("status","active");
  const member=(members||[]).find(m=>["owner","admin","manager"].includes(m.role));if(!member){button.hidden=true;return;}organizationId=member.organization_id;
  const {data:staff}=await supabase.from("employees").select("id,user_id,full_name,employee_code,designation").eq("organization_id",organizationId).eq("employment_status","active").order("full_name");employees=(staff||[]).filter(e=>e.user_id);
 }
 async function render(){
  if(!organizationId)await initialize();if(!organizationId)return;
  document.querySelectorAll("[data-page]").forEach(x=>x.classList.remove("active"));button.classList.add("active");document.getElementById("pageTitle").textContent="Customer complaints";
  content.innerHTML='<div class="dashboard-panel"><h2>Customer complaints</h2><p>Loading complaints…</p></div>';
  const {data:rows,error}=await supabase.from("grievances").select("id,tracking_number,applicant_name,contact,category,subject,description,status,assigned_to,priority,photo_paths,resolution_notes,created_at,customer_id,source,created_by,completion_report,completion_photo_paths").eq("organization_id",organizationId).order("created_at",{ascending:false});
  if(error){content.innerHTML='<div class="dashboard-panel"><h2>Customer complaints</h2><p>'+esc(error.message)+'</p></div>';return;}
  const cards=await Promise.all((rows||[]).map(async r=>{
   const links=await Promise.all((r.photo_paths||[]).map(async p=>{const {data}=await supabase.storage.from("customer-complaints").createSignedUrl(p,3600);return data?.signedUrl||null;}));
   return '<article class="dashboard-panel" style="margin-bottom:16px"><div class="panel-heading"><div><span class="staff-chip">'+esc(r.tracking_number)+'</span> <span class="staff-chip">'+(r.source==="admin_phone"?"Admin registered":"Customer portal")+'</span><h3>'+esc(r.subject)+'</h3><p>'+esc(r.applicant_name)+' · '+esc(r.contact||"No contact")+' · '+esc(new Date(r.created_at).toLocaleString())+'</p></div><span class="staff-chip">'+esc(r.status.replaceAll("_"," "))+'</span></div><p><b>Category:</b> '+esc(r.category)+'</p><p>'+esc(r.description)+'</p>'+(r.completion_report?'<div class="staff-report-card"><b>Employee completion report</b><p>'+esc(r.completion_report)+'</p></div>':'')+(links.some(Boolean)?'<div class="staff-saved-photos">'+links.filter(Boolean).map(url=>'<a href="'+esc(url)+'" target="_blank" rel="noopener"><img src="'+esc(url)+'" alt="Complaint photo"></a>').join("")+'</div>':'')+
   '<form data-complaint-id="'+r.id+'" class="record-form"><div class="form-grid"><label>Priority<select name="priority">'+["low","normal","high","urgent"].map(x=>'<option value="'+x+'" '+(r.priority===x?"selected":"")+'>'+x.toUpperCase()+'</option>').join("")+'</select></label><label>Assign employee<select name="assigned_to"><option value="">Unassigned</option>'+employees.map(e=>'<option value="'+esc(e.user_id)+'" '+(r.assigned_to===e.user_id?"selected":"")+'>'+esc(e.full_name)+' · '+esc(e.employee_code||"")+'</option>').join("")+'</select></label><label>Status<select name="status">'+statuses.map(x=>'<option value="'+x+'" '+(r.status===x?"selected":"")+'>'+x.replaceAll("_"," ")+'</option>').join("")+'</select></label><label class="wide-field">Resolution / admin review<textarea name="resolution_notes" rows="3">'+esc(r.resolution_notes||"")+'</textarea></label></div><div class="record-form-actions"><button class="primary-button" type="submit" data-action="assign">Assign to employee</button><button class="secondary-button" type="submit" data-action="save">Save / review</button></div><p class="form-message" role="status"></p></form></article>';
  }));
  content.innerHTML='<section><div class="panel-heading"><div><h2>Complaint dashboard</h2><p>'+(rows||[]).length+' complaint(s). Customer complaints and phone complaints are managed together.</p></div><button id="refreshComplaints" class="secondary-button" type="button">Refresh</button></div><article class="dashboard-panel" style="margin-bottom:18px"><h3>Register a phone complaint</h3><p>Use this when a customer reports an issue by phone or in person.</p><form id="adminComplaintForm" class="record-form"><div class="form-grid"><label>Customer / applicant name<input name="applicant_name" required></label><label>Contact number<input name="contact" type="tel"></label><label>Category<input name="category" value="General service" required></label><label>Subject<input name="subject" required></label><label class="wide-field">Complaint details<textarea name="description" rows="3" required></textarea></label></div><button class="primary-button" type="submit">Register complaint</button><p class="form-message" role="status"></p></form></article>'+(cards.join("")||'<div class="dashboard-panel">No complaints received yet.</div>')+'</section>';
  content.querySelector("#refreshComplaints").addEventListener("click",render);
  content.querySelector("#adminComplaintForm").addEventListener("submit",async e=>{
   e.preventDefault();const form=e.currentTarget,msg=form.querySelector(".form-message"),btn=form.querySelector('button[type="submit"]'),fd=new FormData(form);btn.disabled=true;btn.textContent="Registering…";
   const payload={organization_id:organizationId,tracking_number:tracking(),applicant_name:String(fd.get("applicant_name")).trim(),contact:String(fd.get("contact")||"").trim()||null,category:String(fd.get("category")).trim(),subject:String(fd.get("subject")).trim(),description:String(fd.get("description")).trim(),status:"received",assigned_to:null,priority:"normal",photo_paths:[],source:"admin_phone",created_by:currentUser.id};
   const {error:insertError}=await supabase.from("grievances").insert(payload);
   if(insertError){msg.textContent="Could not register complaint: "+insertError.message;btn.disabled=false;btn.textContent="Register complaint";return;}
   await render();
  });
  content.querySelectorAll("form[data-complaint-id]").forEach(form=>form.addEventListener("submit",async e=>{
   e.preventDefault();const btn=e.submitter||form.querySelector('[type="submit"]'),msg=form.querySelector(".form-message"),fd=new FormData(form),assignee=String(fd.get("assigned_to")||""),action=btn.dataset.action;
   if(action==="assign"&&!assignee){msg.textContent="Select an employee with an active login.";msg.style.color="#b34a38";return;}
   form.querySelectorAll("button").forEach(b=>b.disabled=true);btn.textContent=action==="assign"?"Assigning…":"Saving…";
   const row=rows.find(x=>x.id===form.dataset.complaintId);if(!row)return;
   const nextStatus=action==="assign"?"assigned":String(fd.get("status"));
   if(action==="assign"){
    const {data:existing}=await supabase.from("tasks").select("id").eq("organization_id",organizationId).eq("grievance_id",row.id).maybeSingle();
    const taskPayload={organization_id:organizationId,title:"Complaint "+row.tracking_number+": "+row.subject,description:row.description,priority:String(fd.get("priority")),status:"pending",assigned_to:assignee,created_by:currentUser.id,customer_id:row.customer_id||null,grievance_id:row.id};
    const taskResult=existing?.id?await supabase.from("tasks").update({...taskPayload,created_by:undefined}).eq("id",existing.id).eq("organization_id",organizationId):await supabase.from("tasks").insert(taskPayload);
    if(taskResult.error){msg.textContent="Could not create employee assignment: "+taskResult.error.message;form.querySelectorAll("button").forEach(b=>b.disabled=false);btn.textContent="Assign to employee";return;}
   }
   const update={priority:String(fd.get("priority")),assigned_to:action==="assign"?assignee:(row.assigned_to||null),status:nextStatus,resolution_notes:String(fd.get("resolution_notes")||"").trim()||null,updated_at:new Date().toISOString(),resolved_at:["resolved","closed"].includes(nextStatus)?new Date().toISOString():null};
   const {error:saveError}=await supabase.from("grievances").update(update).eq("id",row.id).eq("organization_id",organizationId);
   if(saveError){msg.textContent="Complaint update failed: "+saveError.message;form.querySelectorAll("button").forEach(b=>b.disabled=false);btn.textContent="Assign to employee";return;}
   await render();
  }));
 }
 button.addEventListener("click",render);void initialize();
}
