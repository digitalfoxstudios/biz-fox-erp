import { supabase } from "./supabase.js";
const form=document.getElementById("changePasswordForm");
const button=document.getElementById("changePasswordSubmit");
const message=document.getElementById("changePasswordMessage");
const setMessage=(value,kind="")=>{message.textContent=value;message.className="message "+kind;};
let session=null,destination="./login.html";
try{
 const result=await supabase.auth.getSession();
 if(result.error)throw result.error;
 session=result.data?.session||null;
 if(!session){setMessage("Your sign-in session is missing. Returning to sign in…","error");setTimeout(()=>location.replace("./login.html"),1200);}
 else{
  const {data:members,error}=await supabase.from("organization_members").select("role").eq("user_id",session.user.id).eq("status","active");
  if(error)throw error;
  const roles=(members||[]).map(x=>x.role);
  if(roles.some(x=>["owner","admin","manager"].includes(x))){location.replace("./index.html");}
  else if(roles.includes("staff"))destination="./staff.html";
  else{
   const {data:customer,error:customerError}=await supabase.from("customers").select("id").eq("user_id",session.user.id).maybeSingle();
   if(customerError)throw customerError;
   if(customer)destination="./customer.html";
   else{setMessage("This password setup is only for staff and customer accounts. Please sign in again.","error");setTimeout(()=>location.replace("./login.html"),1800);}
  }
  if(session.user.app_metadata?.force_password_change!==true&&destination!=="./login.html"){
   setMessage("Your account is already set up. Opening your workspace…","success");setTimeout(()=>location.replace(destination),700);
  }else if(session.user.app_metadata?.force_password_change===true)setMessage("Choose a new password with at least 10 characters.");
 }
}catch(error){console.error("First-login password initialization failed",error);setMessage("Could not verify your account. Please sign in again.","error");}
form.addEventListener("submit",async event=>{
 event.preventDefault();
 if(!session||session.user.app_metadata?.force_password_change!==true||destination==="./login.html"){setMessage("This account is not eligible for first-login password setup.","error");return;}
 const password=form.elements.password.value,confirm=form.elements.confirmPassword.value;
 if(password.length<10||password.length>72){setMessage("Use a password between 10 and 72 characters.","error");return;}
 if(password!==confirm){setMessage("The passwords do not match.","error");return;}
 button.disabled=true;button.textContent="Saving…";setMessage("Updating your password…");
 try{
  const {data,error}=await supabase.functions.invoke("customer-change-password",{body:{password}});
  if(error||!data?.success)throw new Error(data?.error||error?.message||"Could not update your password.");
  const refreshed=await supabase.auth.refreshSession();if(refreshed.error)throw refreshed.error;
  setMessage("Password updated. Opening your workspace…","success");setTimeout(()=>location.replace(destination),700);
 }catch(error){console.error("First-login password update failed",error);setMessage(error.message||"Could not update password. Please try again.","error");}
 finally{button.disabled=false;button.textContent="Save new password";}
});