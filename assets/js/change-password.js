import { supabase } from "./supabase.js";
const form=document.getElementById("changePasswordForm");
const button=document.getElementById("changePasswordSubmit");
const message=document.getElementById("changePasswordMessage");
const setMessage=(text,kind="")=>{message.textContent=text;message.className="form-message "+kind;};
const {data:{session}}=await supabase.auth.getSession();
if(!session){location.replace("./login.html");}
else if(session.user.app_metadata?.force_password_change!==true){location.replace("./customer.html");}
form.addEventListener("submit",async event=>{
 event.preventDefault();
 const password=form.elements.password.value;
 const confirm=form.elements.confirmPassword.value;
 if(password.length<10){setMessage("Use at least 10 characters.","error");return;}
 if(password!==confirm){setMessage("The passwords do not match.","error");return;}
 button.disabled=true;button.textContent="Saving…";setMessage("");
 const {data,error}=await supabase.functions.invoke("customer-change-password",{body:{password}});
 button.disabled=false;button.textContent="Save new password";
 if(error||!data?.success){setMessage(data?.error||error?.message||"Could not update password. Please try again.","error");return;}
 await supabase.auth.refreshSession();
 location.replace("./customer.html");
});