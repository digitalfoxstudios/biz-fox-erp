package com.digitalfox.bizfoxerp
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.json.JSONObject
private val Navy=Color(0xFF17253B); private val Orange=Color(0xFFE77B18); private val Canvas=Color(0xFFF4F6FA)
class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val api=NativeBizFoxApi(this);setContent{MaterialTheme(colorScheme=lightColorScheme(primary=Navy,secondary=Orange,background=Canvas)){BizFoxRoot(api)}}}
}
@Composable private fun BizFoxRoot(api:NativeBizFoxApi){
 var session by remember{mutableStateOf(api.savedSession())}; var role by remember{mutableStateOf("")}; var name by remember{mutableStateOf("")}
 var page by remember{mutableStateOf("Dashboard")}; var loading by remember{mutableStateOf(false)}; var error by remember{mutableStateOf("")}
 var rows by remember{mutableStateOf(listOf<JSONObject>())}; var identity by remember{mutableStateOf("")}; var password by remember{mutableStateOf("")}
 val scope= rememberCoroutineScope()
 fun load(target:String=page){val s=session?:return;loading=true;scope.launch{try{rows=api.loadWorkspace(s,target,role);error=""}catch(e:Exception){error=e.message?:"Could not load records"};loading=false}}
 LaunchedEffect(session?.accessToken){val s=session;if(s!=null){loading=true;try{val r=api.resolveRole(s);role=r.first;name=r.second;page="Dashboard";rows=api.loadWorkspace(s,page,role)}catch(e:Exception){error=e.message?:"Session expired";api.clearSession();session=null};loading=false}}
 if(session==null){
  Column(Modifier.fillMaxSize().background(Canvas).padding(24.dp),verticalArrangement=Arrangement.Center){
   Text("BIZ FOX",color=Orange,fontWeight=FontWeight.Bold,letterSpacing=2.sp);Text("ERP",color=Navy,style=MaterialTheme.typography.headlineLarge,fontWeight=FontWeight.ExtraBold)
   Spacer(Modifier.height(8.dp));Text("Sign in to your workspace",color=Color.Gray);Spacer(Modifier.height(26.dp))
   OutlinedTextField(identity,{identity=it},label={Text("Username or email")},singleLine=true,modifier=Modifier.fillMaxWidth())
   Spacer(Modifier.height(12.dp));OutlinedTextField(password,{password=it},label={Text("Password")},singleLine=true,visualTransformation=PasswordVisualTransformation(),modifier=Modifier.fillMaxWidth())
   if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error,modifier=Modifier.padding(top=10.dp))
   Spacer(Modifier.height(18.dp));Button(onClick={loading=true;error="";scope.launch{try{session=api.signIn(identity.trim(),password);password=""}catch(e:Exception){error=e.message?:"Sign-in failed"};loading=false}},enabled=!loading&&identity.isNotBlank()&&password.isNotBlank(),modifier=Modifier.fillMaxWidth().height(52.dp),shape=RoundedCornerShape(14.dp)){if(loading)CircularProgressIndicator(Modifier.size(20.dp),color=Color.White)else Text("Sign in securely")}
   Text("Use your existing Biz FOX username and password.",color=Color.Gray,style=MaterialTheme.typography.bodySmall,modifier=Modifier.padding(top=12.dp))
  }
 }else{
  Column(Modifier.fillMaxSize().background(Canvas)){
   Row(Modifier.fillMaxWidth().background(Color.White).padding(16.dp),verticalAlignment=Alignment.CenterVertically){
    Column(Modifier.weight(1f)){Text("OFFICE WORKSPACE",color=Orange,fontWeight=FontWeight.Bold,letterSpacing=1.5.sp);Text(page,color=Navy,style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold);Text("$name · $role",color=Color.Gray,style=MaterialTheme.typography.bodySmall)}
    IconButton(onClick={load()}){Icon(Icons.Default.Refresh,contentDescription="Refresh")};IconButton(onClick={api.clearSession();session=null;role=""}){Icon(Icons.Default.Logout,contentDescription="Sign out")}
   }
   val menu=when(role){"admin"->listOf("Dashboard","Tasks & Work","Complaints","Employees","Customers","Attendance","Quotations","Invoices","Reports","Settings");"staff"->listOf("Dashboard","My Tasks","My Reports","Attendance","Messages");else->listOf("Dashboard","My Complaints","Quotations","Invoices","Profile")}
   ScrollableTabRow(selectedTabIndex=menu.indexOf(page).coerceAtLeast(0),containerColor=Color.White){menu.forEach{Tab(selected=page==it,onClick={page=it;load(it)},text={Text(it)})}}
   if(loading)LinearProgressIndicator(Modifier.fillMaxWidth(),color=Orange)
   if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error,modifier=Modifier.padding(16.dp))
   LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
    if(page=="Dashboard"){item{Card(colors=CardDefaults.cardColors(containerColor=Navy),shape=RoundedCornerShape(18.dp)){Column(Modifier.fillMaxWidth().padding(20.dp)){Text("Welcome to Biz FOX ERP",color=Color.White,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold);Text("Company workspace",color=Color.LightGray);Spacer(Modifier.height(12.dp));Text("${rows.size} recent records",color=Color.White,style=MaterialTheme.typography.headlineMedium)}}};items(menu.drop(1)){item->Card(onClick={page=item;load(item)},colors=CardDefaults.cardColors(containerColor=Color.White)){Row(Modifier.fillMaxWidth().padding(18.dp),verticalAlignment=Alignment.CenterVertically){Text(item,Modifier.weight(1f),color=Navy,fontWeight=FontWeight.SemiBold);Icon(Icons.Default.ChevronRight,null)}}}}
    else if(rows.isEmpty()&&!loading){item{Card(colors=CardDefaults.cardColors(containerColor=Color.White)){Text("No records found.",Modifier.padding(22.dp),color=Color.Gray)}}}
    else{items(rows){row->val title=row.optString("title").ifBlank{row.optString("subject").ifBlank{row.optString("customer_name").ifBlank{row.optString("full_name").ifBlank{row.optString("tracking_number").ifBlank{"Record"}}}}};val subtitle=row.optString("description").ifBlank{row.optString("status")};Card(colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(16.dp)){Column(Modifier.fillMaxWidth().padding(16.dp)){Text(title,color=Navy,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.titleMedium);if(subtitle.isNotBlank())Text(subtitle,color=Color.Gray,modifier=Modifier.padding(top=5.dp));if(row.optString("status").isNotBlank())Text(row.optString("status").replace("_"," ").uppercase(),color=Orange,style=MaterialTheme.typography.labelMedium,modifier=Modifier.padding(top=8.dp))}}}}
   }
  }
 }
}
