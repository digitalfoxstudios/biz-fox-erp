package com.digitalfox.bizfoxerp

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.time.LocalDate
import java.util.concurrent.TimeUnit

data class NativeSession(val accessToken:String,val refreshToken:String,val userId:String,val email:String)

class NativeBizFoxApi(context:Context){
 private val prefs=context.getSharedPreferences("bizfox_native_auth",Context.MODE_PRIVATE)
 private val client=OkHttpClient.Builder().callTimeout(35,TimeUnit.SECONDS).build()
 private val base=BuildConfig.SUPABASE_URL
 private val key=BuildConfig.SUPABASE_KEY

 fun savedSession():NativeSession?{
  val token=prefs.getString("access",null)?:return null
  val id=prefs.getString("uid",null)?:return null
  return NativeSession(token,prefs.getString("refresh","")?: "",id,prefs.getString("email","")?: "")
 }
 fun clearSession(){prefs.edit().clear().apply()}

 suspend fun signIn(identity:String,password:String):NativeSession{
  val emails=if(identity.contains("@")) listOf(identity.lowercase()) else listOf(
   identity.lowercase()+"@customer.bizfox.invalid",
   identity.lowercase()+"@staff.bizfox.invalid",
   identity.lowercase()+"@owner.bizfox.invalid"
  )
  for(email in emails){
   try{
    val result=request("POST","/auth/v1/token?grant_type=password",JSONObject().put("email",email).put("password",password),null)
    val user=result.getJSONObject("user")
    val session=NativeSession(result.getString("access_token"),result.optString("refresh_token"),user.getString("id"),email)
    prefs.edit().putString("access",session.accessToken).putString("refresh",session.refreshToken).putString("uid",session.userId).putString("email",email).apply()
    return session
   }catch(_:Exception){}
  }
  throw IOException("Incorrect username or password. Check your login details and try again.")
 }

 suspend fun registerCompany(companyName:String,companySlug:String,adminName:String,username:String,password:String):JSONObject{
  val payload=JSONObject().put("company_name",companyName.trim()).put("company_slug",companySlug.trim().lowercase())
   .put("admin_name",adminName.trim()).put("username",username.trim().lowercase()).put("password",password)
  return request("POST","/functions/v1/company-register",payload,null)
 }

 suspend fun resolveRole(s:NativeSession):Pair<String,String>{
  val user=request("GET","/auth/v1/user",null,s.accessToken)
  val name=user.optJSONObject("user_metadata")?.optString("full_name").orEmpty().ifBlank{s.email.substringBefore("@")}
  val members=array("/rest/v1/organization_members?select=role,organization_id&user_id=eq.${s.userId}&status=eq.active",s.accessToken)
  val roles=(0 until members.length()).map{members.getJSONObject(it).optString("role")}
  if(roles.any{it in listOf("owner","admin","manager")})return "admin" to name
  if("staff" in roles)return "staff" to name
  val customers=array("/rest/v1/customers?select=id&user_id=eq.${s.userId}&status=eq.active&limit=1",s.accessToken)
  if(customers.length()>0)return "customer" to name
  val admins=array("/rest/v1/platform_super_admins?select=user_id&user_id=eq.${s.userId}&limit=1",s.accessToken)
  if(admins.length()>0)return "setup" to name
  throw IOException("This account is not linked to an active company workspace.")
 }

 suspend fun loadMyProfile(s:NativeSession):JSONObject{
  val user=request("GET","/auth/v1/user",null,s.accessToken)
  val metadata=user.optJSONObject("user_metadata")?:JSONObject()
  return JSONObject().put("id",s.userId).put("email",user.optString("email",s.email))
   .put("full_name",metadata.optString("full_name")).put("phone",metadata.optString("phone"))
   .put("avatar_path",metadata.optString("avatar_path"))
 }

 suspend fun updateMyProfile(fullName:String,phone:String,avatarPath:String?,s:NativeSession):JSONObject{
  require(fullName.trim().length>=2) { "Enter your full name." }
  val user=request("GET","/auth/v1/user",null,s.accessToken)
  val metadata=user.optJSONObject("user_metadata")?:JSONObject()
  metadata.put("full_name",fullName.trim()).put("phone",phone.trim())
  if(!avatarPath.isNullOrBlank())metadata.put("avatar_path",avatarPath)
  return request("PUT","/auth/v1/user",JSONObject().put("data",metadata),s.accessToken)
 }

 suspend fun organizationId(s:NativeSession):String{
  val members=array("/rest/v1/organization_members?select=organization_id&user_id=eq.${s.userId}&status=eq.active&limit=1",s.accessToken)
  if(members.length()>0)return members.getJSONObject(0).getString("organization_id")
  val customers=array("/rest/v1/customers?select=organization_id&user_id=eq.${s.userId}&status=eq.active&limit=1",s.accessToken)
  if(customers.length()>0)return customers.getJSONObject(0).getString("organization_id")
  throw IOException("No company workspace is linked to this account.")
 }

 suspend fun loadCompanyDocumentSettings(s:NativeSession):JSONObject?{
  val org=organizationId(s)
  val result=array("/rest/v1/company_document_settings?select=organization_id,settings&organization_id=eq.$org&limit=1",s.accessToken)
  return result.optJSONObject(0)
 }
 suspend fun saveCompanyDocumentSettings(settings:JSONObject,s:NativeSession){
  val org=organizationId(s)
  val payload=JSONObject().put("organization_id",org).put("settings",settings).put("updated_by",s.userId)
  val existing=array("/rest/v1/company_document_settings?select=organization_id&organization_id=eq.$org&limit=1",s.accessToken)
  if(existing.length()>0)requestArray("PATCH","/rest/v1/company_document_settings?organization_id=eq.$org",payload,s.accessToken)
  else insertRecord("company_document_settings",payload,s)
 }

 suspend fun employeeId(s:NativeSession):String{
  val rows=array("/rest/v1/employees?select=id&user_id=eq.${s.userId}&employment_status=eq.active&limit=1",s.accessToken)
  if(rows.length()==0)throw IOException("No active employee profile is linked to this login.")
  return rows.getJSONObject(0).getString("id")
 }

 suspend fun customerId(s:NativeSession):String?{
  val rows=array("/rest/v1/customers?select=id&user_id=eq.${s.userId}&status=eq.active&limit=1",s.accessToken)
  return if(rows.length()>0)rows.getJSONObject(0).optString("id").takeIf{it.isNotBlank()} else null
 }

 suspend fun loadMyCustomerProfile(s:NativeSession):JSONObject{
  val cid=customerId(s)?:throw IOException("Customer account is not linked to a profile.")
  val rows=array("/rest/v1/customers?select=*&id=eq.$cid&limit=1",s.accessToken)
  if(rows.length()==0)throw IOException("Customer profile was not found.")
  return rows.getJSONObject(0)
 }

 suspend fun saveMyCustomerProfile(payload:JSONObject,s:NativeSession):JSONObject{
  val cid=customerId(s)?:throw IOException("Customer account is not linked to a profile.")
  val saved=updateRecord("customers",cid,payload,s)
  if(saved.length()==0)throw IOException("Customer details were not saved.")
  return saved.getJSONObject(0)
 }

 suspend fun loadCustomerSites(s:NativeSession,role:String):List<JSONObject>{
  val org=organizationId(s)
  val cid=if(role=="customer")customerId(s) else null
  val filter=if(cid!=null)"&customer_id=eq.$cid" else ""
  val data=array("/rest/v1/customer_sites?select=*&organization_id=eq.$org$filter&status=eq.active&order=created_at.asc&limit=200",s.accessToken)
  return (0 until data.length()).map{data.getJSONObject(it)}
 }

 suspend fun createCustomerSite(customerId:String,siteName:String,address:String,contactPerson:String,phone:String,designation:String,latitude:Double?,longitude:Double?,notes:String,s:NativeSession):JSONObject{
  require(siteName.trim().length>=2){"Enter a site name."}
  require(address.trim().length>=5){"Enter the complete site address."}
  val org=organizationId(s)
  val ownCustomer=customerId(s)
  if(ownCustomer!=null&&ownCustomer!=customerId)throw IOException("You can only add sites to your own customer account.")
  val payload=JSONObject().put("organization_id",org).put("customer_id",customerId)
   .put("site_name",siteName.trim()).put("site_address",address.trim())
   .put("contact_person",contactPerson.trim().ifBlank{JSONObject.NULL})
   .put("contact_phone",phone.trim().ifBlank{JSONObject.NULL})
   .put("contact_designation",designation.trim().ifBlank{JSONObject.NULL})
   .put("latitude",latitude?:JSONObject.NULL).put("longitude",longitude?:JSONObject.NULL)
   .put("notes",notes.trim().ifBlank{JSONObject.NULL}).put("status","active")
   .put("created_by",s.userId)
  val inserted=insertRecord("customer_sites",payload,s)
  if(inserted.length()==0)throw IOException("Work site was not saved.")
  return inserted.getJSONObject(0)
 }

 suspend fun loadWorkspace(s:NativeSession,page:String,role:String):List<JSONObject>{
  val org=organizationId(s)
  val path=when(page){
   "Tasks & Work"->"/rest/v1/tasks?select=*&organization_id=eq.$org&order=created_at.desc&limit=100"
   "My Tasks"->"/rest/v1/tasks?select=*&organization_id=eq.$org&assigned_to=eq.${s.userId}&order=created_at.desc&limit=100"
   "Complaints"->"/rest/v1/grievances?select=*&organization_id=eq.$org"+(if(role=="staff")"&assigned_to=eq.${s.userId}" else "")+"&order=created_at.desc&limit=100"
   "My Complaints"->"/rest/v1/grievances?select=*&organization_id=eq.$org&customer_id=eq.${customerId(s)?: "00000000-0000-0000-0000-000000000000"}&order=created_at.desc&limit=100"
   "Employees"->"/rest/v1/employees?select=id,employee_code,full_name,designation,employment_status,user_id&organization_id=eq.$org&order=created_at.desc&limit=100"
   "Customers"->"/rest/v1/customers?select=*&organization_id=eq.$org&order=created_at.desc&limit=100"
   "Attendance"->"/rest/v1/attendance_records?select=*&organization_id=eq.$org"+(if(role=="staff")"&employee_id=eq.${employeeId(s)}" else "")+"&order=attendance_date.desc&limit=100"
   "Leave Requests"->"/rest/v1/leave_requests?select=*&organization_id=eq.$org"+(if(role=="staff")"&employee_id=eq.${employeeId(s)}" else "")+"&order=created_at.desc&limit=100"
   "Salary"->"/rest/v1/salary_payments?select=*&organization_id=eq.$org"+(if(role=="staff")"&employee_id=eq.${employeeId(s)}" else "")+"&order=salary_month.desc&limit=100"
   "Salary Payments"->"/rest/v1/salary_payments?select=*&organization_id=eq.$org&order=salary_month.desc&limit=200"
   "Salary Management"->"/rest/v1/employee_salary_profiles?select=*&organization_id=eq.$org&order=created_at.desc&limit=200"
   "Expenses"->"/rest/v1/task_expenses?select=*&organization_id=eq.$org"+(if(role=="staff")"&submitted_by=eq.${s.userId}" else "")+"&order=expense_date.desc&limit=200"
   "Expense Reports"->"/rest/v1/expense_reports?select=*&organization_id=eq.$org"+(if(role=="staff")"&employee_id=eq.${employeeId(s)}" else "")+"&order=created_at.desc&limit=100"
   "Quotations"->"/rest/v1/quotations?select=*&organization_id=eq.$org&order=created_at.desc&limit=100"
   "Invoices"->"/rest/v1/invoices?select=*&organization_id=eq.$org&order=created_at.desc&limit=100"
   "Company Profile"->"/rest/v1/organizations?select=*&id=eq.$org&limit=1"
   "AMC & Warranty"->"/rest/v1/service_contracts?select=*&organization_id=eq.$org&order=completion_date.asc&limit=200"
   "Service Visits"->"/rest/v1/service_visits?select=*&organization_id=eq.$org&order=due_date.asc&limit=200"
   "My Service Visits"->"/rest/v1/service_visits?select=*&organization_id=eq.$org&assigned_to=eq.${s.userId}&order=due_date.asc&limit=200"
   "Inventory"->"/rest/v1/stock_items?select=*&organization_id=eq.$org&order=item_name.asc&limit=500"
   "Equipment Register"->"/rest/v1/customer_equipment?select=*&organization_id=eq.$org&order=created_at.desc&limit=500"
   "My Reports"->"/rest/v1/task_reports?select=*&organization_id=eq.$org&submitted_by=eq.${s.userId}&order=created_at.desc&limit=100"
   "Reports"->"/rest/v1/task_reports?select=*&organization_id=eq.$org&order=created_at.desc&limit=200"
   "Documents"->"/rest/v1/media_files?select=id,bucket_id,object_path,original_name,mime_type,size_bytes,created_at,uploaded_by&organization_id=eq.$org&bucket_id=eq.office-documents&order=created_at.desc&limit=200"
   "Dashboard"->{
    val combined=JSONArray()
    suspend fun add(kind:String,url:String){
     var offset=0
     while(true){
      val pageUrl=if(url.contains("&limit=1000"))url.replace("&limit=1000","&limit=1000&offset=$offset") else url
      val data=array(pageUrl,s.accessToken)
      for(i in 0 until data.length()){data.getJSONObject(i).put("_kind",kind);combined.put(data.getJSONObject(i))}
      if(data.length()<1000||!url.contains("&limit=1000"))break
      offset+=1000
      if(offset>=100000)break
     }
    }
    if(role=="admin"){
     add("employee","/rest/v1/employees?select=id,employment_status&organization_id=eq.$org&employment_status=eq.active&limit=1000")
     add("customer","/rest/v1/customers?select=id,status&organization_id=eq.$org&status=eq.active&limit=1000")
     add("task","/rest/v1/tasks?select=id,title,status,created_at&organization_id=eq.$org&order=created_at.desc&limit=1000")
     add("complaint","/rest/v1/grievances?select=id,subject,status,created_at&organization_id=eq.$org&order=created_at.desc&limit=1000")
     add("attendance","/rest/v1/attendance_records?select=id,attendance_date,status&organization_id=eq.$org&attendance_date=eq.${LocalDate.now()}&limit=1000")
     add("invoice","/rest/v1/invoices?select=id,grand_total,amount_paid,payment_status,invoice_number,created_at&organization_id=eq.$org&order=created_at.desc&limit=1000")
     add("amc","/rest/v1/service_contracts?select=id,status,completion_date&organization_id=eq.$org&contract_type=eq.AMC&status=eq.active&limit=1000")
     add("service_visit","/rest/v1/service_visits?select=id,status,due_date&organization_id=eq.$org&status=in.(scheduled,assigned)&limit=1000")
     add("stock","/rest/v1/stock_items?select=id,quantity,reorder_level&organization_id=eq.$org&limit=1000")
     add("equipment","/rest/v1/customer_equipment?select=id,status&organization_id=eq.$org&status=eq.active&limit=1000")
    }else if(role=="staff"){
     add("task","/rest/v1/tasks?select=id,title,status,created_at&organization_id=eq.$org&assigned_to=eq.${s.userId}&order=created_at.desc&limit=1000")
     add("complaint","/rest/v1/grievances?select=id,subject,status,created_at&organization_id=eq.$org&assigned_to=eq.${s.userId}&order=created_at.desc&limit=1000")
     add("report","/rest/v1/task_reports?select=id,created_at&organization_id=eq.$org&submitted_by=eq.${s.userId}&order=created_at.desc&limit=1000")
    }else{
     val cid=customerId(s)?: "00000000-0000-0000-0000-000000000000"
     add("complaint","/rest/v1/grievances?select=id,subject,status,created_at&organization_id=eq.$org&customer_id=eq.$cid&order=created_at.desc&limit=1000")
     add("invoice","/rest/v1/invoices?select=id,grand_total,amount_paid,payment_status,invoice_number,created_at&organization_id=eq.$org&customer_id=eq.$cid&order=created_at.desc&limit=1000")
     add("quotation","/rest/v1/quotations?select=id,grand_total,status,quotation_number,created_at&organization_id=eq.$org&customer_id=eq.$cid&order=created_at.desc&limit=1000")
    }
    return (0 until combined.length()).map{combined.getJSONObject(it)}
   }
   else->if(role=="customer")"/rest/v1/grievances?select=*&organization_id=eq.$org&customer_id=eq.${customerId(s)?: "00000000-0000-0000-0000-000000000000"}&order=created_at.desc&limit=20" else "/rest/v1/tasks?select=*&organization_id=eq.$org&order=created_at.desc&limit=10"
  }
  val result=array(path,s.accessToken)
  val records=(0 until result.length()).map{result.getJSONObject(it)}
  if(page in listOf("Tasks & Work","My Tasks")&&records.isNotEmpty()){
   try{
    val ids=records.map{it.optString("id")}.filter{it.isNotBlank()}
    val checklistRows=array("/rest/v1/task_checklist_items?select=*&organization_id=eq.$org&task_id=in.(${ids.joinToString(",")})&order=sort_order.asc",s.accessToken)
    val grouped=HashMap<String,JSONArray>()
    for(i in 0 until checklistRows.length()){
     val item=checklistRows.getJSONObject(i);val taskId=item.optString("task_id")
     val list=grouped.getOrPut(taskId){JSONArray()};list.put(item)
    }
    for(record in records)record.put("_checklist",grouped[record.optString("id")]?:JSONArray())
   }catch(_:Exception){for(record in records)record.put("_checklist",JSONArray())}
  }
  if(page in listOf("Tasks & Work","My Tasks","Complaints","My Complaints")){
   try{
    val customerData=array("/rest/v1/customers?select=id,customer_name,customer_code,phone&organization_id=eq.$org&limit=1000",s.accessToken)
    val customerMap=HashMap<String,JSONObject>()
    for(i in 0 until customerData.length()){val x=customerData.getJSONObject(i);customerMap[x.optString("id")]=x}
    val siteData=array("/rest/v1/customer_sites?select=id,customer_id,site_name,site_address,contact_person,contact_phone,contact_designation,latitude,longitude&organization_id=eq.$org&limit=1000",s.accessToken)
    val siteMap=HashMap<String,JSONObject>()
    for(i in 0 until siteData.length()){val x=siteData.getJSONObject(i);siteMap[x.optString("id")]=x}
    val grievanceMap=HashMap<String,JSONObject>()
    if(page in listOf("Tasks & Work","My Tasks")){
     val grievanceData=array("/rest/v1/grievances?select=id,customer_id,site_id,applicant_name,contact&organization_id=eq.$org&limit=1000",s.accessToken)
     for(i in 0 until grievanceData.length()){val g=grievanceData.getJSONObject(i);grievanceMap[g.optString("id")]=g}
    }
    for(record in records){
     val linkedGrievance=grievanceMap[record.optString("grievance_id")]
     if(record.optString("customer_id").isBlank()&&linkedGrievance!=null)record.put("customer_id",linkedGrievance.optString("customer_id"))
     if(linkedGrievance!=null){
      record.put("_complaint_subject",linkedGrievance.optString("subject"))
      record.put("_complaint_applicant",linkedGrievance.optString("applicant_name"))
      if(record.optString("site_id").isBlank())record.put("site_id",linkedGrievance.optString("site_id"))
     }
     val customerId=record.optString("customer_id")
     val customer=customerMap[customerId]
     if(customer!=null){
      record.put("_customer_name",customer.optString("customer_name"))
      record.put("_customer_code",customer.optString("customer_code"))
      record.put("_customer_phone",customer.optString("phone"))
     }
     val siteId=record.optString("site_id")
     val site=siteMap[siteId]
     if(site!=null){
      record.put("_site_name",site.optString("site_name"))
      record.put("_site_address",site.optString("site_address"))
      record.put("_site_contact_name",site.optString("contact_person"))
      record.put("_site_contact_phone",site.optString("contact_phone"))
      record.put("_site_contact_designation",site.optString("contact_designation"))
      record.put("_site_latitude",site.optString("latitude"))
      record.put("_site_longitude",site.optString("longitude"))
     }
    }
   }catch(_:Exception){}
  }
  // Resolve foreign keys into human-readable labels for every workspace.
  // UUIDs remain internal for database operations and are never used as display fallbacks.
  try{
   val employeeRows=array("/rest/v1/employees?select=id,user_id,full_name,designation,employee_code&organization_id=eq.$org&limit=1000",s.accessToken)
   val employeeById=HashMap<String,String>()
   val employeeByUser=HashMap<String,String>()
   for(i in 0 until employeeRows.length()){
    val e=employeeRows.getJSONObject(i);val n=e.optString("full_name").ifBlank{"Employee"}
    employeeById[e.optString("id")]=n
    employeeByUser[e.optString("user_id")]=n
   }
   val customers=array("/rest/v1/customers?select=id,customer_name&organization_id=eq.$org&limit=1000",s.accessToken)
   val customerNames=HashMap<String,String>()
   for(i in 0 until customers.length()){val x=customers.getJSONObject(i);customerNames[x.optString("id")]=x.optString("customer_name")}
   val sites=array("/rest/v1/customer_sites?select=id,site_name,customer_id&organization_id=eq.$org&limit=1000",s.accessToken)
   val siteNames=HashMap<String,String>()
   for(i in 0 until sites.length()){val x=sites.getJSONObject(i);siteNames[x.optString("id")]=x.optString("site_name")}
   val tasks=array("/rest/v1/tasks?select=id,title,customer_id,site_id&organization_id=eq.$org&limit=1000",s.accessToken)
   val taskNames=HashMap<String,String>()
   val taskRows=HashMap<String,JSONObject>()
   for(i in 0 until tasks.length()){val x=tasks.getJSONObject(i);taskNames[x.optString("id")]=x.optString("title");taskRows[x.optString("id")]=x}
   val complaints=array("/rest/v1/grievances?select=id,subject,tracking_number,customer_id,site_id,applicant_name&organization_id=eq.$org&limit=1000",s.accessToken)
   val complaintNames=HashMap<String,String>()
   val complaintRows=HashMap<String,JSONObject>()
   for(i in 0 until complaints.length()){val x=complaints.getJSONObject(i);complaintNames[x.optString("id")]=x.optString("subject");complaintRows[x.optString("id")]=x}
   for(record in records){
    val employeeId=record.optString("employee_id")
    if(employeeId.isNotBlank())record.put("_employee_name",employeeById[employeeId]?:record.optString("employee_name").ifBlank{"Employee name unavailable"})
    val submitter=record.optString("submitted_by")
    if(submitter.isNotBlank())record.put("_submitted_by_name",employeeByUser[submitter]?:record.optString("employee_name").ifBlank{"Employee name unavailable"})
    val customerId=record.optString("customer_id")
    if(customerId.isNotBlank())record.put("_customer_name",customerNames[customerId]?:record.optString("_customer_name").ifBlank{"Customer name unavailable"})
    val siteId=record.optString("site_id")
    if(siteId.isNotBlank())record.put("_site_name",siteNames[siteId]?:record.optString("_site_name").ifBlank{"Worksite name unavailable"})
    val taskId=record.optString("task_id")
    val task=taskRows[taskId]
    if(taskId.isNotBlank()){
     record.put("_task_name",taskNames[taskId]?:record.optString("_task_name").ifBlank{"Task details unavailable"})
     if(record.optString("_customer_name").isBlank()&&task!=null)record.put("_customer_name",customerNames[task.optString("customer_id")]?:"Customer name unavailable")
     if(record.optString("_site_name").isBlank()&&task!=null)record.put("_site_name",siteNames[task.optString("site_id")]?:"")
    }
    val grievanceId=record.optString("grievance_id")
    val grievance=complaintRows[grievanceId]
    if(grievanceId.isNotBlank()){
     record.put("_complaint_name",complaintNames[grievanceId]?: "Complaint details unavailable")
     if(record.optString("_customer_name").isBlank()&&grievance!=null)record.put("_customer_name",customerNames[grievance.optString("customer_id")]?:grievance.optString("applicant_name"))
     if(record.optString("_site_name").isBlank()&&grievance!=null)record.put("_site_name",siteNames[grievance.optString("site_id")]?:"")
    }
    val assigned=record.optString("assigned_to")
    if(assigned.isNotBlank())record.put("_assigned_to_name",employeeByUser[assigned]?:"Employee name unavailable")
   }
  }catch(_:Exception){}
  // assigned_to stores the authenticated user's UUID, not an employee display name.
  // Resolve it through the organization-scoped employee directory for manager views.
  if(role=="admin" && page in listOf("Tasks & Work","Complaints")){
   try{
    val directory=array("/rest/v1/employees?select=user_id,full_name,employee_code&organization_id=eq.$org&limit=500",s.accessToken)
    val names=HashMap<String,String>()
    for(i in 0 until directory.length()){
     val employee=directory.getJSONObject(i)
     val userId=employee.optString("user_id")
     if(userId.isNotBlank()){
      val fullName=employee.optString("full_name").ifBlank{"Employee"}
      names[userId]=fullName
     }
    }
    for(record in records){
     val assignedId=record.optString("assigned_to")
     if(assignedId.isNotBlank())record.put("_assigned_to_name",names[assignedId]?: "Employee profile not found")
    }
   }catch(_:Exception){
    for(record in records)if(record.optString("assigned_to").isNotBlank())record.put("_assigned_to_name","Employee name unavailable")
   }
  }
  if(role=="admin" && page in listOf("Attendance","Leave Requests","Salary Management","Salary")){
   try{
    val directory=array("/rest/v1/employees?select=id,full_name,employee_code&organization_id=eq.$org&limit=500",s.accessToken)
    val names=HashMap<String,String>()
    for(i in 0 until directory.length()){
     val employee=directory.getJSONObject(i);val id=employee.optString("id")
     if(id.isNotBlank()){val n=employee.optString("full_name").ifBlank{"Employee"};val code=employee.optString("employee_code");names[id]=if(code.isBlank())n else "$n ($code)"}
    }
    for(record in records){val id=record.optString("employee_id");if(id.isNotBlank())record.put("_employee_name",names[id]?: "Employee profile not found")}
   }catch(_:Exception){}
  }
  return records
 }

 suspend fun loadChatConversations(s:NativeSession):List<JSONObject>{
  val org=organizationId(s)
  val data=array("/rest/v1/chat_conversations?select=*&organization_id=eq.$org&status=eq.open&order=last_message_at.desc&limit=100",s.accessToken)
  return (0 until data.length()).map{data.getJSONObject(it)}
 }

 suspend fun countUnreadChatMessages(s:NativeSession):Int{
  val org=organizationId(s)
  val data=array("/rest/v1/chat_messages?select=id&organization_id=eq.$org&sender_id=neq.${s.userId}&read_at=is.null&limit=1000",s.accessToken)
  return data.length()
 }

 suspend fun loadChatMessages(conversationId:String,s:NativeSession):List<JSONObject>{
  val data=array("/rest/v1/chat_messages?select=*&conversation_id=eq.$conversationId&order=created_at.asc&limit=300",s.accessToken)
  val messages=(0 until data.length()).map{data.getJSONObject(it)}
  for(message in messages){
   if(message.optString("sender_id")!=s.userId&&message.isNull("read_at")){
    try{updateRecord("chat_messages",message.getString("id"),JSONObject().put("read_at",java.time.Instant.now().toString()),s)}catch(_:Exception){}
   }
  }
  return messages
 }

 suspend fun sendChatMessage(conversationId:String,body:String,s:NativeSession,attachmentPath:String?=null,attachmentName:String?=null,attachmentType:String?=null,attachmentSize:Long?=null):JSONObject{
  require((body.isNotBlank()||!attachmentPath.isNullOrBlank())&&body.length<=10000){"Enter a message or attach a file."}
  val payload=JSONObject().put("conversation_id",conversationId).put("organization_id",organizationId(s))
   .put("sender_id",s.userId).put("body",body.trim())
  if(!attachmentPath.isNullOrBlank())payload.put("attachment_path",attachmentPath)
  if(!attachmentName.isNullOrBlank())payload.put("attachment_name",attachmentName)
  if(!attachmentType.isNullOrBlank())payload.put("attachment_type",attachmentType)
  if(attachmentSize!=null)payload.put("attachment_size",attachmentSize)
  val inserted=insertRecord("chat_messages",payload,s)
  if(inserted.length()==0)throw IOException("Message was not returned by the server.")
  return inserted.getJSONObject(0)
 }

 suspend fun createChatConversation(type:String,customerId:String?,employeeUserId:String?,subject:String,s:NativeSession):JSONObject{
  require(type in setOf("admin_employee","admin_customer","employee_customer")){"Unsupported conversation type."}
  val payload=JSONObject().put("organization_id",organizationId(s)).put("conversation_type",type)
   .put("created_by",s.userId).put("subject",subject.trim().ifBlank{"General conversation"})
  if(!customerId.isNullOrBlank())payload.put("customer_id",customerId)
  if(!employeeUserId.isNullOrBlank())payload.put("employee_user_id",employeeUserId)
  val inserted=insertRecord("chat_conversations",payload,s)
  if(inserted.length()==0)throw IOException("Conversation could not be created.")
  return inserted.getJSONObject(0)
 }

 suspend fun invokeFunction(name:String,payload:JSONObject,s:NativeSession):JSONObject{
  return request("POST","/functions/v1/$name",payload,s.accessToken)
 }

 suspend fun recordInvoicePayment(invoiceId:String,amount:String,paymentDate:String,paymentMethod:String,reference:String,s:NativeSession):JSONObject{
  val payload=JSONObject().put("p_invoice_id",invoiceId).put("p_amount",amount).put("p_payment_date",paymentDate).put("p_payment_method",paymentMethod).put("p_reference",reference.ifBlank{JSONObject.NULL})
  return request("POST","/rest/v1/rpc/record_invoice_payment",payload,s.accessToken)
 }

 suspend fun createEmployee(fullName:String,designation:String,username:String,password:String,s:NativeSession):JSONObject{
  require(fullName.trim().length>=2){"Enter the employee name."}
  require(username.trim().isNotBlank()&&password.length>=10){"Employee username and password are required. Password must be at least 10 characters."}
  val org=organizationId(s)
  val payload=JSONObject().put("organization_id",org).put("full_name",fullName.trim())
   .put("designation",designation.trim().ifBlank{JSONObject.NULL}).put("employment_status","active").put("created_by",s.userId)
  val inserted=insertRecord("employees",payload,s)
  if(inserted.length()==0)throw IOException("Employee record was not returned by the database.")
  val employee=inserted.getJSONObject(0)
  invokeFunction("admin-create-staff",JSONObject().put("organization_id",org).put("employee_id",employee.getString("id")).put("username",username.trim().lowercase()).put("password",password),s)
  return employee
 }

 suspend fun createCustomer(customerName:String,phone:String,contactPerson:String,email:String,gstin:String,flatNumber:String,buildingName:String,street:String,area:String,landmark:String,city:String,state:String,pincode:String,country:String,shippingAddress:String,latitude:Double?,longitude:Double?,username:String,password:String,role:String,s:NativeSession):JSONObject{
  require(customerName.trim().length>=2){"Enter the customer name."}
  require(username.trim().isNotBlank()&&password.length>=10){"Customer username and password are required. Password must be at least 10 characters."}
  val org=organizationId(s)
  val address=listOf(flatNumber,buildingName,street,area,landmark,city,state,pincode,country).map{it.trim()}.filter{it.isNotBlank()}.joinToString(", ")
  val payload=JSONObject().put("organization_id",org).put("customer_name",customerName.trim())
   .put("phone",phone.trim()).put("contact_person",contactPerson.trim()).put("email",email.trim()).put("gstin",gstin.trim())
   .put("flat_number",flatNumber.trim()).put("building_name",buildingName.trim()).put("street",street.trim())
   .put("area",area.trim()).put("landmark",landmark.trim()).put("city",city.trim()).put("state",state.trim())
   .put("pincode",pincode.trim()).put("country",country.trim().ifBlank{"India"}).put("shipping_address",shippingAddress.trim().ifBlank{address})
   .put("latitude",latitude?:JSONObject.NULL).put("longitude",longitude?:JSONObject.NULL)
   .put("username",username.trim().lowercase()).put("password",password)
  val result=invokeFunction("admin-create-customer",payload,s)
  return result.optJSONObject("customer")?:throw IOException("Customer was not returned by the server.")
 }

 suspend fun uploadImage(bucket:String,path:String,bytes:ByteArray,s:NativeSession):String =
  uploadFile(bucket,path,bytes,"image/jpeg",s)

 suspend fun uploadFile(bucket:String,path:String,bytes:ByteArray,mimeType:String,s:NativeSession):String=withContext(Dispatchers.IO){
  require(bucket in setOf("bizfox-chat-files","customer-complaints","office-documents","task-expenses","task-reports","profile-photos")) { "Unsupported storage bucket." }
  require(bytes.isNotEmpty()) { "Select a file before uploading." }
  val encodedPath=path.split("/").joinToString("/") { android.net.Uri.encode(it) }
  val mediaType=mimeType.toMediaType()
  val req=Request.Builder().url(base+"/storage/v1/object/"+bucket+"/"+encodedPath)
   .addHeader("apikey",key).addHeader("Authorization","Bearer "+s.accessToken)
   .addHeader("Content-Type",mimeType).addHeader("x-upsert","false")
   .post(bytes.toRequestBody(mediaType)).build()
  client.newCall(req).execute().use{response->
   val text=response.body?.string().orEmpty()
   if(!response.isSuccessful){val msg=try{JSONObject(text).optString("message").ifBlank{JSONObject(text).optString("error")}}catch(_:Exception){""};throw IOException(msg.ifBlank{"File upload failed (${response.code})."})}
  }
  path
 }

 suspend fun createSignedDownloadUrl(bucket:String,path:String,expiresInSeconds:Int=300,s:NativeSession):String{
  require(expiresInSeconds in 60..86400) { "Signed URL expiry must be between 60 seconds and 24 hours." }
  val encodedPath=path.split("/").joinToString("/") { android.net.Uri.encode(it) }
  val result=request("POST","/storage/v1/object/sign/"+bucket+"/"+encodedPath,
   JSONObject().put("expiresIn",expiresInSeconds),s.accessToken)
  val signed=result.optString("signedURL").ifBlank { throw IOException("Storage did not return a download link.") }
  return if(signed.startsWith("http://")||signed.startsWith("https://")) signed else base+"/storage/v1"+(if(signed.startsWith("/")) signed else "/"+signed)
 }

 suspend fun registerMediaFile(organizationId:String,bucket:String,path:String,originalName:String,mimeType:String,sizeBytes:Long,entityType:String?,entityId:String?,s:NativeSession):JSONObject{
  val row=JSONObject().put("organization_id",organizationId).put("bucket_id",bucket)
   .put("object_path",path).put("original_name",originalName).put("mime_type",mimeType)
   .put("size_bytes",sizeBytes).put("entity_type",entityType?.takeIf{it.isNotBlank()}?:JSONObject.NULL)
   .put("entity_id",entityId?.takeIf{it.isNotBlank()}?:JSONObject.NULL).put("uploaded_by",s.userId)
  val inserted=insertRecord("media_files",row,s)
  if(inserted.length()==0)throw IOException("File uploaded, but its file record was not saved. Contact an administrator before retrying.")
  return inserted.getJSONObject(0)
 }

 suspend fun insertRecord(table:String,payload:JSONObject,s:NativeSession):JSONArray{
  return requestArray("POST","/rest/v1/$table",payload,s.accessToken)
 }
 suspend fun updateRecord(table:String,id:String,payload:JSONObject,s:NativeSession):JSONArray{
  return requestArray("PATCH","/rest/v1/$table?id=eq.$id",payload,s.accessToken)
 }
 suspend fun deleteRecord(table:String,id:String,s:NativeSession){request("DELETE","/rest/v1/$table?id=eq.$id",null,s.accessToken)}

 private suspend fun array(path:String,token:String)=requestArray("GET",path,null,token)
 private suspend fun requestArray(method:String,path:String,body:JSONObject?,token:String):JSONArray{
  val result=request(method,path,body,token)
  return result.optJSONArray("items")?:JSONArray()
 }

 private suspend fun request(method:String,path:String,body:JSONObject?,token:String?):JSONObject=withContext(Dispatchers.IO){
  val builder=Request.Builder().url(base+path).addHeader("apikey",key).addHeader("Accept","application/json")
  if(token!=null)builder.addHeader("Authorization","Bearer $token")
  if(body!=null)builder.addHeader("Content-Type","application/json")
  if(method=="POST"||method=="PATCH"||method=="PUT")builder.addHeader("Prefer","return=representation")
  val requestBody=body?.toString()?.toRequestBody("application/json".toMediaType())
  val req=when(method){
   "POST"->builder.post(requestBody?: "{}".toRequestBody("application/json".toMediaType())).build()
   "PATCH"->builder.patch(requestBody?: "{}".toRequestBody("application/json".toMediaType())).build()
   "PUT"->builder.put(requestBody?: "{}".toRequestBody("application/json".toMediaType())).build()
   "DELETE"->builder.delete().build()
   else->builder.get().build()
  }
  client.newCall(req).execute().use{response->
   val text=response.body?.string().orEmpty()
   if(!response.isSuccessful){
    val message=try{JSONObject(text).optString("message").ifBlank{JSONObject(text).optString("msg").ifBlank{JSONObject(text).optString("error")}}}catch(_:Exception){""}
    throw IOException(message.ifBlank{"Server request failed (${response.code})."})
   }
   if(text.isBlank())JSONObject()
   else if(text.trim().startsWith("["))JSONObject().put("items",JSONArray(text))
   else JSONObject(text)
  }
 }
}
