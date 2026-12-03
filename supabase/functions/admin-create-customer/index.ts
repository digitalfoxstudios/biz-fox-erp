import { createClient } from "https://esm.sh/@supabase/supabase-js@2";
import "jsr:@supabase/functions-js/edge-runtime.d.ts";
const cors={"Access-Control-Allow-Origin":"*","Access-Control-Allow-Headers":"authorization, x-client-info, apikey, content-type","Access-Control-Allow-Methods":"POST, OPTIONS"};
const json=(v:unknown,s=200)=>new Response(JSON.stringify(v),{status:s,headers:{...cors,"Content-Type":"application/json"}});
Deno.serve(async(req:Request)=>{
 if(req.method==="OPTIONS")return new Response("ok",{headers:cors});
 if(req.method!=="POST")return json({error:"Method not allowed"},405);
 const url=Deno.env.get("SUPABASE_URL")!,anon=Deno.env.get("SUPABASE_ANON_KEY")!,service=Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!;
 const caller=createClient(url,anon,{global:{headers:{Authorization:req.headers.get("Authorization")||""}}});
 const {data:{user},error:authError}=await caller.auth.getUser();
 if(authError||!user)return json({error:"Please sign in before registering a customer."},401);
 let input:Record<string,unknown>;
 try{input=await req.json()}catch{return json({error:"Invalid request."},400)}
 const org=String(input.organization_id||""),customerName=String(input.customer_name||"").trim();
 const username=String(input.username||"").trim().toLowerCase(),password=String(input.password||"");
 if(!org||customerName.length<2)return json({error:"Company and customer name are required."},400);
 if(!/^[a-z0-9._-]{3,32}$/.test(username))return json({error:"Username must be 3–32 characters using letters, numbers, dot, underscore or hyphen."},400);
 if(password.length<10||password.length>72)return json({error:"Set a password between 10 and 72 characters."},400);
 const admin=createClient(url,service);
 const {data:member}=await admin.from("organization_members").select("role,status").eq("organization_id",org).eq("user_id",user.id).eq("status","active").maybeSingle();
 const isAdmin=!!member&&["owner","admin","manager"].includes(member.role);
 const isStaff=!!member&&member.role==="staff";
 if(!isAdmin&&!isStaff)return json({error:"Only an active company administrator or employee can register customers."},403);
 if(isStaff){
  const {data:employee}=await admin.from("employees").select("id,employment_status").eq("organization_id",org).eq("user_id",user.id).maybeSingle();
  if(!employee||employee.employment_status!=="active")return json({error:"An active employee profile is required to register a customer."},403);
 }
 const {data:existing}=await admin.from("customers").select("id").ilike("portal_username",username).maybeSingle();
 if(existing)return json({error:"This username is already in use."},409);
 const {data:emailUser}=await admin.auth.admin.listUsers({page:1,perPage:1000});
 if(emailUser?.users?.some(u=>u.email===username+"@customer.bizfox.invalid"))return json({error:"This username is already in use."},409);
 const addressParts=[input.flat_number,input.building_name,input.street,input.area,input.landmark,input.city,input.state,input.pincode,input.country].map(v=>String(v||"").trim()).filter(Boolean);
 const address=addressParts.join(", ");
 const {data:customer,error:insertError}=await admin.from("customers").insert({
  organization_id:org,customer_code:"CUS-"+Date.now(),customer_name:customerName,
  contact_person:String(input.contact_person||"").trim()||null,
  phone:String(input.phone||"").trim()||null,email:String(input.email||"").trim()||null,
  gstin:String(input.gstin||"").trim()||null,
  flat_number:String(input.flat_number||"").trim()||null,building_name:String(input.building_name||"").trim()||null,
  street:String(input.street||"").trim()||null,area:String(input.area||"").trim()||null,landmark:String(input.landmark||"").trim()||null,
  city:String(input.city||"").trim()||null,state:String(input.state||"").trim()||null,pincode:String(input.pincode||"").trim()||null,
  country:String(input.country||"India").trim()||"India",latitude:typeof input.latitude==="number"?input.latitude:null,longitude:typeof input.longitude==="number"?input.longitude:null,
  billing_address:address||null,shipping_address:String(input.shipping_address||address).trim()||null,
  status:"active",created_by:user.id,portal_username:username
 }).select("id,organization_id,customer_name,phone,city,state,pincode").single();
 if(insertError||!customer)return json({error:insertError?.message||"Could not create customer record."},400);
 const email=username+"@customer.bizfox.invalid";
 const {data:created,error:createError}=await admin.auth.admin.createUser({email,email_confirm:true,password,user_metadata:{full_name:customerName,account_type:"customer",username}});
 if(createError||!created.user){await admin.from("customers").delete().eq("id",customer.id);return json({error:createError?.message||"Could not create customer login."},400);}
 const {error:linkError}=await admin.from("customers").update({user_id:created.user.id}).eq("id",customer.id);
 if(linkError){await admin.auth.admin.deleteUser(created.user.id);await admin.from("customers").delete().eq("id",customer.id);return json({error:"Could not link customer login: "+linkError.message},500);}
 return json({success:true,customer,username,message:"Customer and portal login created successfully."});
});
