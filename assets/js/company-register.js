import {supabase} from "./supabase.js";
const form=document.getElementById("companyRegisterForm"),button=document.getElementById("registerSubmit"),message=document.getElementById("registerMessage");
const slugify=value=>value.toLowerCase().normalize("NFKD").replace(/[^a-z0-9]+/g,"-").replace(/^-|-$/g,"").slice(0,80);
const setMessage=(value,kind="")=>{message.textContent=value;message.className="form-message "+kind;};
form.elements.company_name.addEventListener("input",()=>{if(!form.elements.company_slug.dataset.edited)form.elements.company_slug.value=slugify(form.elements.company_name.value);});
form.elements.company_slug.addEventListener("input",()=>{form.elements.company_slug.dataset.edited="1";form.elements.company_slug.value=slugify(form.elements.company_slug.value);});
form.addEventListener("submit",async event=>{
 event.preventDefault();
 const name=form.elements.company_name.value.trim(),slug=slugify(form.elements.company_slug.value),adminName=form.elements.admin_name.value.trim(),username=form.elements.username.value.trim().toLowerCase(),password=form.elements.password.value,confirmPassword=form.elements.confirm_password.value;
 if(password!==confirmPassword){setMessage("Passwords do not match.","error");return;}
 if(password.length<8){setMessage("Admin password must contain at least 8 characters.","error");return;}
 if(!/^[a-z0-9._-]{3,32}$/.test(username)){setMessage("Choose a username using 3–32 letters, numbers, dot, underscore or hyphen.","error");return;}
 button.disabled=true;button.textContent="Registering company…";setMessage("");
 const {data,error}=await supabase.functions.invoke("company-register",{body:{company_name:name,company_slug:slug,admin_name:adminName,username,password}});
 if(error||data?.error){setMessage(data?.error||error?.message||"Company registration failed.","error");button.disabled=false;button.textContent="Register company & create admin";return;}
 setMessage("Company registered. Sign in with username '"+data.username+"' and your admin password.","success");
 form.reset();button.textContent="Registration complete";
 setTimeout(()=>location.replace("./login.html"),1600);
});