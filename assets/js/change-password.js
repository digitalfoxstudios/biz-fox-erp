import { supabase } from "./supabase.js";
const form=document.getElementById("changePasswordForm");
const button=document.getElementById("changePasswordSubmit");
const message=document.getElementById("changePasswordMessage");
const setMessage=(value,kind="")=>{message.textContent=value;message.className="message "+kind;};
let session=null;
try{
 const result=await supabase.auth.getSession();
 if(result.error)throw result.error;
 session=result.data?.session||null;
 if(!session){setMessage("Your sign-in session is missing. Returning to sign in…","error");setTimeout(()=>location.replace("./login.html"),1200);}
 else if(session.user.app_metadata?.force_password_change!==true){setMessage("Your account is already set up. Opening your customer portal…","success");setTimeout(()=>location.replace("./customer.html"),700);}
 else setMessage("Choose a new password with at least 10 characters.");
}catch(error){
 console.error("Customer first-login initialization failed",error);
 setMessage("Could not load your secure session. Please return to sign in and try again.","error");
}
form.addEventListener("submit",async event=>{
 event.preventDefault();
 if(!session){setMessage("Your sign-in session is not ready. Please sign in again.","error");return;}
 const password=form.elements.password.value;
 const confirm=form.elements.confirmPassword.value;
 if(password.length<10){setMessage("Use at least 10 characters.","error");return;}
 if(password.length>72){setMessage("Password must be no more than 72 characters.","error");return;}
 if(password!==confirm){setMessage("The passwords do not match.","error");return;}
 button.disabled=true;button.textContent="Saving…";setMessage("Updating your password…");
 try{
  const {data,error}=await supabase.functions.invoke("customer-change-password",{body:{password}});
  if(error||!data?.success)throw new Error(data?.error||error?.message||"Could not update your password.");
  const refreshed=await supabase.auth.refreshSession();
  if(refreshed.error)throw refreshed.error;
  setMessage("Password updated. Opening your customer portal…","success");
  setTimeout(()=>location.replace("./customer.html"),700);
 }catch(error){
  console.error("Customer password update failed",error);
  setMessage(error.message||"Could not update password. Please try again.","error");
 }finally{button.disabled=false;button.textContent="Save new password";}
});