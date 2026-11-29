import { createClient } from "https://esm.sh/@supabase/supabase-js@2";
import "jsr:@supabase/functions-js/edge-runtime.d.ts";
const cors={"Access-Control-Allow-Origin":"*","Access-Control-Allow-Headers":"authorization, x-client-info, apikey, content-type","Access-Control-Allow-Methods":"POST, OPTIONS"};
const json=(value:unknown,status=200)=>new Response(JSON.stringify(value),{status,headers:{...cors,"Content-Type":"application/json"}});
Deno.serve(async(req:Request)=>{
 if(req.method==="OPTIONS")return new Response("ok",{headers:cors});
 if(req.method!=="POST")return json({error:"Method not allowed"},405);
 const url=Deno.env.get("SUPABASE_URL")!,service=Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!;
 const admin=createClient(url,service);
 let input:{company_name?:string;company_slug?:string;admin_name?:string;username?:string;password?:string};
 try{input=await req.json()}catch{return json({error:"Invalid request."},400)}
 const name=String(input.company_name||"").trim(),slug=String(input.company_slug||"").trim().toLowerCase();
 const adminName=String(input.admin_name||"").trim(),username=String(input.username||"").trim().toLowerCase(),password=String(input.password||"");
 if(name.length<2||name.length>160)return json({error:"Company name must be 2–160 characters."},400);
 if(!/^[a-z0-9]+(?:-[a-z0-9]+)*$/.test(slug)||slug.length>80)return json({error:"Use lowercase letters, numbers and hyphens for the company ID."},400);
 if(adminName.length<2||adminName.length>120)return json({error:"Enter the administrator's full name."},400);
 if(!/^[a-z0-9._-]{3,32}$/.test(username))return json({error:"Admin username must be 3–32 characters using letters, numbers, dot, underscore or hyphen."},400);
 if(password.length<8||password.length>72)return json({error:"Admin password must be 8–72 characters."},400);
 const {count,error:countError}=await admin.from("organizations").select("id",{count:"exact",head:true});
 if(countError)return json({error:"Could not verify company registration status."},500);
 if((count||0)>0)return json({error:"A company is already registered on this installation. Contact the installation administrator."},409);
 const email=username+"@owner.bizfox.invalid";
 const {data:userData,error:userError}=await admin.auth.admin.createUser({email,password,email_confirm:true,user_metadata:{full_name:adminName,account_type:"owner",username}});
 if(userError||!userData.user)return json({error:userError?.message||"Could not create administrator account."},400);
 const {data:org,error:orgError}=await admin.from("organizations").insert({name,slug,created_by:userData.user.id,timezone:"Asia/Kolkata"}).select("id,name").single();
 if(orgError||!org){await admin.auth.admin.deleteUser(userData.user.id);return json({error:orgError?.message||"Company registration failed."},400);}
 const {data:owner,error:ownerError}=await admin.from("organization_members").select("id,role,status").eq("organization_id",org.id).eq("user_id",userData.user.id).maybeSingle();
 if(ownerError||!owner||owner.role!=="owner"||owner.status!=="active"){
  await admin.from("organizations").delete().eq("id",org.id);
  await admin.auth.admin.deleteUser(userData.user.id);
  return json({error:"Company was created but administrator access could not be initialized. Please contact support."},500);
 }
 return json({success:true,company:org,username,message:"Company registered. Sign in using your admin username and password."});
});