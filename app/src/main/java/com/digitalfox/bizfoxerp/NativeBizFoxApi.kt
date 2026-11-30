package com.digitalfox.bizfoxerp
import android.content.Context
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
data class NativeSession(val accessToken:String,val refreshToken:String,val userId:String,val email:String)
class NativeBizFoxApi(context:Context){
 private val prefs=context.getSharedPreferences("bizfox_native_auth",Context.MODE_PRIVATE)
 private val client=OkHttpClient.Builder().callTimeout(25,TimeUnit.SECONDS).build()
 private val base=BuildConfig.SUPABASE_URL;private val key=BuildConfig.SUPABASE_KEY
 fun savedSession():NativeSession?{val t=prefs.getString("access",null)?:return null;val id=prefs.getString("uid",null)?:return null;return NativeSession(t,prefs.getString("refresh","")?:"",id,prefs.getString("email","")?:"")}
 fun clearSession(){prefs.edit().clear().apply()}
 suspend fun signIn(identity:String,password:String):NativeSession{
  val emails=if(identity.contains("@"))listOf(identity.lowercase())else listOf(identity.lowercase()+"@customer.bizfox.invalid",identity.lowercase()+"@staff.bizfox.invalid",identity.lowercase()+"@owner.bizfox.invalid")
  var message="Incorrect username or password."
  for(email in emails){try{val result=request("POST","/auth/v1/token?grant_type=password",JSONObject().put("email",email).put("password",password),null);val user=result.getJSONObject("user");val s=NativeSession(result.getString("access_token"),result.optString("refresh_token"),user.getString("id"),email);prefs.edit().putString("access",s.accessToken).putString("refresh",s.refreshToken).putString("uid",s.userId).putString("email",email).apply();return s}catch(e:Exception){message=e.message?:message}}
  throw IOException(message)
 }
 suspend fun resolveRole(s:NativeSession):Pair<String,String>{
  val u=request("GET","/auth/v1/user",null,s.accessToken);val name=u.optJSONObject("user_metadata")?.optString("full_name").orEmpty().ifBlank{s.email.substringBefore("@")}
  val members=array("/rest/v1/organization_members?select=role&user_id=eq.${s.userId}&status=eq.active",s.accessToken);val roles=(0 until members.length()).map{members.getJSONObject(it).optString("role")}
  if(roles.any{it in listOf("owner","admin","manager")})return "admin" to name
  if("staff" in roles)return "staff" to name
  val customers=array("/rest/v1/customers?select=id&user_id=eq.${s.userId}&limit=1",s.accessToken);if(customers.length()>0)return "customer" to name
  throw IOException("This account is not linked to an active company workspace.")
 }
 suspend fun loadWorkspace(s:NativeSession,page:String,role:String):List<JSONObject>{
  val path=when(page){
   "Tasks & Work","My Tasks"->"/rest/v1/tasks?select=*&order=created_at.desc&limit=100"+if(role=="staff")"&assigned_to=eq.${s.userId}" else ""
   "Complaints","My Complaints"->"/rest/v1/grievances?select=*&order=created_at.desc&limit=100"
   "Employees"->"/rest/v1/employees?select=id,employee_code,full_name,designation,employment_status&order=created_at.desc&limit=100"
   "Customers"->"/rest/v1/customers?select=id,customer_name,phone,status&order=created_at.desc&limit=100"
   "Attendance"->"/rest/v1/attendance?select=*&order=created_at.desc&limit=100"
   "Quotations"->"/rest/v1/quotations?select=*&order=created_at.desc&limit=100"
   "Invoices"->"/rest/v1/invoices?select=*&order=created_at.desc&limit=100"
   "My Reports"->"/rest/v1/task_reports?select=*&order=created_at.desc&limit=100"
   else->if(role=="customer")"/rest/v1/grievances?select=*&order=created_at.desc&limit=20" else "/rest/v1/tasks?select=*&order=created_at.desc&limit=10"
  }
  val arr=array(path,s.accessToken);return (0 until arr.length()).map{arr.getJSONObject(it)}
 }
 private suspend fun array(path:String,token:String)=JSONArray(request("GET",path,null,token).getJSONArray("items").toString())
 private suspend fun request(method:String,path:String,body:JSONObject?,token:String?):JSONObject = withContext(Dispatchers.IO) {
  val b=Request.Builder().url(base+path).addHeader("apikey",key).addHeader("Accept","application/json");if(token!=null)b.addHeader("Authorization","Bearer $token");if(body!=null)b.addHeader("Content-Type","application/json")
  val req=if(method=="POST")b.post((body?:JSONObject()).toString().toRequestBody("application/json".toMediaType())).build()else b.get().build()
  client.newCall(req).execute().use{res->val text=res.body?.string().orEmpty();if(!res.isSuccessful){val msg=try{JSONObject(text).optString("message").ifBlank{JSONObject(text).optString("msg")}}catch(_:Exception){""};throw IOException(msg.ifBlank{"Server request failed (${res.code})."})};return@withContext if(text.isBlank())JSONObject()else if(text.trim().startsWith("["))JSONObject().put("items",JSONArray(text))else JSONObject(text)}
 }
}
