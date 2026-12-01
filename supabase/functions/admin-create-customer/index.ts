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
 if(authError||!user)return json({error:"Please sign in as an administrator."},401);
 let input:{organization_id?:string;customer_id?:string;username?:string;password?:string};
 try{input=await req.json()}catch{return json({error:"Invalid request."},400)}
 if(!input.organization_id||!input.customer_id)return json({error:"Customer is required."},400);
 const username=String(input.username||"").trim().toLowerCase(),password=String(input.password||"");
 if(!/^[a-z0-9._-]{3,32}$/.test(username))return json({error:"Username must be 3–32 characters using letters, numbers, dot, underscore or hyphen."},400);
 if(password.length<10||password.length>72)return json({error:"Set a password between 10 and 72 characters."},400);
 const admin=createClient(url,service);
 const {data:member}=await admin.from("organization_members").select("role,status").eq("organization_id",input.organization_id).eq("user_id",user.id).eq("status","active").maybeSingle();
 if(!member||!["owner","admin","manager"].includes(member.role))return json({error:"Only company administrators can create customer logins."},403);
 const {data:customer,error:customerError}=await admin.from("customers").select("id,organization_id,customer_name,user_id").eq("id",input.customer_id).eq("organization_id",input.organization_id).single();
 if(customerError||!customer)return json({error:"Customer record not found."},404);
 const {data:existing}=await admin.from("customers").select("id").eq("organization_id",input.organization_id).ilike("portal_username",username).neq("id",customer.id).maybeSingle();
 if(existing)return json({error:"This username is already in use."},409);
 const email=username+"@customer.bizfox.invalid";let uid=customer.user_id;
 if(uid){
  const {error}=await admin.auth.admin.updateUserById(uid,{email,email_confirm:true,password,user_metadata:{full_name:customer.customer_name,account_type:"customer",username}});
  if(error)return json({error:error.message},400);
 }else{
  const {data,error}=await admin.auth.admin.createUser({email,email_confirm:true,password,user_metadata:{full_name:customer.customer_name,account_type:"customer",username}});
  if(error||!data.user)return json({error:error?.message||"Could not create customer login."},400);
  uid=data.user.id;
 }
 const {error:linkError}=await admin.from("customers").update({user_id:uid,portal_username:username}).eq("id",customer.id).eq("organization_id",input.organization_id);
 if(linkError)return json({error:"Login created but customer linking failed: "+linkError.message},500);
 return json({success:true,username,message:"Customer login created successfully."});
});