package com.digitalfox.bizfoxerp

import android.os.Bundle
import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.location.LocationListener
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import java.util.Locale
import android.content.Intent
import android.app.DownloadManager
import android.os.Environment
import android.os.Build
import android.content.Context
import okhttp3.OkHttpClient
import okhttp3.Request
import kotlinx.coroutines.Dispatchers
import android.provider.OpenableColumns
import android.graphics.Bitmap
import android.graphics.pdf.PdfDocument
import android.graphics.Paint
import android.graphics.Typeface
import java.io.ByteArrayOutputStream
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.rememberDrawerState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import org.json.JSONObject
import org.json.JSONArray
import java.time.LocalDate
import java.time.Instant

private val Navy=Color(0xFF17253B)
private val Orange=Color(0xFFE77B18)
private val Canvas=Color(0xFFF1F3F8)
private val Teal=Color(0xFF168C87)
private val Blue=Color(0xFF3978C5)
private val Violet=Color(0xFF7864B5)
private val WarmCard=Color(0xFFFFF8F0)
private fun displayBizDate(value:String,pattern:String):String=try{LocalDate.parse(value.take(10)).format(java.time.format.DateTimeFormatter.ofPattern(pattern,Locale.getDefault()))}catch(_:Exception){value.take(10)}

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){
  super.onCreate(savedInstanceState)
  val api=NativeBizFoxApi(this)
  setContent{MaterialTheme(colorScheme=lightColorScheme(primary=Navy,secondary=Orange,tertiary=Teal,background=Canvas,surface=Color(0xFFFFFEFC))){BizFoxRoot(api)}}
 }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun BizFoxRoot(api:NativeBizFoxApi){
 var showSplash by remember{mutableStateOf(true)}
 var session by remember{mutableStateOf(api.savedSession())}
 var role by remember{mutableStateOf("")}
 var name by remember{mutableStateOf("")}
 var page by remember{mutableStateOf("Dashboard")}
 var loading by remember{mutableStateOf(false)}
 var updateStatus by remember{mutableStateOf("Check whether a newer Biz FOX ERP version is available.")}
 var updateAvailable by remember{mutableStateOf(false)}
 var latestVersion by remember{mutableStateOf("")}
 var latestApkUrl by remember{mutableStateOf("")}
 var updateBusy by remember{mutableStateOf(false)}
 var updateDownloadId by remember{mutableStateOf(0L)}

 var error by remember{mutableStateOf("")}
 var notice by remember{mutableStateOf("")}
 var unreadChatCount by remember{mutableStateOf(0)}
 var rows by remember{mutableStateOf(listOf<JSONObject>())}
 var identity by remember{mutableStateOf("")}
 var password by remember{mutableStateOf("")}
 var registerMode by remember{mutableStateOf(false)}
 var companyName by remember{mutableStateOf("")}
 var companySlug by remember{mutableStateOf("")}
 var companyProfileName by remember{mutableStateOf("")}
 var companyProfilePhone by remember{mutableStateOf("")}
 var companyProfileEmail by remember{mutableStateOf("")}
 var companyProfileWebsite by remember{mutableStateOf("")}
 var companyProfileGst by remember{mutableStateOf("")}
 var companyProfilePan by remember{mutableStateOf("")}
 var companyProfileAddress by remember{mutableStateOf("")}
 var companyProfileCity by remember{mutableStateOf("")}
 var companyProfileState by remember{mutableStateOf("")}
 var companyProfilePincode by remember{mutableStateOf("")}
 var companyProfileCountry by remember{mutableStateOf("India")}
 var companyProfileSupportPhone by remember{mutableStateOf("")}
 var companyProfileSupportEmail by remember{mutableStateOf("")}
 var companyProfileLogoUrl by remember{mutableStateOf("")}
 var companyProfileBankName by remember{mutableStateOf("")}
 var companyProfileBankAccountName by remember{mutableStateOf("")}
 var companyProfileBankAccountNumber by remember{mutableStateOf("")}
 var companyProfileBankIfsc by remember{mutableStateOf("")}
 var companyProfileBankBranch by remember{mutableStateOf("")}
 var companyAmcTerms by remember{mutableStateOf("")}
 var companyQuotationTerms by remember{mutableStateOf("")}
 var companyInvoiceTerms by remember{mutableStateOf("")}
 var companyServiceReportTerms by remember{mutableStateOf("")}
 var adminName by remember{mutableStateOf("")}
 var adminUsername by remember{mutableStateOf("")}
 var adminPassword by remember{mutableStateOf("")}
 var confirmPassword by remember{mutableStateOf("")}
 var employeeName by remember{mutableStateOf("")}
 var employeeDesignation by remember{mutableStateOf("")}
 var employeeUsername by remember{mutableStateOf("")}
 var employeePassword by remember{mutableStateOf("")}
 var customerName by remember{mutableStateOf("")}
 var customerPhone by remember{mutableStateOf("")}
 var customerContactPerson by remember{mutableStateOf("")}
 var customerEmail by remember{mutableStateOf("")}
 var customerGstin by remember{mutableStateOf("")}
 var customerFlat by remember{mutableStateOf("")}
 var customerFloor by remember{mutableStateOf("")}
 var customerBuilding by remember{mutableStateOf("")}
 var customerStreet by remember{mutableStateOf("")}
 var customerArea by remember{mutableStateOf("")}
 var customerLandmark by remember{mutableStateOf("")}
 var customerCity by remember{mutableStateOf("")}
 var customerState by remember{mutableStateOf("")}
 var customerPincode by remember{mutableStateOf("")}
 var customerCountry by remember{mutableStateOf("India")}
 var customerLatitude by remember{mutableStateOf("")}
 var customerLongitude by remember{mutableStateOf("")}
 var customerLocationStatus by remember{mutableStateOf("")}
  var showCustomerMapPicker by remember{mutableStateOf(false)}
  var showEditCustomerMapPicker by remember{mutableStateOf(false)}
 var billingAddress by remember{mutableStateOf("")}
 var shippingAddress by remember{mutableStateOf("")}
 var sameAddress by remember{mutableStateOf(true)}
 var customerUsername by remember{mutableStateOf("")}
 var customerPassword by remember{mutableStateOf("")}
 var customerOptions by remember{mutableStateOf(listOf<JSONObject>())}
 var selectedCustomerId by remember{mutableStateOf("")}
 var selectedInvoice by remember{mutableStateOf<JSONObject?>(null)}
 var selectedDocument by remember{mutableStateOf<JSONObject?>(null)}
 var selectedRecord by remember{mutableStateOf<JSONObject?>(null)}
 var editCustomer by remember{mutableStateOf<JSONObject?>(null)}
 var editGenericRecord by remember{mutableStateOf<JSONObject?>(null)}
 var editGenericField1 by remember{mutableStateOf("")}
 var editGenericField2 by remember{mutableStateOf("")}
 var editGenericField3 by remember{mutableStateOf("")}
 var editEmployeeUsername by remember{mutableStateOf("")}
 var editEmployeePassword by remember{mutableStateOf("")}
 var editCustomerName by remember{mutableStateOf("")}
 var editCustomerPhone by remember{mutableStateOf("")}
 var editCustomerContactPerson by remember{mutableStateOf("")}
 var editCustomerEmail by remember{mutableStateOf("")}
 var editCustomerGstin by remember{mutableStateOf("")}
 var editCustomerFlat by remember{mutableStateOf("")}
 var editCustomerFloor by remember{mutableStateOf("")}
 var editCustomerBuilding by remember{mutableStateOf("")}
 var editCustomerStreet by remember{mutableStateOf("")}
 var editCustomerArea by remember{mutableStateOf("")}
 var editCustomerLandmark by remember{mutableStateOf("")}
 var editCustomerCity by remember{mutableStateOf("")}
 var editCustomerState by remember{mutableStateOf("")}
 var editCustomerPincode by remember{mutableStateOf("")}
 var editCustomerCountry by remember{mutableStateOf("India")}
 var editCustomerLatitude by remember{mutableStateOf("")}
 var editCustomerLongitude by remember{mutableStateOf("")}
 var editBillingAddress by remember{mutableStateOf("")}
 var editShippingAddress by remember{mutableStateOf("")}
 var editCustomerStatus by remember{mutableStateOf("active")}
 var selectedReview by remember{mutableStateOf<JSONObject?>(null)}
 var reviewFeedback by remember{mutableStateOf("")}
 var pendingPdf by remember{mutableStateOf<Pair<JSONObject,Boolean>?>(null)}
 var pendingSalaryPdf by remember{mutableStateOf<JSONObject?>(null)}
 var paymentAmount by remember{mutableStateOf("")}
 var paymentMethod by remember{mutableStateOf("UPI")}
 var paymentReference by remember{mutableStateOf("")}
 var documentItem by remember{mutableStateOf("")}
 var documentQuantity by remember{mutableStateOf("1")}
 var documentRate by remember{mutableStateOf("")}
 var documentTax by remember{mutableStateOf("0")}
 var documentDiscount by remember{mutableStateOf("0")}
 var createMode by remember{mutableStateOf("")}
 var title by remember{mutableStateOf("")}
 var description by remember{mutableStateOf("")}
 var taskServiceType by remember{mutableStateOf("CCTV Installation")}
 var taskPriority by remember{mutableStateOf("normal")}
 var taskDueDate by remember{mutableStateOf(LocalDate.now().plusDays(1).toString())}
 var taskServiceMenu by remember{mutableStateOf(false)}
 var taskPriorityMenu by remember{mutableStateOf(false)}
 var complaintCategory by remember{mutableStateOf("CCTV Camera")}
 var complaintPriority by remember{mutableStateOf("normal")}
 var complaintCategoryMenu by remember{mutableStateOf(false)}
 var complaintPriorityMenu by remember{mutableStateOf(false)}
 var reportTask by remember{mutableStateOf<JSONObject?>(null)}
 var reportText by remember{mutableStateOf("")}
 var reportIsComplaint by remember{mutableStateOf(false)}
 var reportCompleted by remember{mutableStateOf(false)}
 var reportPhoto by remember{mutableStateOf<ByteArray?>(null)}
 var profileFullName by remember{mutableStateOf("")}
 var profilePhone by remember{mutableStateOf("")}
 var profileAvatarPath by remember{mutableStateOf("")}
 var profileAvatarUrl by remember{mutableStateOf("")}
 var profilePhotoBytes by remember{mutableStateOf<ByteArray?>(null)}
 var showProfilePanel by remember{mutableStateOf(false)}
 var expenseTarget by remember{mutableStateOf<JSONObject?>(null)}
 var expenseIsComplaint by remember{mutableStateOf(false)}
 var expenseReportFrom by remember{mutableStateOf(LocalDate.now().withDayOfMonth(1).toString())}
 var expenseReportTo by remember{mutableStateOf(LocalDate.now().toString())}
 var expensePayTarget by remember{mutableStateOf<JSONObject?>(null)}
 var expensePaymentMethod by remember{mutableStateOf("Bank transfer")}
 var expensePaymentReference by remember{mutableStateOf("")}
 var expenseFilterReportId by remember{mutableStateOf("")}
 var deleteTarget by remember{mutableStateOf<JSONObject?>(null)}
 var deleteTable by remember{mutableStateOf("")}
 var expenseEntryDate by remember{mutableStateOf(LocalDate.now().toString())}
 var salaryTarget by remember{mutableStateOf<JSONObject?>(null)}
 var salaryGenerateTarget by remember{mutableStateOf<JSONObject?>(null)}
 var attendanceEditTarget by remember{mutableStateOf<JSONObject?>(null)}
 var salaryBasic by remember{mutableStateOf("0")}
 var salaryHra by remember{mutableStateOf("0")}
 var salaryAllowances by remember{mutableStateOf("0")}
 var salaryFixedDeductions by remember{mutableStateOf("0")}
 var salaryMonth by remember{mutableStateOf(LocalDate.now().withDayOfMonth(1).toString())}
 var salaryWorkingDays by remember{mutableStateOf("26")}
 var salaryPayableDays by remember{mutableStateOf("26")}
 var salaryPaidLeaveDays by remember{mutableStateOf("0")}
 var salaryIncentive by remember{mutableStateOf("0")}
 var salaryDeduction by remember{mutableStateOf("0")}
 var salaryPayTarget by remember{mutableStateOf<JSONObject?>(null)}
 var salaryPaymentMethod by remember{mutableStateOf("Bank transfer")}
 var salaryPaymentReference by remember{mutableStateOf("")}
 var salaryPaymentDate by remember{mutableStateOf(LocalDate.now().toString())}
 var leaveStartDate by remember{mutableStateOf(LocalDate.now().toString())}
 var leaveEndDate by remember{mutableStateOf(LocalDate.now().toString())}
 var leaveType by remember{mutableStateOf("Casual")}
 var leaveReason by remember{mutableStateOf("")}
 var attendanceEmployeeId by remember{mutableStateOf("")}
 var attendanceDate by remember{mutableStateOf(LocalDate.now().toString())}
 var attendanceStatus by remember{mutableStateOf("present")}

 var expenseType by remember{mutableStateOf("travel")}
 var expenseDescription by remember{mutableStateOf("")}
 var expenseAmount by remember{mutableStateOf("")}
 var expenseVendor by remember{mutableStateOf("")}
 var expenseQuantity by remember{mutableStateOf("")}
 var expenseUnit by remember{mutableStateOf("")}
 var expenseTravelMode by remember{mutableStateOf("Two-wheeler")}
 var expenseFrom by remember{mutableStateOf("")}
 var expenseTo by remember{mutableStateOf("")}
 var expenseDistance by remember{mutableStateOf("")}
 var expenseReceipt by remember{mutableStateOf<ByteArray?>(null)}
 var dateFormatMenu by remember{mutableStateOf(false)}
 var siteRows by remember{mutableStateOf(listOf<JSONObject>())}
 var selectedSiteId by remember{mutableStateOf("")}
 var siteName by remember{mutableStateOf("")}
 var siteAddress by remember{mutableStateOf("")}
 var siteContactPerson by remember{mutableStateOf("")}
 var siteContactPhone by remember{mutableStateOf("")}
 var siteContactDesignation by remember{mutableStateOf("")}
 var siteLatitude by remember{mutableStateOf("")}
 var siteLongitude by remember{mutableStateOf("")}
 var siteLocationStatus by remember{mutableStateOf("")}
 var siteNotes by remember{mutableStateOf("")}
 var amcContractType by remember{mutableStateOf("AMC")}
 var amcFrequency by remember{mutableStateOf("Quarterly")}
 var amcAmount by remember{mutableStateOf("")}
 var amcEquipment by remember{mutableStateOf("")}
 var amcScope by remember{mutableStateOf("Preventive maintenance, fault diagnosis, configuration checks and service support for installed CCTV and automation equipment.")}
 var amcCoverage by remember{mutableStateOf("CCTV cameras, DVR/NVR, storage, power supplies, cabling, networking and agreed automation equipment.")}
 var amcExclusions by remember{mutableStateOf("Physical damage, lightning/surge damage, consumables, civil work and equipment replacement unless expressly included.")}
 var amcTerms by remember{mutableStateOf("Service visits as per selected frequency. Customer to provide safe site access and power/network availability.")}
 var amcWarrantyStartDate by remember{mutableStateOf(LocalDate.now().toString())}
 var amcTypeMenu by remember{mutableStateOf(false)}
 var amcFrequencyMenu by remember{mutableStateOf(false)}
 var amcApprovalTarget by remember{mutableStateOf<JSONObject?>(null)}
 var amcApprovalDate by remember{mutableStateOf(LocalDate.now().toString())}
 var amcRenewFromId by remember{mutableStateOf("")}
 var visitAssignTarget by remember{mutableStateOf<JSONObject?>(null)}
 var visitAssignSelected by remember{mutableStateOf("")}
 var visitCompleteTarget by remember{mutableStateOf<JSONObject?>(null)}
 var visitCompletionNotes by remember{mutableStateOf("")}
 var stockCode by remember{mutableStateOf("")}
 var stockName by remember{mutableStateOf("")}
 var stockCategory by remember{mutableStateOf("CCTV Camera")}
 var stockBrand by remember{mutableStateOf("")}
 var stockModel by remember{mutableStateOf("")}
 var stockUnit by remember{mutableStateOf("Nos")}
 var stockQuantity by remember{mutableStateOf("0")}
 var stockReorder by remember{mutableStateOf("2")}
 var stockLocation by remember{mutableStateOf("Main Store")}
 var stockUnitCost by remember{mutableStateOf("0")}
 var stockSellingPrice by remember{mutableStateOf("0")}
 var stockSerialTracking by remember{mutableStateOf(false)}
 var stockMovementTarget by remember{mutableStateOf<JSONObject?>(null)}
 var stockMovementType by remember{mutableStateOf("receipt")}
 var stockMovementQuantity by remember{mutableStateOf("")}
 var stockMovementReference by remember{mutableStateOf("")}
 var stockMovementNotes by remember{mutableStateOf("")}
 var stockEditTarget by remember{mutableStateOf<JSONObject?>(null)}
 var stockEditName by remember{mutableStateOf("")}
 var stockEditCategory by remember{mutableStateOf("")}
 var stockEditBrand by remember{mutableStateOf("")}
 var stockEditModel by remember{mutableStateOf("")}
 var stockEditUnit by remember{mutableStateOf("Nos")}
 var stockEditReorder by remember{mutableStateOf("0")}
 var stockEditLocation by remember{mutableStateOf("")}
 var stockEditCost by remember{mutableStateOf("0")}
 var stockEditPrice by remember{mutableStateOf("0")}
 var equipmentCode by remember{mutableStateOf("")}
 var equipmentType by remember{mutableStateOf("CCTV Camera")}
 var equipmentTypeMenu by remember{mutableStateOf(false)}
 var equipmentBrand by remember{mutableStateOf("")}
 var equipmentModel by remember{mutableStateOf("")}
 var equipmentSerial by remember{mutableStateOf("")}
 var equipmentQuantity by remember{mutableStateOf("1")}
 var equipmentInstalledDate by remember{mutableStateOf(LocalDate.now().toString())}
 var equipmentNotes by remember{mutableStateOf("")}
 var equipmentEditTarget by remember{mutableStateOf<JSONObject?>(null)}
 var equipmentEditSerial by remember{mutableStateOf("")}
 var equipmentEditModel by remember{mutableStateOf("")}
 var equipmentEditStatus by remember{mutableStateOf("active")}
 var equipmentEditNotes by remember{mutableStateOf("")}
 val context=LocalContext.current
 var dateFormat by remember{mutableStateOf(context.getSharedPreferences("bizfox_preferences",android.content.Context.MODE_PRIVATE).getString("date_format","dd MMM yyyy")?:"dd MMM yyyy")}
 var notificationsEnabled by remember{mutableStateOf(context.getSharedPreferences("bizfox_preferences",android.content.Context.MODE_PRIVATE).getBoolean("notifications_enabled",true))}
 val scope= rememberCoroutineScope()
 fun requestFreshLocation(onResult:(Location?)->Unit){
  val manager=context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
  val fine=ContextCompat.checkSelfPermission(context,Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED
  val coarse=ContextCompat.checkSelfPermission(context,Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED
  if(!fine&&!coarse){onResult(null);return}
  val providers=listOf(LocationManager.GPS_PROVIDER,LocationManager.NETWORK_PROVIDER).filter{p->try{manager.isProviderEnabled(p)}catch(_:Exception){false}}
  if(providers.isEmpty()){onResult(null);return}
  val handler=Handler(Looper.getMainLooper());var best:Location?=null;var finished=false
  lateinit var listener:LocationListener
  fun finish(){if(finished)return;finished=true;try{manager.removeUpdates(listener)}catch(_:Exception){};handler.removeCallbacksAndMessages(null);onResult(best)}
  listener=object:LocationListener{
   override fun onLocationChanged(location:Location){val old=best;if(old==null||location.accuracy<old.accuracy)best=location;if(location.accuracy<=35f)finish()}
   override fun onProviderEnabled(provider:String){}
   override fun onProviderDisabled(provider:String){}
   @Deprecated("Deprecated in Android") override fun onStatusChanged(provider:String?,status:Int,extras:android.os.Bundle?){}
  }
  try{providers.forEach{p->manager.requestLocationUpdates(p,1000L,0f,listener,Looper.getMainLooper())};handler.postDelayed({finish()},20000L)}
  catch(_:Exception){try{manager.removeUpdates(listener)}catch(_:Exception){};handler.removeCallbacksAndMessages(null);onResult(null)}
 }
 fun captureCustomerLocation(){
  customerLocationStatus="Finding your location using GPS and network..."
  try{requestFreshLocation{location->
   if(location==null)customerLocationStatus="Location unavailable. Turn on Location in Android settings, allow precise location if possible, and try again."
   else{customerLatitude=location.latitude.toString();customerLongitude=location.longitude.toString();customerLocationStatus=if(location.accuracy>100f)"Location captured (approx. "+location.accuracy.toInt()+" m accuracy)." else "Current location captured."
    scope.launch{try{val a=withContext(kotlinx.coroutines.Dispatchers.IO){@Suppress("DEPRECATION") Geocoder(context,Locale.getDefault()).getFromLocation(location.latitude,location.longitude,1)?.firstOrNull()};if(a!=null){if(customerArea.isBlank())customerArea=listOfNotNull(a.subLocality,a.thoroughfare).distinct().joinToString(", ");if(customerCity.isBlank())customerCity=a.locality?:a.subAdminArea.orEmpty();if(customerState.isBlank())customerState=a.adminArea.orEmpty();if(customerPincode.isBlank())customerPincode=a.postalCode.orEmpty();if(customerCountry.isBlank())customerCountry=a.countryName.orEmpty()}}catch(_:Exception){}}
   }
  }}catch(e:SecurityException){customerLocationStatus="Location permission is required. Allow location access in Android settings."}catch(e:Exception){customerLocationStatus=e.message?: "Could not capture location."}
 }
 val customerLocationPermission=rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()){p->if(p[Manifest.permission.ACCESS_FINE_LOCATION]==true||p[Manifest.permission.ACCESS_COARSE_LOCATION]==true)captureCustomerLocation()else customerLocationStatus="Location permission denied. Manual address entry is available."}
 fun captureSiteLocation(){
  siteLocationStatus="Finding this worksite using GPS and network..."
  try{requestFreshLocation{location->
   if(location==null)siteLocationStatus="Location unavailable. Turn on Location in Android settings, allow precise location if possible, and try again."
   else{siteLatitude=location.latitude.toString();siteLongitude=location.longitude.toString();siteLocationStatus=if(location.accuracy>100f)"Location captured (approx. "+location.accuracy.toInt()+" m accuracy)." else "Current location captured."
    scope.launch{try{val address=withContext(kotlinx.coroutines.Dispatchers.IO){@Suppress("DEPRECATION") Geocoder(context,Locale.getDefault()).getFromLocation(location.latitude,location.longitude,1)?.firstOrNull()};if(address!=null){val line=listOfNotNull(address.featureName,address.subLocality,address.locality,address.subAdminArea,address.adminArea,address.postalCode).distinct().joinToString(", ");if(line.isNotBlank())siteAddress=line}}catch(_:Exception){}}
   }
  }}catch(e:SecurityException){siteLocationStatus="Location permission is required. Allow location access in Android settings."}catch(e:Exception){siteLocationStatus=e.message?: "Could not capture location."}
 }
 val siteLocationPermission=rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()){permissions->
  if(permissions[Manifest.permission.ACCESS_FINE_LOCATION]==true||permissions[Manifest.permission.ACCESS_COARSE_LOCATION]==true)captureSiteLocation()
  else siteLocationStatus="Location permission was not granted. You can still enter the address manually."
 }
 val notificationPermission=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){granted->if(!granted){notificationsEnabled=false;context.getSharedPreferences("bizfox_preferences",android.content.Context.MODE_PRIVATE).edit().putBoolean("notifications_enabled",false).apply();error="Android notification permission was not granted."}}
 val pdfLauncher=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")){uri:Uri?->
  val pending=pendingPdf
  if(uri!=null&&pending!=null){
   try{val output=context.contentResolver.openOutputStream(uri)?:throw IllegalStateException("Could not open the selected file.");output.use{it.write(buildDocumentPdf(pending.first,pending.second))};notice="PDF exported successfully."}
   catch(e:Exception){error=e.message?: "Could not export PDF."}
  }
  pendingPdf=null
 }
 val salaryPdfLauncher=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")){uri:Uri?->val payroll=pendingSalaryPdf;if(uri!=null&&payroll!=null){try{context.contentResolver.openOutputStream(uri)?.use{it.write(buildSalarySlipPdf(payroll,profileFullName.ifBlank{name}))}?:throw IllegalStateException("Could not save payslip.");notice="Salary slip exported successfully."}catch(e:Exception){error=e.message?:"Could not export salary slip."}};pendingSalaryPdf=null}
 val galleryPicker=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()){uri:Uri?->
  if(uri!=null){try{reportPhoto=context.contentResolver.openInputStream(uri)?.use{it.readBytes()};error=""}catch(e:Exception){error="Could not read selected image."}}
 }
 val expenseReceiptPicker=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()){uri:Uri?->if(uri!=null){try{val bytes=context.contentResolver.openInputStream(uri)?.use{it.readBytes()}?:throw IllegalStateException("Could not read receipt.");if(bytes.size>10*1024*1024)throw IllegalStateException("Receipt must be 10 MB or smaller.");expenseReceipt=bytes}catch(e:Exception){error=e.message?: "Could not select receipt."}}}
 val cameraPicker=rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()){bitmap:Bitmap?->
  if(bitmap!=null){val stream=ByteArrayOutputStream();bitmap.compress(Bitmap.CompressFormat.JPEG,88,stream);reportPhoto=stream.toByteArray();error=""}
 }
 val avatarPicker=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()){uri:Uri?->
  if(uri!=null){
   try{
    val bytes=context.contentResolver.openInputStream(uri)?.use{it.readBytes()}?:throw IllegalStateException("Could not read selected photo.")
    if(bytes.size>5*1024*1024)throw IllegalStateException("Profile photo must be 5 MB or smaller.")
    val mime=context.contentResolver.getType(uri)?: "image/jpeg"
    if(mime !in listOf("image/jpeg","image/png","image/webp"))throw IllegalStateException("Choose a JPG, PNG or WEBP image.")
    profilePhotoBytes=bytes
    val s=session?:throw IllegalStateException("Please sign in again.")
    loading=true;error="";notice=""
    scope.launch{
     try{
      val path=s.userId+"/"+System.currentTimeMillis()+"_profile."+when(mime){"image/png"->"png";"image/webp"->"webp";else->"jpg"}
      api.uploadFile("profile-photos",path,bytes,mime,s)
      api.updateMyProfile(profileFullName,profilePhone,path,s)
      profileAvatarPath=path
      profileAvatarUrl=api.createSignedDownloadUrl("profile-photos",path,3600,s)
      notice="Profile photo updated."
     }catch(e:Exception){error=e.message?: "Profile photo upload failed."}
     loading=false
    }
   }catch(e:Exception){error=e.message?: "Could not select profile photo."}
  }
 }
 val documentPicker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){uri:Uri?->
  if(uri!=null){val s=session;if(s!=null){loading=true;error="";notice="";scope.launch{
   try{
    val bytes=context.contentResolver.openInputStream(uri)?.use{it.readBytes()}?:throw IllegalStateException("Could not read selected file.")
    if(bytes.isEmpty())throw IllegalStateException("The selected file is empty.")
    val mime=context.contentResolver.getType(uri)?:"application/octet-stream"
    var fileName=uri.lastPathSegment?.substringAfterLast('/')?.substringAfterLast(':')?:"document"
    context.contentResolver.query(uri,null,null,null,null)?.use{cursor->if(cursor.moveToFirst()){val ix=cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);if(ix>=0)fileName=cursor.getString(ix)?:fileName}}
    val org=api.organizationId(s);val safeName=fileName.replace(Regex("[^A-Za-z0-9._-]"),"_").take(100).ifBlank{"document"}
    val path=org+"/"+s.userId+"/"+System.currentTimeMillis()+"_"+safeName
    api.uploadFile("office-documents",path,bytes,mime,s)
    api.registerMediaFile(org,"office-documents",path,fileName,mime,bytes.size.toLong(),"office_document",null,s)
    notice="Document uploaded successfully.";rows=api.loadWorkspace(s,"Documents",role)
   }catch(e:Exception){error=e.message?:"Document upload failed."};loading=false
  }}}
 }
 var assignTarget by remember{mutableStateOf<JSONObject?>(null)}
 var employeeRows by remember{mutableStateOf(listOf<JSONObject>())}
 var assignSelected by remember{mutableStateOf("")}
 val drawerState= rememberDrawerState(DrawerValue.Closed)


 fun versionParts(value:String)=value.trim().removePrefix("v").split(".").map{it.toIntOrNull()?:0}
 fun isNewerVersion(remote:String,current:String):Boolean{
  val a=versionParts(remote);val b=versionParts(current)
  for(i in 0 until maxOf(a.size,b.size)){val x=a.getOrElse(i){0};val y=b.getOrElse(i){0};if(x!=y)return x>y}
  return false
 }
 fun checkForAppUpdate(){
  if(updateBusy)return
  updateBusy=true;updateStatus="Checking GitHub for the latest signed release..."
  scope.launch{
   try{
    val result=withContext(Dispatchers.IO){
     val request=Request.Builder().url("https://api.github.com/repos/digitalfoxstudios/biz-fox-erp/releases/latest").header("Accept","application/vnd.github+json").build()
     OkHttpClient().newCall(request).execute().use{response->
      if(!response.isSuccessful)throw IllegalStateException("Update check failed (HTTP "+response.code+").")
      val json=JSONObject(response.body?.string().orEmpty())
      val tag=json.optString("tag_name").removePrefix("v")
      val assets=json.optJSONArray("assets")?:JSONArray()
      var apk=""
      for(i in 0 until assets.length()){val item=assets.optJSONObject(i)?:continue;if(item.optString("name")=="biz-fox-erp.apk"){apk=item.optString("browser_download_url");break}}
      Pair(tag,apk)
     }
    }
    latestVersion=result.first;latestApkUrl=result.second
    updateAvailable=isNewerVersion(latestVersion,BuildConfig.VERSION_NAME)&&latestApkUrl.isNotBlank()
    updateStatus=when{
     latestVersion.isBlank()->"Could not identify the latest app version."
     latestApkUrl.isBlank()->"Latest release found, but its APK asset is missing."
     updateAvailable->"Version "+latestVersion+" is available. Your data remains on the device/server during an in-place update."
     else->"You are using the latest version ( "+BuildConfig.VERSION_NAME+" )."
    }
   }catch(e:Exception){updateStatus=e.message?: "Could not check for updates."}
   updateBusy=false
  }
 }
 fun downloadAndInstallAppUpdate(){
  if(updateBusy||latestApkUrl.isBlank())return
  updateBusy=true;updateStatus="Preparing secure APK download..."
  scope.launch{
   try{
    val manager=context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    val request=DownloadManager.Request(Uri.parse(latestApkUrl))
     .setTitle("Biz FOX ERP "+latestVersion)
     .setDescription("Downloading the official signed app update")
     .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
     .setMimeType("application/vnd.android.package-archive")
     .setDestinationInExternalFilesDir(context,Environment.DIRECTORY_DOWNLOADS,"biz-fox-erp-update.apk")
    val id=manager.enqueue(request);updateDownloadId=id;updateStatus="Downloading version "+latestVersion+"..."
    val completed=withContext(Dispatchers.IO){
     var finished=false;var uri:Uri?=null;var failure=""
     while(!finished){
      val query=DownloadManager.Query().setFilterById(id)
      manager.query(query).use{cursor->
       if(cursor!=null&&cursor.moveToFirst()){
        when(cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))){
         DownloadManager.STATUS_SUCCESSFUL->{uri=manager.getUriForDownloadedFile(id);finished=true}
         DownloadManager.STATUS_FAILED->{failure="APK download failed (code "+cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON))+").";finished=true}
        }
       }else{failure="APK download could not be found.";finished=true}
      }
      if(!finished)delay(1000)
     }
     if(failure.isNotBlank())throw IllegalStateException(failure)
     uri?:throw IllegalStateException("Downloaded APK could not be opened.")
    }
    updateBusy=false
    val canInstall=Build.VERSION.SDK_INT<26||context.packageManager.canRequestPackageInstalls()
    if(!canInstall){
     updateStatus="Download complete. Allow Biz FOX ERP to install updates, then tap Install update again."
     context.startActivity(Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+context.packageName)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
     return@launch
    }
    val install=Intent(Intent.ACTION_VIEW).setDataAndType(completed,"application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(install)
    updateStatus="APK downloaded. Android installer opened; confirm the update to finish."
   }catch(e:Exception){updateStatus=e.message?: "Could not download or install the update."}
   updateBusy=false
  }
 }
 fun load(target:String=page){
  if(target=="Chat"){loading=false;return}
  if(target=="My Details"){val s=session?:return;loading=true;scope.launch{try{val p=api.loadMyCustomerProfile(s);customerName=p.optString("customer_name");customerPhone=p.optString("phone");customerContactPerson=p.optString("contact_person");customerEmail=p.optString("email");customerGstin=p.optString("gstin");customerFlat=p.optString("flat_number");customerFloor=p.optString("floor_number");customerBuilding=p.optString("building_name");customerStreet=p.optString("street");customerArea=p.optString("area");customerLandmark=p.optString("landmark");customerCity=p.optString("city");customerState=p.optString("state");customerPincode=p.optString("pincode");customerCountry=p.optString("country").ifBlank{"India"};customerLatitude=p.optString("latitude").takeUnless{it=="null"}.orEmpty();customerLongitude=p.optString("longitude").takeUnless{it=="null"}.orEmpty();shippingAddress=p.optString("shipping_address");billingAddress=p.optString("billing_address");sameAddress=shippingAddress.isBlank()||shippingAddress==billingAddress;customerLocationStatus=billingAddress;error=""}catch(e:Exception){error=e.message?: "Could not load customer details."};loading=false};return}
  if(target=="Profile"){val s=session?:return;loading=true;scope.launch{try{val p=api.loadMyProfile(s);profileFullName=p.optString("full_name").ifBlank{name};profilePhone=p.optString("phone");profileAvatarPath=p.optString("avatar_path");profileAvatarUrl=if(profileAvatarPath.isNotBlank())api.createSignedDownloadUrl("profile-photos",profileAvatarPath,3600,s) else "";error=""}catch(e:Exception){error=e.message?: "Could not load profile."};loading=false};return}
  if(target=="Company Profile"){val s=session?:return;loading=true;scope.launch{try{
   val org=api.loadWorkspace(s,"Company Profile",role).firstOrNull()?:throw IllegalStateException("Company profile not found.")
   companyProfileName=org.optString("name");companyProfilePhone=org.optString("phone");companyProfileEmail=org.optString("email");companyProfileWebsite=org.optString("website");companyProfileGst=org.optString("gst_number");companyProfilePan=org.optString("pan_number");companyProfileAddress=org.optString("address");companyProfileCity=org.optString("city");companyProfileState=org.optString("state");companyProfilePincode=org.optString("pincode");companyProfileCountry=org.optString("country").ifBlank{"India"};companyProfileSupportPhone=org.optString("support_phone");companyProfileSupportEmail=org.optString("support_email");companyProfileLogoUrl=org.optString("logo_url");companyProfileBankName=org.optString("bank_name");companyProfileBankAccountName=org.optString("bank_account_name");companyProfileBankAccountNumber=org.optString("bank_account_number");companyProfileBankIfsc=org.optString("bank_ifsc");companyProfileBankBranch=org.optString("bank_branch")
   val settings=api.loadCompanyDocumentSettings(s)?.optJSONObject("settings")?:JSONObject();val terms=settings.optJSONObject("terms")?:JSONObject()
   companyAmcTerms=terms.optString("amc_agreement");companyQuotationTerms=terms.optString("quotation");companyInvoiceTerms=terms.optString("invoice");companyServiceReportTerms=terms.optString("service_report");error=""
  }catch(e:Exception){error=e.message?: "Could not load company profile."};loading=false};return}
  val s=session?:return
  if(target=="Work Sites"){loading=true;scope.launch{try{siteRows=api.loadCustomerSites(s,role);rows=siteRows;error=""}catch(e:Exception){error=e.message?: "Could not load work sites."};loading=false};return}
  loading=true
  scope.launch{
   try{rows=api.loadWorkspace(s,target,role);error=""}
   catch(e:Exception){error=e.message?: "Could not load records"}
   loading=false
  }
 }

 LaunchedEffect(Unit){delay(3000);showSplash=false}

 LaunchedEffect(session?.accessToken){
  val s=session
  if(s!=null){
   loading=true
   try{val resolved=api.resolveRole(s);role=resolved.first;name=resolved.second;page="Dashboard";rows=api.loadWorkspace(s,page,role);unreadChatCount=api.countUnreadChatMessages(s);try{val p=api.loadMyProfile(s);profileFullName=p.optString("full_name").ifBlank{name};profilePhone=p.optString("phone");profileAvatarPath=p.optString("avatar_path");profileAvatarUrl=if(profileAvatarPath.isNotBlank())api.createSignedDownloadUrl("profile-photos",profileAvatarPath,3600,s) else ""}catch(_:Exception){profileFullName=name}}
   catch(e:Exception){error=e.message?: "Session expired";api.clearSession();session=null}
   loading=false
  }
 }

 if(showSplash){
  Box(Modifier.fillMaxSize().background(Navy),contentAlignment=Alignment.Center){
   Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
    Image(painter=painterResource(R.drawable.biz_fox_logo),contentDescription="Biz FOX ERP",modifier=Modifier.size(142.dp).clip(CircleShape))
    Spacer(Modifier.height(22.dp))
    Text("BIZ FOX",color=Color.White,fontWeight=FontWeight.ExtraBold,letterSpacing=3.sp,style=MaterialTheme.typography.headlineMedium)
    Text("ERP",color=Orange,fontWeight=FontWeight.Bold,letterSpacing=5.sp,style=MaterialTheme.typography.titleLarge)
    Spacer(Modifier.height(14.dp))
    Text("BUSINESS MANAGEMENT, SIMPLIFIED",color=Color(0xFFCFD8E5),letterSpacing=1.3.sp,style=MaterialTheme.typography.labelSmall)
    Spacer(Modifier.height(30.dp))
    CircularProgressIndicator(Modifier.size(22.dp),color=Orange,strokeWidth=2.dp)
   }
  }
 }else if(session==null){
  Box(Modifier.fillMaxSize().background(Navy).padding(14.dp),contentAlignment=Alignment.Center){
   Column(Modifier.fillMaxWidth().widthIn(max=480.dp).background(Color.White,RoundedCornerShape(28.dp)).padding(horizontal=22.dp,vertical=24.dp).verticalScroll(androidx.compose.foundation.rememberScrollState()),horizontalAlignment=Alignment.CenterHorizontally){
    Image(painter=painterResource(R.drawable.biz_fox_logo),contentDescription="Biz FOX ERP logo",modifier=Modifier.size(86.dp).clip(CircleShape))
    Spacer(Modifier.height(10.dp))
    Text("BIZ FOX ERP",color=Navy,fontWeight=FontWeight.ExtraBold,letterSpacing=1.8.sp,style=MaterialTheme.typography.headlineSmall)
    Text("Your business. One connected workspace.",color=Color(0xFF738096),style=MaterialTheme.typography.bodySmall)
    Spacer(Modifier.height(20.dp))
   if(!registerMode){
    Text("Sign in to your workspace",color=Color.Gray)
    Spacer(Modifier.height(22.dp))
    OutlinedTextField(identity,{identity=it},label={Text("Username or email")},singleLine=true,modifier=Modifier.fillMaxWidth())
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(password,{password=it},label={Text("Password")},singleLine=true,visualTransformation=PasswordVisualTransformation(),modifier=Modifier.fillMaxWidth())
    if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error,modifier=Modifier.padding(top=10.dp))
    Spacer(Modifier.height(18.dp))
    Button(onClick={loading=true;error="";scope.launch{try{session=api.signIn(identity.trim(),password);password=""}catch(e:Exception){error=e.message?: "Sign-in failed"};loading=false}},enabled=!loading&&identity.isNotBlank()&&password.isNotBlank(),modifier=Modifier.fillMaxWidth().height(52.dp),shape=RoundedCornerShape(14.dp)){
     if(loading)CircularProgressIndicator(Modifier.size(20.dp),color=Color.White)else Text("Sign in securely")
    }
    TextButton(onClick={registerMode=true;error="";notice=""},modifier=Modifier.fillMaxWidth()){Text("Register a company")}
    Text("Use your existing Biz FOX username and password.",color=Color.Gray,style=MaterialTheme.typography.bodySmall)
   }else{
    Text("Register your company",color=Navy,style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold)
    Text("Create the single company workspace and its first administrator.",color=Color.Gray,style=MaterialTheme.typography.bodySmall)
    Spacer(Modifier.height(14.dp))
    OutlinedTextField(companyName,{companyName=it;if(companySlug.isBlank())companySlug=it.lowercase().trim().replace(Regex("[^a-z0-9]+"),"-").trim('-')},label={Text("Company name")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(companySlug,{companySlug=it.lowercase().trim().replace(Regex("[^a-z0-9-]+"),"").trim('-')},label={Text("Company ID")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(adminName,{adminName=it},label={Text("Administrator full name")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(adminUsername,{adminUsername=it},label={Text("Admin username")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(adminPassword,{adminPassword=it},label={Text("Admin password")},singleLine=true,visualTransformation=PasswordVisualTransformation(),modifier=Modifier.fillMaxWidth())
    OutlinedTextField(confirmPassword,{confirmPassword=it},label={Text("Confirm password")},singleLine=true,visualTransformation=PasswordVisualTransformation(),modifier=Modifier.fillMaxWidth())
    if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error,modifier=Modifier.padding(top=8.dp))
    if(notice.isNotBlank())Text(notice,color=Color(0xFF237447),modifier=Modifier.padding(top=8.dp))
    Spacer(Modifier.height(12.dp))
    Button(onClick={
     if(adminPassword!=confirmPassword){error="Passwords do not match.";return@Button}
     if(companyName.trim().length<2||companySlug.isBlank()||adminName.trim().length<2||adminUsername.trim().length<3||adminPassword.length<8){error="Complete all fields. Password must be at least 8 characters.";return@Button}
     loading=true;error="";notice=""
     scope.launch{try{api.registerCompany(companyName,companySlug,adminName,adminUsername,adminPassword);notice="Company registration submitted. Sign in with your admin username.";registerMode=false;identity=adminUsername;companyName="";companySlug="";adminName="";adminUsername="";adminPassword="";confirmPassword=""}catch(e:Exception){error=e.message?: "Company registration failed."};loading=false}
    },enabled=!loading,modifier=Modifier.fillMaxWidth().height(50.dp)){
     if(loading)CircularProgressIndicator(Modifier.size(20.dp),color=Color.White)else Text("Register company")
    }
    TextButton(onClick={registerMode=false;error=""},modifier=Modifier.fillMaxWidth()){Text("Back to sign in")}
   }
  }
  }
 }else{
  val menu=when(role){
"admin"->listOf("Dashboard","Tasks & Work","Complaints","Employees","Customers","Work Sites","Equipment Register","Inventory","Company Profile","AMC & Warranty","Service Visits","Attendance","Leave Requests","Salary Management","Salary Payments","Quotations","Invoices","Reports","Documents","Profile","Chat","Expenses","Expense Reports")
"staff"->listOf("Dashboard","My Tasks","My Service Visits","Equipment Register","Complaints","Customers","My Reports","Expenses","Expense Reports","Attendance","Leave Requests","Salary","Documents","Profile","Chat")
   else->listOf("Dashboard","My Details","My Complaints","Work Sites","Equipment Register","AMC & Warranty","Quotations","Invoices","Profile","Chat")
  }
  ModalNavigationDrawer(
   drawerState=drawerState,
   gesturesEnabled=true,
   drawerContent={
    ModalDrawerSheet(drawerContainerColor=Color(0xFFF9FAFC),drawerShape=RoundedCornerShape(topEnd=24.dp,bottomEnd=24.dp)){
     Column(Modifier.fillMaxSize().verticalScroll(androidx.compose.foundation.rememberScrollState())){
     Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF07529A),Color(0xFF102D52),Navy))).padding(horizontal=20.dp,vertical=24.dp)){
      Image(painter=painterResource(R.drawable.biz_fox_logo),contentDescription="Biz FOX ERP logo",modifier=Modifier.size(66.dp).clip(CircleShape))
      Spacer(Modifier.height(14.dp))
      Text("BIZ FOX",color=Color.White,fontWeight=FontWeight.ExtraBold,letterSpacing=2.sp,style=MaterialTheme.typography.titleLarge)
      Text("ENTERPRISE RESOURCE PLANNING",color=Color(0xFFD7DFEA),style=MaterialTheme.typography.labelSmall,letterSpacing=1.sp)
      Spacer(Modifier.height(18.dp))
      Text(name,color=Color.White,fontWeight=FontWeight.SemiBold)
      Text(role.replaceFirstChar{it.uppercase()}+" workspace",color=Color(0xFFCAD3DF),style=MaterialTheme.typography.bodySmall)
     }
     Spacer(Modifier.height(14.dp))
     Text("WORKSPACE",modifier=Modifier.padding(start=20.dp,bottom=8.dp),color=Color(0xFF7A8798),style=MaterialTheme.typography.labelSmall,fontWeight=FontWeight.Bold,letterSpacing=1.2.sp)
     menu.forEach{item->
      val navIcon=when(item){
       "Dashboard"->Icons.Default.Dashboard
       "Tasks & Work","My Tasks"->Icons.Default.Assignment
       "Complaints","My Complaints"->Icons.Default.SupportAgent
       "Employees"->Icons.Default.Groups
       "Customers"->Icons.Default.People
       "Work Sites"->Icons.Default.LocationOn
       "AMC & Warranty"->Icons.Default.VerifiedUser
       "Service Visits","My Service Visits"->Icons.Default.EventNote
       "Inventory"->Icons.Default.Inventory2
       "Company Profile"->Icons.Default.Business
       "Equipment Register"->Icons.Default.Videocam
       "Attendance"->Icons.Default.EventAvailable
       "Quotations"->Icons.Default.RequestQuote
       "Invoices"->Icons.Default.ReceiptLong
       "Reports","My Reports"->Icons.Default.Analytics
       "Documents"->Icons.Default.FolderOpen
       "Chat"->Icons.Default.Chat
       "Profile"->Icons.Default.AccountCircle
       else->Icons.Default.Folder
      }
      NavigationDrawerItem(
       icon={Icon(navIcon,contentDescription=null)},
       label={Text(if(item=="Chat"&&unreadChatCount>0)"Chat · "+unreadChatCount else item,fontWeight=if(page==item)FontWeight.SemiBold else FontWeight.Medium)},
       selected=page==item,
       onClick={page=item;createMode="";scope.launch{drawerState.close();if(item=="Chat"){try{unreadChatCount=api.countUnreadChatMessages(session!!)}catch(_:Exception){}}};load(item)},
       modifier=Modifier.padding(horizontal=12.dp,vertical=3.dp),
       shape=RoundedCornerShape(14.dp),
       colors=NavigationDrawerItemDefaults.colors(
        selectedContainerColor=Color(0xFFFFEAD5),
        selectedIconColor=Orange,
        selectedTextColor=Navy,
        unselectedIconColor=Color(0xFF66758A),
        unselectedTextColor=Navy
       )
      )
     }
     Spacer(Modifier.height(12.dp))
     Divider(Modifier.padding(horizontal=18.dp),color=Color(0xFFE5E9EF))
     NavigationDrawerItem(
      icon={Icon(Icons.Default.Settings,contentDescription=null)},
      label={Text("App settings")},
      selected=false,onClick={scope.launch{drawerState.close()};page="App settings";load("App settings")},
      modifier=Modifier.padding(horizontal=12.dp,vertical=6.dp)
     )
     NavigationDrawerItem(
      icon={Icon(Icons.Default.Logout,contentDescription=null)},
      label={Text("Sign out")},
      selected=false,onClick={showProfilePanel=true;scope.launch{drawerState.close()}},
      modifier=Modifier.padding(horizontal=12.dp,vertical=6.dp)
     )
     Spacer(Modifier.height(14.dp))
     Text("Biz FOX ERP  ·  v"+BuildConfig.VERSION_NAME,modifier=Modifier.align(Alignment.CenterHorizontally).padding(bottom=16.dp),color=Color.Gray,style=MaterialTheme.typography.labelSmall)
     }
    }
   }
  ){
  Column(Modifier.fillMaxSize().background(Canvas)){
   Row(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(Color(0xFF073A70),Color(0xFF102D52),Navy))).padding(horizontal=12.dp,vertical=12.dp),verticalAlignment=Alignment.CenterVertically){
    IconButton(onClick={scope.launch{drawerState.open()}}){Icon(Icons.Default.Menu,contentDescription="Open navigation menu",tint=Color.White)}
    Column(Modifier.weight(1f)){
     Text("BIZ FOX ERP",color=Color(0xFFFFB15C),fontWeight=FontWeight.Bold,letterSpacing=1.4.sp,style=MaterialTheme.typography.labelLarge)
     Text(page,color=Color.White,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
    }
    IconButton(onClick={load()}){Icon(Icons.Default.Refresh,contentDescription="Refresh",tint=Color.White)}
    IconButton(onClick={showProfilePanel=true},modifier=Modifier.size(48.dp)){Box(Modifier.size(38.dp).clip(CircleShape).background(Color(0xFFFFEAD5)),contentAlignment=Alignment.Center){if(profileAvatarUrl.isNotBlank())AsyncImage(model=profileAvatarUrl,contentDescription="Open profile details",modifier=Modifier.fillMaxSize().clip(CircleShape)) else Icon(Icons.Default.AccountCircle,contentDescription="Open profile details",tint=Orange,modifier=Modifier.size(32.dp))}}
   }
   if(loading)LinearProgressIndicator(Modifier.fillMaxWidth(),color=Orange)
   if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error,modifier=Modifier.padding(horizontal=16.dp,vertical=8.dp))
   if(notice.isNotBlank())Text(notice,color=Color(0xFF237447),modifier=Modifier.padding(horizontal=16.dp,vertical=8.dp))
   if(createMode.isNotBlank()){
    Column(Modifier.fillMaxSize().padding(16.dp).background(Color.White,RoundedCornerShape(16.dp)).padding(16.dp).verticalScroll(androidx.compose.foundation.rememberScrollState())){
     Text(when(createMode){"task"->"Create task";"employee"->"Add employee";"customer"->"Customer onboarding";"site"->"Add work site";"amc"->"New AMC / warranty contract";"stock"->"Add inventory item";"equipment"->"Register installed equipment";else->"New complaint"},color=Navy,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
     Spacer(Modifier.height(12.dp))
     if(createMode=="customer"){
      Text("CUSTOMER ACCOUNT",color=Teal,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelLarge)
      Text("Create the customer login. The customer will complete their own contact information and address after signing in.",color=Color(0xFF66758A),style=MaterialTheme.typography.bodySmall)
      OutlinedTextField(customerName,{customerName=it},label={Text("Customer / company name *")},singleLine=true,modifier=Modifier.fillMaxWidth())
      Divider()
      Text("CUSTOMER PORTAL LOGIN",color=Blue,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelLarge)
      OutlinedTextField(customerUsername,{customerUsername=it.lowercase().filter{ch->ch.isLetterOrDigit()||ch=='.'||ch=='_'||ch=='-'}},label={Text("Customer username *")},singleLine=true,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(customerPassword,{customerPassword=it},label={Text("Temporary password (minimum 10 characters) *")},singleLine=true,visualTransformation=PasswordVisualTransformation(),modifier=Modifier.fillMaxWidth())
      Text("Share these login details securely. The customer should sign in and complete My Details, including their map location and full address.",color=Color(0xFF66758A),style=MaterialTheme.typography.bodySmall)
     }else if(createMode=="site"){
      if(role=="admin"){
       Text("Select customer",color=Navy,fontWeight=FontWeight.SemiBold)
       customerOptions.forEach{customer->Row(verticalAlignment=Alignment.CenterVertically){RadioButton(selected=selectedCustomerId==customer.optString("id"),onClick={selectedCustomerId=customer.optString("id")});Text(customer.optString("customer_name"))}}
      }
      OutlinedTextField(siteName,{siteName=it},label={Text("Site name (e.g. Factory, Branch 1)")},singleLine=true,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(siteAddress,{siteAddress=it},label={Text("Full work site address")},minLines=3,modifier=Modifier.fillMaxWidth())
      Divider()
      Text("WORKSITE DETAILS",color=Teal,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelLarge)
      Text("These details belong to this location only. They do not change the customer's registered account contact.",color=Color(0xFF66758A),style=MaterialTheme.typography.bodySmall)
      OutlinedTextField(siteContactPerson,{siteContactPerson=it},label={Text("Site contact person name")},singleLine=true,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(siteContactPhone,{siteContactPhone=it},label={Text("Site contact mobile number")},singleLine=true,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(siteContactDesignation,{siteContactDesignation=it},label={Text("Site contact designation (optional)")},singleLine=true,modifier=Modifier.fillMaxWidth())
      Divider()
      Text("SITE LOCATION",color=Blue,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelLarge)
      Text("Location access is requested only when you tap the button. GPS is used to capture this site's coordinates and suggest its address.",color=Color(0xFF66758A),style=MaterialTheme.typography.bodySmall)
      OutlinedButton(onClick={
       val fine=ContextCompat.checkSelfPermission(context,Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED
       val coarse=ContextCompat.checkSelfPermission(context,Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED
       if(fine||coarse)captureSiteLocation() else siteLocationPermission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION))
      },modifier=Modifier.fillMaxWidth()){
       Icon(Icons.Default.MyLocation,null);Spacer(Modifier.width(8.dp));Text("Capture current GPS location")
      }
      if(siteLocationStatus.isNotBlank())Text(siteLocationStatus,color=if(siteLatitude.isNotBlank())Teal else Color(0xFF8A5B22),style=MaterialTheme.typography.bodySmall)
      OutlinedTextField(siteLatitude,{siteLatitude=it},label={Text("Latitude")},singleLine=true,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(siteLongitude,{siteLongitude=it},label={Text("Longitude")},singleLine=true,modifier=Modifier.fillMaxWidth())
      if(siteLatitude.toDoubleOrNull()!=null&&siteLongitude.toDoubleOrNull()!=null)TextButton(onClick={
       val uri=Uri.parse("geo:${siteLatitude},${siteLongitude}?q=${siteLatitude},${siteLongitude}("+Uri.encode(siteName.ifBlank{"Work site"})+")")
       context.startActivity(Intent(Intent.ACTION_VIEW,uri))
      },modifier=Modifier.fillMaxWidth()){Icon(Icons.Default.Map,null);Spacer(Modifier.width(6.dp));Text("Preview location in Maps")}
      OutlinedTextField(siteNotes,{siteNotes=it},label={Text("Access instructions / notes (optional)")},minLines=2,modifier=Modifier.fillMaxWidth())
      Text("One customer can have multiple independently managed work sites.",color=Color.Gray,style=MaterialTheme.typography.bodySmall)
     }else if(createMode=="quotation"||createMode=="invoice"){
      Text("Select customer",fontWeight=FontWeight.SemiBold,color=Navy)
      if(customerOptions.isEmpty())Text("No customers found. Add a customer first.",color=Color.Gray)
      customerOptions.forEach{customer->
       Row(Modifier.fillMaxWidth().padding(vertical=4.dp),verticalAlignment=Alignment.CenterVertically){
        RadioButton(selected=selectedCustomerId==customer.optString("id"),onClick={selectedCustomerId=customer.optString("id")})
        Column{Text(customer.optString("customer_name"),fontWeight=FontWeight.SemiBold);if(customer.optString("phone").isNotBlank())Text(customer.optString("phone"),color=Color.Gray,style=MaterialTheme.typography.bodySmall)}
       }
      }
      Divider()
      OutlinedTextField(documentItem,{documentItem=it},label={Text("Item / service description")},modifier=Modifier.fillMaxWidth(),minLines=2)
      OutlinedTextField(documentQuantity,{documentQuantity=it.filter{ch->ch.isDigit()||ch=='.'}},label={Text("Quantity")},singleLine=true,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(documentRate,{documentRate=it.filter{ch->ch.isDigit()||ch=='.'}},label={Text("Rate per unit (₹)")},singleLine=true,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(documentDiscount,{documentDiscount=it.filter{ch->ch.isDigit()||ch=='.'}},label={Text("Discount (₹)")},singleLine=true,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(documentTax,{documentTax=it.filter{ch->ch.isDigit()||ch=='.'}},label={Text("Tax (%)")},singleLine=true,modifier=Modifier.fillMaxWidth())
      val qty=documentQuantity.toDoubleOrNull()?:0.0
      val rate=documentRate.toDoubleOrNull()?:0.0
      val disc=documentDiscount.toDoubleOrNull()?:0.0
      val tax=documentTax.toDoubleOrNull()?:0.0
      val subtotal=qty*rate
      val taxable=(subtotal-disc).coerceAtLeast(0.0)
      val taxAmount=taxable*tax/100.0
      Text("Subtotal: ₹%.2f   Tax: ₹%.2f   Total: ₹%.2f".format(subtotal,taxAmount,taxable+taxAmount),color=Navy,fontWeight=FontWeight.SemiBold)
     }else if(createMode=="amc"){
      Text("CUSTOMER AND COVERED SITE",color=Teal,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelLarge)
      if(customerOptions.isEmpty())Text("No customers available. Add a customer first.",color=Orange)
      customerOptions.forEach{customer->Row(Modifier.fillMaxWidth().clickable{selectedCustomerId=customer.optString("id");selectedSiteId=""}.padding(vertical=4.dp),verticalAlignment=Alignment.CenterVertically){RadioButton(selected=selectedCustomerId==customer.optString("id"),onClick={selectedCustomerId=customer.optString("id");selectedSiteId=""});Column{Text(customer.optString("customer_name"),color=Navy,fontWeight=FontWeight.SemiBold);Text(customer.optString("phone"),color=Color.Gray,style=MaterialTheme.typography.bodySmall)}}}
      if(selectedCustomerId.isNotBlank()){
       Text("Covered work site (optional)",color=Navy,fontWeight=FontWeight.SemiBold)
       Row(Modifier.fillMaxWidth().clickable{selectedSiteId=""},verticalAlignment=Alignment.CenterVertically){RadioButton(selected=selectedSiteId.isBlank(),onClick={selectedSiteId=""});Text("All / customer-wide locations")}
       siteRows.filter{it.optString("customer_id")==selectedCustomerId}.forEach{site->Row(Modifier.fillMaxWidth().clickable{selectedSiteId=site.optString("id")}.padding(vertical=4.dp),verticalAlignment=Alignment.CenterVertically){RadioButton(selected=selectedSiteId==site.optString("id"),onClick={selectedSiteId=site.optString("id")});Column{Text(site.optString("site_name"),color=Navy,fontWeight=FontWeight.SemiBold);Text(site.optString("site_address"),color=Color.Gray,style=MaterialTheme.typography.bodySmall)}}}
      }
      Divider()
      Text("SERVICE CONTRACT",color=Blue,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelLarge)
      Box{OutlinedButton(onClick={amcTypeMenu=true},modifier=Modifier.fillMaxWidth()){Text("Type: "+amcContractType,modifier=Modifier.weight(1f));Icon(Icons.Default.ArrowDropDown,null)};DropdownMenu(expanded=amcTypeMenu,onDismissRequest={amcTypeMenu=false}){listOf("AMC","Warranty","After-sales service").forEach{v->DropdownMenuItem(text={Text(v)},onClick={amcTypeMenu=false;amcContractType=v})}}}
      OutlinedTextField(amcAmount,{amcAmount=it.filter{ch->ch.isDigit()||ch=='.'}},label={Text(if(amcContractType=="AMC")"Annual AMC value (₹)" else "Service value (₹)")},singleLine=true,modifier=Modifier.fillMaxWidth(),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal))
      if(amcContractType=="AMC"){
       Box{OutlinedButton(onClick={amcFrequencyMenu=true},modifier=Modifier.fillMaxWidth()){Text("Preventive visit frequency: "+amcFrequency,modifier=Modifier.weight(1f));Icon(Icons.Default.ArrowDropDown,null)};DropdownMenu(expanded=amcFrequencyMenu,onDismissRequest={amcFrequencyMenu=false}){listOf("Monthly","Quarterly","Half-yearly","Annual","On call").forEach{v->DropdownMenuItem(text={Text(v)},onClick={amcFrequencyMenu=false;amcFrequency=v})}}}
       Text("Approval date becomes the AMC start date. Completion date is calculated on the same calendar date one year later.",color=Teal,style=MaterialTheme.typography.bodySmall)
      }else{
       OutlinedTextField(amcWarrantyStartDate,{amcWarrantyStartDate=it},label={Text("Installation / commissioning date (YYYY-MM-DD)")},singleLine=true,modifier=Modifier.fillMaxWidth())
       Text("One-year after-sales service is calculated from the installation date.",color=Teal,style=MaterialTheme.typography.bodySmall)
      }
      OutlinedTextField(amcEquipment,{amcEquipment=it},label={Text("Installed equipment summary (CCTV / DVR / NVR / automation)")},minLines=2,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(amcScope,{amcScope=it},label={Text("Scope of work")},minLines=3,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(amcCoverage,{amcCoverage=it},label={Text("Covered equipment / services")},minLines=3,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(amcExclusions,{amcExclusions=it},label={Text("Exclusions")},minLines=2,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(amcTerms,{amcTerms=it},label={Text("Terms and conditions")},minLines=3,modifier=Modifier.fillMaxWidth())
     }else if(createMode=="stock"){
      Text("INVENTORY ITEM",color=Teal,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelLarge)
      OutlinedTextField(stockCode,{stockCode=it.uppercase()},label={Text("Item code / SKU *")},singleLine=true,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(stockName,{stockName=it},label={Text("Item name *")},singleLine=true,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(stockCategory,{stockCategory=it},label={Text("Category (CCTV / networking / automation)")},singleLine=true,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(stockBrand,{stockBrand=it},label={Text("Brand")},singleLine=true,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(stockModel,{stockModel=it},label={Text("Model / specification")},singleLine=true,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(stockUnit,{stockUnit=it},label={Text("Unit (Nos / Meter / Box / Set)")},singleLine=true,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(stockQuantity,{stockQuantity=it.filter{ch->ch.isDigit()||ch=='.'}},label={Text("Opening quantity")},singleLine=true,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(stockReorder,{stockReorder=it.filter{ch->ch.isDigit()||ch=='.'}},label={Text("Low-stock alert level")},singleLine=true,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(stockLocation,{stockLocation=it},label={Text("Store / rack location")},singleLine=true,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(stockUnitCost,{stockUnitCost=it.filter{ch->ch.isDigit()||ch=='.'}},label={Text("Purchase cost per unit (₹)")},singleLine=true,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(stockSellingPrice,{stockSellingPrice=it.filter{ch->ch.isDigit()||ch=='.'}},label={Text("Selling price per unit (₹)")},singleLine=true,modifier=Modifier.fillMaxWidth())
      Row(verticalAlignment=Alignment.CenterVertically){Checkbox(checked=stockSerialTracking,onCheckedChange={stockSerialTracking=it});Text("Track individual serial numbers")}
     }else if(createMode=="equipment"){
      Text("CUSTOMER INSTALLATION REGISTER",color=Teal,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelLarge)
      if(customerOptions.isEmpty())Text("No customers available.",color=Orange)
      customerOptions.forEach{customer->Row(Modifier.fillMaxWidth().clickable{selectedCustomerId=customer.optString("id");selectedSiteId=""}.padding(vertical=3.dp),verticalAlignment=Alignment.CenterVertically){RadioButton(selected=selectedCustomerId==customer.optString("id"),onClick={selectedCustomerId=customer.optString("id");selectedSiteId=""});Text(customer.optString("customer_name"),color=Navy,fontWeight=FontWeight.SemiBold)}}
      if(selectedCustomerId.isNotBlank()){
       Text("Work site",color=Navy,fontWeight=FontWeight.SemiBold)
       Row(Modifier.fillMaxWidth().clickable{selectedSiteId=""},verticalAlignment=Alignment.CenterVertically){RadioButton(selected=selectedSiteId.isBlank(),onClick={selectedSiteId=""});Text("Customer-wide / not site-specific")}
       siteRows.filter{it.optString("customer_id")==selectedCustomerId}.forEach{site->Row(Modifier.fillMaxWidth().clickable{selectedSiteId=site.optString("id")},verticalAlignment=Alignment.CenterVertically){RadioButton(selected=selectedSiteId==site.optString("id"),onClick={selectedSiteId=site.optString("id")});Text(site.optString("site_name"),color=Navy)}}
      }
      OutlinedTextField(equipmentCode,{equipmentCode=it.uppercase()},label={Text("Equipment tag / code *")},singleLine=true,modifier=Modifier.fillMaxWidth())
      Box{OutlinedButton(onClick={equipmentTypeMenu=true},modifier=Modifier.fillMaxWidth()){Text("Equipment type: "+equipmentType,modifier=Modifier.weight(1f));Icon(Icons.Default.ArrowDropDown,null)};DropdownMenu(expanded=equipmentTypeMenu,onDismissRequest={equipmentTypeMenu=false}){listOf("CCTV Camera","DVR","NVR","HDD / Storage","IP Camera","Network Switch","Router","Biometric / Access Control","Video Door Phone","Intercom","Automation Panel","Sensor","Alarm System","Other").forEach{v->DropdownMenuItem(text={Text(v)},onClick={equipmentType=v;equipmentTypeMenu=false})}}}
      OutlinedTextField(equipmentBrand,{equipmentBrand=it},label={Text("Brand")},singleLine=true,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(equipmentModel,{equipmentModel=it},label={Text("Model")},singleLine=true,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(equipmentSerial,{equipmentSerial=it},label={Text("Serial number")},singleLine=true,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(equipmentQuantity,{equipmentQuantity=it.filter{ch->ch.isDigit()||ch=='.'}},label={Text("Quantity")},singleLine=true,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(equipmentInstalledDate,{equipmentInstalledDate=it},label={Text("Installation / commissioning date (YYYY-MM-DD)")},singleLine=true,modifier=Modifier.fillMaxWidth())
      Text("Warranty end date is calculated automatically as one calendar year after installation.",color=Teal,style=MaterialTheme.typography.bodySmall)
      OutlinedTextField(equipmentNotes,{equipmentNotes=it},label={Text("Installation notes")},minLines=2,modifier=Modifier.fillMaxWidth())
     }else if(createMode=="employee"){
      OutlinedTextField(employeeName,{employeeName=it},label={Text("Employee full name")},singleLine=true,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(employeeDesignation,{employeeDesignation=it},label={Text("Designation (optional)")},singleLine=true,modifier=Modifier.fillMaxWidth())
      Text("Employee ID is generated automatically.",color=Color.Gray,style=MaterialTheme.typography.bodySmall)
      Divider()
      Text("EMPLOYEE APP LOGIN",fontWeight=FontWeight.Bold,color=Teal,style=MaterialTheme.typography.labelLarge)
      OutlinedTextField(employeeUsername,{employeeUsername=it.lowercase()},label={Text("Employee username *")},singleLine=true,modifier=Modifier.fillMaxWidth())
      OutlinedTextField(employeePassword,{employeePassword=it},label={Text("Password (minimum 10 characters) *")},singleLine=true,visualTransformation=PasswordVisualTransformation(),modifier=Modifier.fillMaxWidth())
     }else{
      OutlinedTextField(title,{title=it},label={Text(if(createMode=="task")"Task title" else "Complaint subject")},modifier=Modifier.fillMaxWidth())
      OutlinedTextField(description,{description=it},label={Text("Description")},modifier=Modifier.fillMaxWidth(),minLines=3)
      if(createMode=="task"){
       Box{OutlinedButton(onClick={taskServiceMenu=true},modifier=Modifier.fillMaxWidth()){Text("Service type: "+taskServiceType,modifier=Modifier.weight(1f));Icon(Icons.Default.ArrowDropDown,null)};DropdownMenu(expanded=taskServiceMenu,onDismissRequest={taskServiceMenu=false}){listOf("CCTV Installation","CCTV Repair / Maintenance","DVR / NVR Configuration","IP Camera / Networking","Biometric / Access Control","Video Door Phone / Intercom","Home Automation","Office Automation","Fire / Intrusion Alarm","Structured Cabling","AMC Preventive Maintenance","Site Survey","Other").forEach{v->DropdownMenuItem(text={Text(v)},onClick={taskServiceType=v;taskServiceMenu=false})}}}
       Box{OutlinedButton(onClick={taskPriorityMenu=true},modifier=Modifier.fillMaxWidth()){Text("Priority: "+taskPriority.uppercase(),modifier=Modifier.weight(1f));Icon(Icons.Default.ArrowDropDown,null)};DropdownMenu(expanded=taskPriorityMenu,onDismissRequest={taskPriorityMenu=false}){listOf("low","normal","high","urgent").forEach{v->DropdownMenuItem(text={Text(v.uppercase())},onClick={taskPriority=v;taskPriorityMenu=false})}}}
       OutlinedTextField(taskDueDate,{taskDueDate=it},label={Text("Scheduled / due date (YYYY-MM-DD)")},singleLine=true,modifier=Modifier.fillMaxWidth())
      }
      if(createMode=="complaint"){
       Box{OutlinedButton(onClick={complaintCategoryMenu=true},modifier=Modifier.fillMaxWidth()){Text("Issue category: "+complaintCategory,modifier=Modifier.weight(1f));Icon(Icons.Default.ArrowDropDown,null)};DropdownMenu(expanded=complaintCategoryMenu,onDismissRequest={complaintCategoryMenu=false}){listOf("CCTV Camera","DVR / NVR","IP Camera / Networking","Biometric / Access Control","Video Door Phone / Intercom","Home / Office Automation","Alarm / Sensor","AMC / Preventive Maintenance","Other").forEach{v->DropdownMenuItem(text={Text(v)},onClick={complaintCategory=v;complaintCategoryMenu=false})}}}
       Box{OutlinedButton(onClick={complaintPriorityMenu=true},modifier=Modifier.fillMaxWidth()){Text("Priority: "+complaintPriority.uppercase(),modifier=Modifier.weight(1f));Icon(Icons.Default.ArrowDropDown,null)};DropdownMenu(expanded=complaintPriorityMenu,onDismissRequest={complaintPriorityMenu=false}){listOf("low","normal","high","urgent").forEach{v->DropdownMenuItem(text={Text(v.uppercase())},onClick={complaintPriority=v;complaintPriorityMenu=false})}}}
      }
      if(createMode=="task"){
       Text("Link this task to a customer",color=Navy,fontWeight=FontWeight.SemiBold)
       if(customerOptions.isEmpty())Text("No customers found. Add a customer first, then create the task.",color=Orange,style=MaterialTheme.typography.bodySmall)
       Text("Required so your team can identify who the work is for.",color=Color.Gray,style=MaterialTheme.typography.bodySmall)
       customerOptions.forEach{customer->Row(Modifier.fillMaxWidth().clickable{selectedCustomerId=customer.optString("id");selectedSiteId=""}.padding(vertical=4.dp),verticalAlignment=Alignment.CenterVertically){
        RadioButton(selected=selectedCustomerId==customer.optString("id"),onClick={selectedCustomerId=customer.optString("id");selectedSiteId=""})
        Column{Text(customer.optString("customer_name"),color=Navy,fontWeight=FontWeight.SemiBold);if(customer.optString("phone").isNotBlank())Text(customer.optString("phone"),color=Color.Gray,style=MaterialTheme.typography.bodySmall)}
       }}
       if(selectedCustomerId.isNotBlank()){
        Text("Work site (optional)",color=Navy,fontWeight=FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth().clickable{selectedSiteId=""},verticalAlignment=Alignment.CenterVertically){RadioButton(selected=selectedSiteId.isBlank(),onClick={selectedSiteId=""});Text("No specific work site")}
        siteRows.filter{it.optString("customer_id")==selectedCustomerId}.forEach{site->Row(Modifier.fillMaxWidth().clickable{selectedSiteId=site.optString("id")}.padding(vertical=4.dp),verticalAlignment=Alignment.CenterVertically){
         RadioButton(selected=selectedSiteId==site.optString("id"),onClick={selectedSiteId=site.optString("id")})
         Column{Text(site.optString("site_name"),color=Navy,fontWeight=FontWeight.SemiBold);Text(site.optString("site_address"),color=Color.Gray,style=MaterialTheme.typography.bodySmall)}
        }}
       }
      }
      if(createMode=="complaint"&&role=="admin"){
       Text("Select customer",color=Navy,fontWeight=FontWeight.SemiBold)
       customerOptions.forEach{customer->Row(Modifier.fillMaxWidth().clickable{selectedCustomerId=customer.optString("id");selectedSiteId=""}.padding(vertical=4.dp),verticalAlignment=Alignment.CenterVertically){
        RadioButton(selected=selectedCustomerId==customer.optString("id"),onClick={selectedCustomerId=customer.optString("id");selectedSiteId=""})
        Column{Text(customer.optString("customer_name"),color=Navy,fontWeight=FontWeight.SemiBold);if(customer.optString("phone").isNotBlank())Text(customer.optString("phone"),color=Color.Gray,style=MaterialTheme.typography.bodySmall)}
       }}
       if(selectedCustomerId.isNotBlank()){
        Text("Work site (optional)",color=Navy,fontWeight=FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth().clickable{selectedSiteId=""},verticalAlignment=Alignment.CenterVertically){RadioButton(selected=selectedSiteId.isBlank(),onClick={selectedSiteId=""});Text("No specific site")}
        siteRows.filter{it.optString("customer_id")==selectedCustomerId}.forEach{site->Row(Modifier.fillMaxWidth().clickable{selectedSiteId=site.optString("id")},verticalAlignment=Alignment.CenterVertically){
         RadioButton(selected=selectedSiteId==site.optString("id"),onClick={selectedSiteId=site.optString("id")})
         Column{Text(site.optString("site_name"),color=Navy,fontWeight=FontWeight.SemiBold);Text(site.optString("site_address"),color=Color.Gray,style=MaterialTheme.typography.bodySmall)}
        }}
       }
      }
      if(createMode=="complaint"&&role=="customer"){
       Text("Select work site",color=Navy,fontWeight=FontWeight.SemiBold)
       if(siteRows.isEmpty())Text("No saved work sites. Add one from Work Sites first.",color=Color.Gray,style=MaterialTheme.typography.bodySmall)
       else{
        Row(Modifier.fillMaxWidth().padding(vertical=3.dp),verticalAlignment=Alignment.CenterVertically){RadioButton(selected=selectedSiteId.isBlank(),onClick={selectedSiteId=""});Text("No specific site")}
        siteRows.forEach{site->Row(Modifier.fillMaxWidth().padding(vertical=3.dp),verticalAlignment=Alignment.CenterVertically){
         RadioButton(selected=selectedSiteId==site.optString("id"),onClick={selectedSiteId=site.optString("id")})
         Column{Text(site.optString("site_name"),fontWeight=FontWeight.SemiBold,color=Navy);Text(site.optString("site_address"),color=Color.Gray,style=MaterialTheme.typography.bodySmall)}
        }}
       }
       Text("Attach site / complaint photo (optional)",color=Navy,fontWeight=FontWeight.SemiBold)
       Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
        OutlinedButton(onClick={cameraPicker.launch(null)}){Icon(Icons.Default.PhotoCamera,null);Spacer(Modifier.width(4.dp));Text("Camera")}
        OutlinedButton(onClick={galleryPicker.launch("image/*")}){Icon(Icons.Default.Image,null);Spacer(Modifier.width(4.dp));Text("Gallery")}
       }
       Text(if(reportPhoto!=null)"Photo attached" else "No photo selected",color=Color.Gray,style=MaterialTheme.typography.bodySmall)
      }
     }
     Spacer(Modifier.height(12.dp))
     Button(onClick={
      if(createMode=="site"&&(siteName.trim().length<2||siteAddress.trim().length<5)){error="Enter a site name and complete address.";return@Button}
      if(createMode=="site"&&role=="admin"&&selectedCustomerId.isBlank()){error="Select a customer.";return@Button}
      if(createMode=="employee"&&(employeeName.isBlank()||employeeUsername.length<3||employeePassword.length<10)){error="Enter employee name, a username of at least 3 characters and a password of at least 10 characters.";return@Button}
      if((createMode=="quotation"||createMode=="invoice")&&(selectedCustomerId.isBlank()||documentItem.isBlank()||(documentQuantity.toDoubleOrNull()?:0.0)<=0||(documentRate.toDoubleOrNull()?:-1.0)<0)){error="Select a customer and enter a valid item, quantity and rate.";return@Button}
      if(createMode=="customer"&&(customerName.trim().length<2||customerUsername.length<3||customerPassword.length<10)){error="Enter the customer name, a username of at least 3 characters and a password of at least 10 characters.";return@Button}
      if(createMode=="amc"&&(selectedCustomerId.isBlank()||amcScope.isBlank()||(amcAmount.toDoubleOrNull()?:-1.0)<0)){error="Select a customer and enter service scope and a valid amount.";return@Button}
      if(createMode=="stock"&&(stockCode.trim().length<2||stockName.trim().length<2||(stockQuantity.toDoubleOrNull()?:-1.0)<0||(stockReorder.toDoubleOrNull()?:-1.0)<0)){error="Enter a valid item code, name, quantity and reorder level.";return@Button}
      if(createMode=="equipment"&&(selectedCustomerId.isBlank()||equipmentType.isBlank()||equipmentCode.isBlank()||runCatching{LocalDate.parse(equipmentInstalledDate)}.isFailure)){error="Select a customer, equipment type and valid installation date.";return@Button}
      if(createMode=="amc"&&amcContractType!="AMC"&&runCatching{LocalDate.parse(amcWarrantyStartDate)}.isFailure){error="Enter a valid after-sales service start date (YYYY-MM-DD).";return@Button}
      if(createMode=="task"&&selectedCustomerId.isBlank()){error="Select the customer for this task.";return@Button}
      if(createMode=="task"&&runCatching{LocalDate.parse(taskDueDate)}.isFailure){error="Enter a valid scheduled date (YYYY-MM-DD).";return@Button}
      if(createMode=="complaint"&&role=="admin"&&selectedCustomerId.isBlank()){error="Select the customer for this complaint.";return@Button}
      if(createMode!="employee"&&createMode!="customer"&&createMode!="site"&&createMode!="amc"&&createMode!="stock"&&createMode!="equipment"&&(title.isBlank()||description.isBlank())){error="Enter a title and description.";return@Button}
      val s=session?:return@Button
      loading=true;error="";notice=""
      scope.launch{
       try{
        val org=api.organizationId(s)
        if(createMode=="site"){
         val cid=if(role=="customer")api.customerId(s) else selectedCustomerId
         val customerId=cid?:throw IllegalStateException("Customer profile is not linked. Select a customer first.")
         val saved=api.createCustomerSite(customerId,siteName,siteAddress,siteContactPerson,siteContactPhone,siteContactDesignation,siteLatitude.toDoubleOrNull(),siteLongitude.toDoubleOrNull(),siteNotes,s)
         notice="Work site "+saved.optString("site_name")+" saved."
         siteName="";siteAddress="";siteContactPerson="";siteContactPhone="";siteContactDesignation="";siteLatitude="";siteLongitude="";siteLocationStatus="";siteNotes="";createMode=""
         siteRows=api.loadCustomerSites(s,role);rows=siteRows
        }else if(createMode=="quotation"||createMode=="invoice"){
         val qty=documentQuantity.toDouble()
         val rate=documentRate.toDouble()
         val discount=(documentDiscount.toDoubleOrNull()?:0.0)
         val tax=(documentTax.toDoubleOrNull()?:0.0)
         val subtotal=qty*rate
         val taxable=(subtotal-discount).coerceAtLeast(0.0)
         val taxAmount=taxable*tax/100.0
         val total=taxable+taxAmount
         val line=JSONObject().put("description",documentItem.trim()).put("quantity",qty).put("unit_price",rate).put("amount",subtotal)
         val number=(if(createMode=="quotation")"QTN-" else "INV-")+System.currentTimeMillis().toString()
         val payload=JSONObject().put("organization_id",org).put("customer_id",selectedCustomerId).put("line_items",JSONArray().put(line)).put("subtotal",subtotal).put("discount_amount",discount).put("tax_amount",taxAmount).put("grand_total",total).put("created_by",s.userId)
         if(createMode=="quotation"){
          payload.put("quotation_number",number).put("quotation_date",LocalDate.now().toString()).put("status","draft")
          api.insertRecord("quotations",payload,s)
          notice="Quotation "+number+" created successfully."
         }else{
          payload.put("invoice_number",number).put("invoice_date",LocalDate.now().toString()).put("amount_paid",0).put("payment_status","unpaid")
          api.insertRecord("invoices",payload,s)
          notice="Invoice "+number+" created successfully."
         }
         selectedCustomerId="";documentItem="";documentQuantity="1";documentRate="";documentTax="0";documentDiscount="0"
        }else if(createMode=="customer"){
         val customer=api.createCustomer(customerName,customerPhone,customerContactPerson,customerEmail,customerGstin,customerFlat,customerBuilding,customerStreet,customerArea,customerLandmark,customerCity,customerState,customerPincode,customerCountry,if(sameAddress)"" else shippingAddress,customerLatitude.toDoubleOrNull(),customerLongitude.toDoubleOrNull(),customerUsername,customerPassword,role,s)
         notice="Customer "+customer.optString("customer_name")+" created successfully."
         customerName="";customerPhone="";customerContactPerson="";customerEmail="";customerGstin="";customerFlat="";customerBuilding="";customerStreet="";customerArea="";customerLandmark="";customerCity="";customerState="";customerPincode="";customerCountry="India";customerLatitude="";customerLongitude="";customerLocationStatus="";billingAddress="";shippingAddress="";sameAddress=true;customerUsername="";customerPassword=""
        }else if(createMode=="employee"){
         val employee=api.createEmployee(employeeName,employeeDesignation,employeeUsername,employeePassword,s)
         notice="Employee "+employee.optString("full_name")+" created successfully."
         employeeName="";employeeDesignation="";employeeUsername="";employeePassword=""
        }else if(createMode=="amc"){
         val isAmc=amcContractType=="AMC"
         val payload=JSONObject().put("organization_id",org).put("contract_type",amcContractType).put("customer_id",selectedCustomerId).put("site_id",if(selectedSiteId.isBlank())JSONObject.NULL else selectedSiteId).put("proposal_date",LocalDate.now().toString()).put("annual_amount",amcAmount.toDouble()).put("service_frequency",amcFrequency).put("equipment_summary",amcEquipment.trim()).put("scope_of_work",amcScope.trim()).put("coverage_details",amcCoverage.trim()).put("exclusions",amcExclusions.trim()).put("terms",amcTerms.trim()).put("status",if(isAmc)"proposal" else "active").put("renewed_from",if(amcRenewFromId.isBlank())JSONObject.NULL else amcRenewFromId).put("created_by",s.userId)
         if(!isAmc)payload.put("start_date",LocalDate.parse(amcWarrantyStartDate).toString())
         val saved=api.insertRecord("service_contracts",payload,s)
         if(saved.length()==0)throw IllegalStateException("Service contract was not saved.")
         notice=if(isAmc)"AMC proposal "+saved.getJSONObject(0).optString("contract_number")+" created. Approve it when the customer accepts." else "One-year after-sales service record created."
         amcAmount="";amcEquipment="";amcRenewFromId="";selectedCustomerId="";selectedSiteId=""
        }else if(createMode=="stock"){
         val openingQuantity=stockQuantity.toDouble()
         val payload=JSONObject().put("organization_id",org).put("item_code",stockCode.trim().uppercase()).put("item_name",stockName.trim()).put("category",stockCategory).put("brand",stockBrand.trim()).put("model",stockModel.trim()).put("unit",stockUnit.trim().ifBlank{"Nos"}).put("quantity",0).put("reorder_level",stockReorder.toDouble()).put("location",stockLocation.trim()).put("unit_cost",stockUnitCost.toDoubleOrNull()?:0.0).put("selling_price",stockSellingPrice.toDoubleOrNull()?:0.0).put("serial_tracking",stockSerialTracking)
         val inserted=api.insertRecord("stock_items",payload,s)
         if(inserted.length()==0)throw IllegalStateException("Inventory item was not created.")
         if(openingQuantity>0){
          val itemId=inserted.getJSONObject(0).getString("id")
          api.insertRecord("stock_movements",JSONObject().put("organization_id",org).put("stock_item_id",itemId).put("movement_type","receipt").put("quantity",openingQuantity).put("reference_number","OPENING").put("notes","Opening stock balance").put("created_by",s.userId),s)
         }
         notice="Inventory item "+stockName.trim()+" added. Opening quantity recorded in stock movements."
         stockCode="";stockName="";stockBrand="";stockModel="";stockQuantity="0"
        }else if(createMode=="equipment"){
         val installDate=LocalDate.parse(equipmentInstalledDate)
         val payload=JSONObject().put("organization_id",org).put("customer_id",selectedCustomerId).put("site_id",if(selectedSiteId.isBlank())JSONObject.NULL else selectedSiteId).put("equipment_code",equipmentCode).put("equipment_type",equipmentType).put("brand",equipmentBrand.trim()).put("model",equipmentModel.trim()).put("serial_number",equipmentSerial.trim()).put("quantity",equipmentQuantity.toDoubleOrNull()?:1.0).put("installed_on",installDate.toString()).put("warranty_start",installDate.toString()).put("status","active").put("notes",equipmentNotes.trim()).put("created_by",s.userId)
         api.insertRecord("customer_equipment",payload,s)
         notice="Installed equipment registered. One-year warranty end date calculated automatically."
         equipmentCode="";equipmentBrand="";equipmentModel="";equipmentSerial="";equipmentNotes="";selectedCustomerId="";selectedSiteId=""
        }else if(createMode=="task"){
         val payload=JSONObject().put("organization_id",org).put("title",title.trim()).put("description",description.trim()).put("status","pending").put("priority",taskPriority).put("service_type",taskServiceType).put("scheduled_date",LocalDate.parse(taskDueDate).toString()).put("due_at",LocalDate.parse(taskDueDate).atStartOfDay(java.time.ZoneId.of("Asia/Kolkata")).toInstant().toString()).put("customer_id",selectedCustomerId).put("created_by",s.userId)
         if(selectedSiteId.isNotBlank()){
          val site=siteRows.firstOrNull{it.optString("id")==selectedSiteId&&it.optString("customer_id")==selectedCustomerId}?:throw IllegalStateException("Selected work site is not available for this customer.")
          payload.put("site_id",selectedSiteId).put("site_address",site.optString("site_address")).put("site_contact_name",site.optString("contact_person")).put("site_contact_phone",site.optString("contact_phone"))
          if(site.has("latitude"))payload.put("site_latitude",site.optDouble("latitude"))
          if(site.has("longitude"))payload.put("site_longitude",site.optDouble("longitude"))
         }
         val createdTask=api.insertRecord("tasks",payload,s)
         if(createdTask.length()>0){
          val taskId=createdTask.getJSONObject(0).getString("id")
          val checklistItems=when(taskServiceType){
           "CCTV Installation"->listOf("Confirm camera positions and field of view","Verify cable routes and protection","Mount cameras and weatherproof connectors","Configure DVR / NVR and camera channels","Configure HDD and recording schedule","Set date, time and network settings","Configure mobile / remote viewing","Test live view, playback and night vision","Explain operation and hand over credentials","Obtain customer acceptance")
           "CCTV Repair / Maintenance"->listOf("Confirm reported fault and affected equipment","Check power supply, UPS and cabling","Inspect camera, connectors and junctions","Check DVR / NVR status and recording","Test network and remote viewing","Repair or replace approved components","Verify live view and playback","Record findings and customer confirmation")
           "DVR / NVR Configuration"->listOf("Verify recorder model and firmware","Check channel mapping and camera feeds","Configure storage and recording schedule","Set date, time and time zone","Configure network and remote access","Test playback, backup and user access","Record configuration handover")
           "IP Camera / Networking"->listOf("Check network topology and IP plan","Verify PoE switch and power budget","Assign IP addresses and passwords","Configure VLAN / routing if required","Verify bandwidth and stream quality","Test NVR integration and remote viewing","Label ports and hand over network details")
           "Biometric / Access Control"->listOf("Confirm entry / exit and lock requirements","Install controller, reader and lock hardware","Route and label power and data cabling","Configure users, cards and access levels","Test entry, exit and emergency release","Train customer and hand over admin access")
           "Video Door Phone / Intercom"->listOf("Confirm indoor and outdoor unit locations","Install units and route cabling","Configure calling and door release","Test audio and video quality","Verify all extensions and handsets","Demonstrate operation to customer")
           "Home Automation","Office Automation"->listOf("Confirm devices, scenes and automation requirements","Install controller, hub and field devices","Configure network and integrations","Create schedules, scenes and automation rules","Test manual and automated operation","Verify safety overrides and fail-safe behavior","Train customer and hand over")
           "Fire / Intrusion Alarm"->listOf("Confirm detector and panel layout","Install panel, sensors and sounders","Configure zones and alert contacts","Test each detector and alarm output","Verify backup battery and mains failure behavior","Demonstrate arming, disarming and response")
           "AMC Preventive Maintenance"->listOf("Inspect cameras and equipment housings","Clean lenses, domes and protective covers","Check cable joints, connectors and mounting","Verify recording, storage and playback","Check UPS, power supply and earthing","Test network and remote access","Record faults and recommendations","Obtain customer service sign-off")
           "Site Survey"->listOf("Confirm site contact and access","Map camera / device locations","Assess cable routes and power availability","Check network and internet requirements","Record quantities, models and installation risks","Capture site photos and customer requirements")
           else->listOf("Confirm approved scope and site access","Inspect installed equipment and site conditions","Complete required installation / service work","Test operation and safety","Record findings, materials and recommendations","Obtain customer acceptance")
          }
          try{checklistItems.forEachIndexed{index,itemText->api.insertRecord("task_checklist_items",JSONObject().put("organization_id",org).put("task_id",taskId).put("item_text",itemText).put("sort_order",index),s)}}catch(e:Exception){notice="Task created, but its checklist could not be fully saved: "+(e.message?:"please contact admin.")}
         }
        }else{
         val payload=JSONObject().put("organization_id",org).put("tracking_number","BF-"+System.currentTimeMillis().toString()).put("applicant_name",name).put("subject",title.trim()).put("description",description.trim()).put("status","received").put("category",complaintCategory).put("priority",complaintPriority).put("source",if(role=="customer")"customer_portal" else "admin_created").put("created_by",s.userId)
         if(role=="admin"){payload.put("customer_id",selectedCustomerId);if(selectedSiteId.isNotBlank())payload.put("site_id",selectedSiteId)}
         if(role=="customer"){
          val cid=api.customerId(s)?:throw IllegalStateException("Customer profile is not linked.")
          payload.put("customer_id",cid)
          if(selectedSiteId.isNotBlank()){
           if(siteRows.none{it.optString("id")==selectedSiteId})throw IllegalStateException("Selected work site is no longer available.")
           payload.put("site_id",selectedSiteId)
          }
         }
         val created=api.insertRecord("grievances",payload,s)
         if(role=="customer"&&reportPhoto!=null){
          if(created.length()==0)throw IllegalStateException("Complaint was saved but no record ID was returned.")
          val grievanceId=created.getJSONObject(0).getString("id")
          val path=org+"/"+s.userId+"/"+System.currentTimeMillis()+".jpg"
          api.uploadImage("customer-complaints",path,reportPhoto!!,s)
          api.updateRecord("grievances",grievanceId,JSONObject().put("photo_paths",JSONArray().put(path)),s)
         }
        }
        title="";description="";reportPhoto=null;createMode="";if(notice.isBlank())notice="Saved successfully.";load(page)
       }catch(e:Exception){error=e.message?: "Could not save record"}
       loading=false
      }
     },enabled=!loading,modifier=Modifier.fillMaxWidth()){Text("Save")}
     TextButton(onClick={createMode="";title="";description=""},modifier=Modifier.fillMaxWidth()){Text("Cancel")}
    }
   }else{
    LazyColumn(Modifier.weight(1f),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
     if(page=="Chat"){
      item{ChatScreen(api,session!!,role,Modifier.fillMaxWidth().height(590.dp))}
     }else if(page=="Dashboard"&&role=="admin"){
      val taskRows=rows.filter{it.optString("_kind")=="task"}
      val complaintRows=rows.filter{it.optString("_kind")=="complaint"}
      val employeeCount=rows.count{it.optString("_kind")=="employee"}
      val customerCount=rows.count{it.optString("_kind")=="customer"}
      val invoiceRows=rows.filter{it.optString("_kind")=="invoice"}
      val presentCount=rows.count{it.optString("_kind")=="attendance"}
      val activeAmc=rows.count{it.optString("_kind")=="amc"&&runCatching{!LocalDate.parse(it.optString("completion_date")).isBefore(LocalDate.now())}.getOrDefault(true)}
      val renewalDue=rows.count{it.optString("_kind")=="amc"&&runCatching{val d=LocalDate.parse(it.optString("completion_date"));!d.isBefore(LocalDate.now())&&!d.isAfter(LocalDate.now().plusDays(30))}.getOrDefault(false)}
      val scheduledVisits=rows.count{it.optString("_kind")=="service_visit"}
      val lowStockCount=rows.count{it.optString("_kind")=="stock"&&it.optDouble("quantity")<=it.optDouble("reorder_level")}
      val installedEquipment=rows.count{it.optString("_kind")=="equipment"}
      val openTasks=taskRows.count{it.optString("status").lowercase() !in listOf("completed","cancelled","closed")}
      val openComplaints=complaintRows.count{it.optString("status").lowercase() !in listOf("resolved","closed","completed")}
      val outstanding=invoiceRows.filter{it.optString("payment_status").lowercase() !in listOf("paid","cancelled")}.sumOf{(it.optDouble("grand_total")-it.optDouble("amount_paid")).coerceAtLeast(0.0)}
      item{WelcomeBrandCard(name,"Your company at a glance",displayBizDate(LocalDate.now().toString(),dateFormat))}
      item{Text("Business summary",color=Navy,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.titleMedium)}
      item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){DashboardMetric("Employees",employeeCount.toString(),Icons.Default.Groups,Modifier.weight(1f));DashboardMetric("Customers",customerCount.toString(),Icons.Default.People,Modifier.weight(1f))}}
      item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){DashboardMetric("Open tasks",openTasks.toString(),Icons.Default.Assignment,Modifier.weight(1f));DashboardMetric("Open complaints",openComplaints.toString(),Icons.Default.SupportAgent,Modifier.weight(1f))}}
      item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){DashboardMetric("Present today",presentCount.toString(),Icons.Default.EventAvailable,Modifier.weight(1f));DashboardMetric("Outstanding","₹"+String.format(java.util.Locale.US,"%.0f",outstanding),Icons.Default.AccountBalanceWallet,Modifier.weight(1f))}}
      item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){DashboardMetric("Active AMC",activeAmc.toString(),Icons.Default.VerifiedUser,Modifier.weight(1f));DashboardMetric("Renewals due (30d)",renewalDue.toString(),Icons.Default.EventBusy,Modifier.weight(1f))}}
      item{Text("Preventive service visits pending: "+scheduledVisits,color=Teal,fontWeight=FontWeight.SemiBold,modifier=Modifier.padding(top=4.dp))}
      item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){DashboardMetric("Low stock items",lowStockCount.toString(),Icons.Default.Inventory2,Modifier.weight(1f));DashboardMetric("Installed systems",installedEquipment.toString(),Icons.Default.Videocam,Modifier.weight(1f))}}
      item{Text("Quick actions",color=Navy,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.titleMedium,modifier=Modifier.padding(top=8.dp))}
      item{Column(verticalArrangement=Arrangement.spacedBy(8.dp)){Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){DashboardAction("Create task",Icons.Default.Add,Modifier.weight(1f)){createMode="task";title="";description=""};DashboardAction("Add employee",Icons.Default.PersonAdd,Modifier.weight(1f)){createMode="employee";employeeName="";employeeDesignation="";employeeUsername="";employeePassword=""}};Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){DashboardAction("Add customer",Icons.Default.PersonAddAlt1,Modifier.weight(1f)){createMode="customer";customerName="";customerPhone="";customerContactPerson="";customerEmail="";customerGstin="";customerFlat="";customerBuilding="";customerStreet="";customerArea="";customerLandmark="";customerCity="";customerState="";customerPincode="";customerCountry="India";customerLatitude="";customerLongitude="";customerUsername="";customerPassword="";billingAddress="";shippingAddress="";sameAddress=true};DashboardAction("New complaint",Icons.Default.ReportProblem,Modifier.weight(1f)){createMode="complaint";title="";description=""}};Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){DashboardAction("Quotation",Icons.Default.RequestQuote,Modifier.weight(1f)){page="Quotations";load("Quotations")};DashboardAction("Invoice",Icons.Default.ReceiptLong,Modifier.weight(1f)){page="Invoices";load("Invoices")}}}}
      item{Text("Recent tasks",color=Navy,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.titleMedium,modifier=Modifier.padding(top=8.dp))}
      items(taskRows.take(4)){r->Card(colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(14.dp)){Column(Modifier.fillMaxWidth().padding(14.dp)){Text(r.optString("title").ifBlank{"Task"},color=Navy,fontWeight=FontWeight.SemiBold);Text(r.optString("status").replace("_"," ").uppercase(),color=Color.Gray,style=MaterialTheme.typography.bodySmall)}}}
      item{TextButton(onClick={page="Tasks & Work";load("Tasks & Work")}){Text("View all tasks")}}
     }else if(page=="Dashboard"&&role=="staff"){
      val taskRows=rows.filter{it.optString("_kind")=="task"}
      val complaintRows=rows.filter{it.optString("_kind")=="complaint"}
      val active=taskRows.count{it.optString("status").lowercase() !in listOf("completed","cancelled","closed")}
      val completed=taskRows.count{it.optString("status").lowercase() in listOf("completed","closed")}
      val openComplaints=complaintRows.count{it.optString("status").lowercase() !in listOf("resolved","closed","completed")}
      val reports=rows.count{it.optString("_kind")=="report"}
      item{WelcomeBrandCard(name,"Your work overview",displayBizDate(LocalDate.now().toString(),dateFormat))}
      item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){DashboardMetric("Active tasks",active.toString(),Icons.Default.Assignment,Modifier.weight(1f));DashboardMetric("Completed",completed.toString(),Icons.Default.TaskAlt,Modifier.weight(1f))}}
      item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){DashboardMetric("Open complaints",openComplaints.toString(),Icons.Default.SupportAgent,Modifier.weight(1f));DashboardMetric("Reports sent",reports.toString(),Icons.Default.Analytics,Modifier.weight(1f))}}
      item{Text("Quick actions",color=Navy,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.titleMedium)}
      item{Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){DashboardAction("My tasks",Icons.Default.Assignment,Modifier.weight(1f)){page="My Tasks";load("My Tasks")};DashboardAction("Attendance",Icons.Default.EventAvailable,Modifier.weight(1f)){page="Attendance";load("Attendance")}}}
      item{Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){DashboardAction("Add customer",Icons.Default.PersonAddAlt1,Modifier.weight(1f)){createMode="customer";customerName="";customerPhone="";customerContactPerson="";customerEmail="";customerGstin="";customerFlat="";customerBuilding="";customerStreet="";customerArea="";customerLandmark="";customerCity="";customerState="";customerPincode="";customerCountry="India";customerLatitude="";customerLongitude="";customerUsername="";customerPassword=""};DashboardAction("My reports",Icons.Default.Analytics,Modifier.weight(1f)){page="My Reports";load("My Reports")}}}
      item{Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){DashboardAction("Messages",Icons.Default.Chat,Modifier.weight(1f)){page="Chat";load("Chat")};DashboardAction("Customers",Icons.Default.People,Modifier.weight(1f)){page="Customers";load("Customers")}}}
     }else if(page=="App settings"){
      item{Card(colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(20.dp)){Column(Modifier.fillMaxWidth().padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
       Row(verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.Settings,null,tint=Orange,modifier=Modifier.size(28.dp));Spacer(Modifier.width(10.dp));Text("App settings",color=Navy,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.titleLarge)}
       Text("Manage this device\u2019s Biz FOX ERP access and app information.",color=Color(0xFF68778C),style=MaterialTheme.typography.bodyMedium);Divider()
       Text("ACCOUNT",color=Teal,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelMedium);Text("Signed in as: "+profileFullName.ifBlank{name},color=Navy,fontWeight=FontWeight.SemiBold);Text(session?.email.orEmpty(),color=Color.Gray,style=MaterialTheme.typography.bodySmall)
       OutlinedButton(onClick={page="Profile";load("Profile")},modifier=Modifier.fillMaxWidth()){Icon(Icons.Default.Person,null);Spacer(Modifier.width(8.dp));Text("Edit profile and photo")}
       OutlinedButton(onClick={load("Dashboard")},enabled=!loading,modifier=Modifier.fillMaxWidth()){Icon(Icons.Default.Refresh,null);Spacer(Modifier.width(8.dp));Text("Refresh workspace data")}
       OutlinedButton(onClick={try{context.startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+context.packageName)))}catch(e:Exception){error="Could not open Android app settings."}},modifier=Modifier.fillMaxWidth()){Icon(Icons.Default.Tune,null);Spacer(Modifier.width(8.dp));Text("Manage Android app permissions")}
       Divider();Text("PREFERENCES",color=Teal,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelMedium)
     Row(Modifier.fillMaxWidth().padding(vertical=4.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.Language,null,tint=Navy);Spacer(Modifier.width(12.dp));Text("Language",color=Navy,fontWeight=FontWeight.SemiBold,modifier=Modifier.weight(1f));Text("English",color=Color(0xFF68778C))}
     Row(Modifier.fillMaxWidth().padding(vertical=4.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.DarkMode,null,tint=Navy);Spacer(Modifier.width(12.dp));Text("Theme",color=Navy,fontWeight=FontWeight.SemiBold,modifier=Modifier.weight(1f));Text("Auto",color=Color(0xFF68778C))}
     Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("Device notifications",color=Navy,fontWeight=FontWeight.SemiBold);Text("Assigned work, messages and important updates",color=Color.Gray,style=MaterialTheme.typography.bodySmall)};Switch(checked=notificationsEnabled,onCheckedChange={enabled->notificationsEnabled=enabled;context.getSharedPreferences("bizfox_preferences",android.content.Context.MODE_PRIVATE).edit().putBoolean("notifications_enabled",enabled).apply();if(enabled&&android.os.Build.VERSION.SDK_INT>=33&&ContextCompat.checkSelfPermission(context,Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)})}
     
       Divider();Text("APP UPDATES",color=Teal,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelMedium)
       Text("Installed version "+BuildConfig.VERSION_NAME,color=Navy,fontWeight=FontWeight.SemiBold)
       Text(updateStatus,color=if(updateAvailable)Teal else Color(0xFF68778C),style=MaterialTheme.typography.bodySmall)
       OutlinedButton(onClick={checkForAppUpdate()},enabled=!updateBusy,modifier=Modifier.fillMaxWidth()){
        if(updateBusy)CircularProgressIndicator(Modifier.size(17.dp),strokeWidth=2.dp)else Icon(Icons.Default.SystemUpdate,null)
        Spacer(Modifier.width(8.dp));Text("Check for updates")
       }
       if(updateAvailable)Button(onClick={downloadAndInstallAppUpdate()},enabled=!updateBusy,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Orange)){
        Icon(Icons.Default.Download,null);Spacer(Modifier.width(8.dp));Text("Download and install v"+latestVersion)
       }
       Divider();Text("APPLICATION",color=Teal,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelMedium);Text("Biz FOX ERP",color=Navy,fontWeight=FontWeight.SemiBold);Text("Version "+BuildConfig.VERSION_NAME+" ("+BuildConfig.VERSION_CODE+")",color=Color.Gray,style=MaterialTheme.typography.bodySmall)
        Text("DATE DISPLAY",color=Teal,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelMedium)
        Box{OutlinedButton(onClick={dateFormatMenu=true},modifier=Modifier.fillMaxWidth()){Icon(Icons.Default.CalendarMonth,null);Spacer(Modifier.width(8.dp));Text(dateFormat);Spacer(Modifier.weight(1f));Icon(Icons.Default.ArrowDropDown,null)}
         DropdownMenu(expanded=dateFormatMenu,onDismissRequest={dateFormatMenu=false}){listOf("dd MMM yyyy","dd/MM/yyyy","MM/dd/yyyy","yyyy-MM-dd").forEach{fmt->DropdownMenuItem(text={Text(fmt+"  ·  "+when(fmt){"dd/MM/yyyy"->"02/12/2026";"MM/dd/yyyy"->"12/02/2026";"yyyy-MM-dd"->"2026-12-02";else->"02 Dec 2026"})},onClick={dateFormat=fmt;context.getSharedPreferences("bizfox_preferences",android.content.Context.MODE_PRIVATE).edit().putString("date_format",fmt).apply();dateFormatMenu=false})}}
        };Text("Native Android application · Single-company workspace",color=Color.Gray,style=MaterialTheme.typography.bodySmall)
      }}}
     }else if(page=="Company Profile"&&role=="admin"){
      item{
       Card(colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(20.dp)){
        Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
         Text("COMPANY IDENTITY",color=Teal,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelLarge)
         OutlinedTextField(companyProfileName,{companyProfileName=it},label={Text("Legal / trading company name *")},singleLine=true,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(companyProfilePhone,{companyProfilePhone=it},label={Text("Business phone")},singleLine=true,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(companyProfileEmail,{companyProfileEmail=it},label={Text("Business email")},singleLine=true,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(companyProfileWebsite,{companyProfileWebsite=it},label={Text("Website")},singleLine=true,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(companyProfileGst,{companyProfileGst=it.uppercase()},label={Text("GSTIN")},singleLine=true,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(companyProfilePan,{companyProfilePan=it.uppercase()},label={Text("PAN")},singleLine=true,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(companyProfileLogoUrl,{companyProfileLogoUrl=it},label={Text("Company logo URL for quotations / invoices / AMC")},singleLine=true,modifier=Modifier.fillMaxWidth())
         Divider();Text("REGISTERED OFFICE ADDRESS",color=Blue,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelLarge)
         OutlinedTextField(companyProfileAddress,{companyProfileAddress=it},label={Text("Street / building / office address")},minLines=2,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(companyProfileCity,{companyProfileCity=it},label={Text("City")},singleLine=true,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(companyProfileState,{companyProfileState=it},label={Text("State")},singleLine=true,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(companyProfilePincode,{companyProfilePincode=it.filter{ch->ch.isDigit()}.take(6)},label={Text("PIN code")},singleLine=true,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(companyProfileCountry,{companyProfileCountry=it},label={Text("Country")},singleLine=true,modifier=Modifier.fillMaxWidth())
         Divider();Text("SERVICE SUPPORT CONTACT",color=Blue,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelLarge)
         OutlinedTextField(companyProfileSupportPhone,{companyProfileSupportPhone=it},label={Text("Service / emergency support phone")},singleLine=true,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(companyProfileSupportEmail,{companyProfileSupportEmail=it},label={Text("Service support email")},singleLine=true,modifier=Modifier.fillMaxWidth())
         Divider();Text("BANK DETAILS FOR DOCUMENTS",color=Blue,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelLarge)
         OutlinedTextField(companyProfileBankName,{companyProfileBankName=it},label={Text("Bank name")},singleLine=true,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(companyProfileBankAccountName,{companyProfileBankAccountName=it},label={Text("Account holder name")},singleLine=true,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(companyProfileBankAccountNumber,{companyProfileBankAccountNumber=it},label={Text("Account number")},singleLine=true,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(companyProfileBankIfsc,{companyProfileBankIfsc=it.uppercase()},label={Text("IFSC")},singleLine=true,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(companyProfileBankBranch,{companyProfileBankBranch=it},label={Text("Branch")},singleLine=true,modifier=Modifier.fillMaxWidth())
         Divider();Text("DEFAULT DOCUMENT TERMS & CONDITIONS",color=Teal,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelLarge)
         Text("These defaults are used as the starting terms for new business documents. You can customize the terms on individual proposals and agreements.",color=Color.Gray,style=MaterialTheme.typography.bodySmall)
         OutlinedTextField(companyQuotationTerms,{companyQuotationTerms=it},label={Text("Quotation terms")},minLines=4,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(companyInvoiceTerms,{companyInvoiceTerms=it},label={Text("Invoice terms")},minLines=4,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(companyAmcTerms,{companyAmcTerms=it},label={Text("AMC agreement terms")},minLines=5,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(companyServiceReportTerms,{companyServiceReportTerms=it},label={Text("Service report terms")},minLines=4,modifier=Modifier.fillMaxWidth())
         Button(onClick={
          val s=session?:return@Button
          if(companyProfileName.trim().length<2){error="Enter the company name.";return@Button}
          loading=true;error="";notice=""
          scope.launch{try{
           val orgId=api.organizationId(s)
           val payload=JSONObject().put("name",companyProfileName.trim()).put("phone",companyProfilePhone.trim()).put("email",companyProfileEmail.trim()).put("website",companyProfileWebsite.trim()).put("gst_number",companyProfileGst.trim()).put("pan_number",companyProfilePan.trim()).put("address",companyProfileAddress.trim()).put("city",companyProfileCity.trim()).put("state",companyProfileState.trim()).put("pincode",companyProfilePincode.trim()).put("country",companyProfileCountry.trim()).put("support_phone",companyProfileSupportPhone.trim()).put("support_email",companyProfileSupportEmail.trim()).put("logo_url",companyProfileLogoUrl.trim()).put("bank_name",companyProfileBankName.trim()).put("bank_account_name",companyProfileBankAccountName.trim()).put("bank_account_number",companyProfileBankAccountNumber.trim()).put("bank_ifsc",companyProfileBankIfsc.trim()).put("bank_branch",companyProfileBankBranch.trim())
           api.updateRecord("organizations",orgId,payload,s)
           val settings=api.loadCompanyDocumentSettings(s)?.optJSONObject("settings")?:JSONObject()
           val terms=settings.optJSONObject("terms")?:JSONObject()
           terms.put("quotation",companyQuotationTerms).put("invoice",companyInvoiceTerms).put("amc_agreement",companyAmcTerms).put("service_report",companyServiceReportTerms)
           val theme=settings.optJSONObject("theme")?:JSONObject();theme.put("logoUrl",companyProfileLogoUrl)
           settings.put("terms",terms).put("theme",theme)
           api.saveCompanyDocumentSettings(settings,s)
           notice="Company profile and document defaults saved successfully."
          }catch(e:Exception){error=e.message?: "Could not save company settings."};loading=false}
         },enabled=!loading,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(14.dp)){
          if(loading)CircularProgressIndicator(Modifier.size(18.dp),color=Color.White)else{Icon(Icons.Default.Save,null);Spacer(Modifier.width(7.dp));Text("Save company profile and document defaults")}
         }
        }
       }
      }
     }else if(page=="My Details"&&role=="customer"){
      item{
       Card(colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(20.dp)){
        Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
         Text("MY CUSTOMER DETAILS",color=Teal,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelLarge)
         Text("Complete these details so your company can identify the correct contact and service location.",color=Color(0xFF66758A),style=MaterialTheme.typography.bodySmall)
         OutlinedTextField(customerName,{customerName=it},label={Text("Customer / company name *")},singleLine=true,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(customerContactPerson,{customerContactPerson=it},label={Text("Primary contact person")},singleLine=true,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(customerPhone,{customerPhone=it},label={Text("Mobile number")},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Phone),modifier=Modifier.fillMaxWidth())
         OutlinedTextField(customerEmail,{customerEmail=it},label={Text("Email address")},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Email),modifier=Modifier.fillMaxWidth())
         OutlinedTextField(customerGstin,{customerGstin=it.uppercase()},label={Text("GSTIN (optional)")},singleLine=true,modifier=Modifier.fillMaxWidth())
         Divider();Text("REGISTERED / SERVICE ADDRESS",color=Blue,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelLarge)
         Text("Choose Current location or move the map pin to another place. Area, city, state and PIN code are suggested from the selected pin.",color=Color(0xFF66758A),style=MaterialTheme.typography.bodySmall)
         Button(onClick={showCustomerMapPicker=true},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFFC2185B)),shape=RoundedCornerShape(14.dp)){Icon(Icons.Default.LocationOn,null);Spacer(Modifier.width(8.dp));Text(if(customerLatitude.isBlank())"Choose address on map" else "Change map location")}
         if(customerLocationStatus.isNotBlank())Text(customerLocationStatus,color=Teal,style=MaterialTheme.typography.bodySmall)
         OutlinedTextField(customerFlat,{customerFlat=it},label={Text("Flat / door / unit number")},singleLine=true,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(customerFloor,{customerFloor=it},label={Text("Floor number")},singleLine=true,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(customerBuilding,{customerBuilding=it},label={Text("Building / apartment name")},singleLine=true,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(customerStreet,{customerStreet=it},label={Text("Street / road")},singleLine=true,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(customerArea,{customerArea=it},label={Text("Area / locality")},singleLine=true,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(customerLandmark,{customerLandmark=it},label={Text("Landmark")},singleLine=true,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(customerCity,{customerCity=it},label={Text("City / town")},singleLine=true,modifier=Modifier.fillMaxWidth())
         IndianStateDropdown(customerState,{customerState=it},"State / Union Territory")
         OutlinedTextField(customerPincode,{customerPincode=it.filter{ch->ch.isDigit()}.take(6)},label={Text("PIN code")},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),modifier=Modifier.fillMaxWidth())
         OutlinedTextField(customerCountry,{customerCountry=it},label={Text("Country")},singleLine=true,modifier=Modifier.fillMaxWidth())
         Row(verticalAlignment=Alignment.CenterVertically){Checkbox(checked=sameAddress,onCheckedChange={sameAddress=it});Text("Shipping address same as service address")}
         if(!sameAddress)OutlinedTextField(shippingAddress,{shippingAddress=it},label={Text("Shipping address")},minLines=2,modifier=Modifier.fillMaxWidth())
         Button(onClick={
          val s=session?:return@Button
          if(customerName.trim().length<2){error="Enter your customer or company name.";return@Button}
          loading=true;error=""
          scope.launch{try{
           val address=listOf(customerFlat,customerFloor,customerBuilding,customerStreet,customerArea,customerLandmark,customerCity,customerState,customerPincode,customerCountry).filter{it.isNotBlank()}.joinToString(", ")
           val payload=JSONObject().put("customer_name",customerName.trim()).put("contact_person",customerContactPerson.trim()).put("phone",customerPhone.trim()).put("email",customerEmail.trim()).put("gstin",customerGstin.trim()).put("flat_number",customerFlat.trim()).put("floor_number",customerFloor.trim()).put("building_name",customerBuilding.trim()).put("street",customerStreet.trim()).put("area",customerArea.trim()).put("landmark",customerLandmark.trim()).put("city",customerCity.trim()).put("state",customerState.trim()).put("pincode",customerPincode.trim()).put("country",customerCountry.trim()).put("latitude",customerLatitude.toDoubleOrNull()?:JSONObject.NULL).put("longitude",customerLongitude.toDoubleOrNull()?:JSONObject.NULL).put("billing_address",address).put("shipping_address",if(sameAddress)address else shippingAddress.trim())
           api.saveMyCustomerProfile(payload,s);notice="Your customer details were saved.";customerLocationStatus=address
          }catch(e:Exception){error=e.message?: "Could not save customer details."};loading=false}
         },enabled=!loading,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(14.dp)){
          if(loading)CircularProgressIndicator(Modifier.size(18.dp),color=Color.White)else{Icon(Icons.Default.Save,null);Spacer(Modifier.width(7.dp));Text("Save my details")}
         }
        }
       }
      }
     }else if(page=="Profile"){
      item{
       Card(colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(20.dp)){
        Column(Modifier.fillMaxWidth().padding(20.dp),horizontalAlignment=Alignment.CenterHorizontally){
         Box(Modifier.size(116.dp).background(Color(0xFFFFEAD5),CircleShape),contentAlignment=Alignment.Center){
          if(profileAvatarUrl.isNotBlank())AsyncImage(model=profileAvatarUrl,contentDescription="Profile picture",modifier=Modifier.fillMaxSize().clip(CircleShape))
          else Icon(Icons.Default.AccountCircle,null,tint=Orange,modifier=Modifier.size(88.dp))
         }
         Spacer(Modifier.height(10.dp))
         OutlinedButton(onClick={avatarPicker.launch("image/*")},enabled=!loading){Icon(Icons.Default.CameraAlt,null);Spacer(Modifier.width(6.dp));Text("Upload profile picture")}
         Text("JPG, PNG or WEBP · Maximum 5 MB",color=Color.Gray,style=MaterialTheme.typography.bodySmall)
         Spacer(Modifier.height(18.dp))
         OutlinedTextField(profileFullName,{profileFullName=it},label={Text("Full name")},singleLine=true,modifier=Modifier.fillMaxWidth())
         Spacer(Modifier.height(10.dp))
         OutlinedTextField(profilePhone,{profilePhone=it},label={Text("Phone number")},singleLine=true,modifier=Modifier.fillMaxWidth())
         Spacer(Modifier.height(10.dp))
         OutlinedTextField(session?.email.orEmpty(),{},label={Text("Login email")},readOnly=true,singleLine=true,modifier=Modifier.fillMaxWidth())
         OutlinedTextField(role.replaceFirstChar{it.uppercase()}, {},label={Text("Account role")},readOnly=true,singleLine=true,modifier=Modifier.fillMaxWidth())
         Spacer(Modifier.height(14.dp))
         Button(onClick={val s=session?:return@Button;loading=true;error="";notice="";scope.launch{try{api.updateMyProfile(profileFullName,profilePhone,null,s);name=profileFullName.trim();notice="Profile saved successfully."}catch(e:Exception){error=e.message?: "Could not save profile."};loading=false}},enabled=!loading&&profileFullName.trim().length>=2,modifier=Modifier.fillMaxWidth()){
          if(loading)CircularProgressIndicator(Modifier.size(18.dp),color=Color.White)else Text("Save profile")
         }
        }
       }
      }
     }else if(page=="Dashboard"){
      val complaintRows=rows.filter{it.optString("_kind")=="complaint"}
      val invoiceRows=rows.filter{it.optString("_kind")=="invoice"}
      val quotationRows=rows.filter{it.optString("_kind")=="quotation"}
      val openComplaints=complaintRows.count{it.optString("status").lowercase() !in listOf("resolved","closed","completed")}
      val outstanding=invoiceRows.sumOf{(it.optDouble("grand_total")-it.optDouble("amount_paid")).coerceAtLeast(0.0)}
      item{WelcomeBrandCard(name,"Your customer workspace",displayBizDate(LocalDate.now().toString(),dateFormat))}
      item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){DashboardMetric("Open complaints",openComplaints.toString(),Icons.Default.SupportAgent,Modifier.weight(1f));DashboardMetric("Invoices",invoiceRows.size.toString(),Icons.Default.ReceiptLong,Modifier.weight(1f))}}
      item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){DashboardMetric("Quotations",quotationRows.size.toString(),Icons.Default.RequestQuote,Modifier.weight(1f));DashboardMetric("Outstanding","₹"+String.format(java.util.Locale.US,"%.0f",outstanding),Icons.Default.AccountBalanceWallet,Modifier.weight(1f))}}
      item{Text("Quick actions",color=Navy,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.titleMedium)}
      item{Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){DashboardAction("My details",Icons.Default.Person,Modifier.weight(1f)){page="My Details";load("My Details")};DashboardAction("My complaints",Icons.Default.SupportAgent,Modifier.weight(1f)){page="My Complaints";load("My Complaints")}}}
      item{Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){DashboardAction("Invoices",Icons.Default.ReceiptLong,Modifier.weight(1f)){page="Invoices";load("Invoices")};DashboardAction("Work sites",Icons.Default.LocationOn,Modifier.weight(1f)){page="Work Sites";load("Work Sites")}}}
      item{Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){DashboardAction("Quotations",Icons.Default.RequestQuote,Modifier.weight(1f)){page="Quotations";load("Quotations")};DashboardAction("Messages",Icons.Default.Chat,Modifier.weight(1f)){page="Chat";load("Chat")}}}
     if(page=="Expenses"&&role=="staff")item{
      val reportEntries=rows.filter{it.optString("status")=="draft"&&runCatching{val d=LocalDate.parse(it.optString("expense_date"));!d.isBefore(LocalDate.parse(expenseReportFrom))&&!d.isAfter(LocalDate.parse(expenseReportTo))}.getOrDefault(false)}
      val travelTotal=reportEntries.filter{it.optString("expense_type").contains("travel",true)}.sumOf{it.optDouble("amount")}
      val materialTotal=reportEntries.filter{it.optString("expense_type").contains("material",true)}.sumOf{it.optDouble("amount")}
      val otherTotal=reportEntries.filter{!it.optString("expense_type").contains("travel",true)&&!it.optString("expense_type").contains("material",true)}.sumOf{it.optDouble("amount")}
      val reportTotal=reportEntries.sumOf{it.optDouble("amount")}
      Card(colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(20.dp)){
       Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
        Text("Submit expense report",color=Navy,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.titleMedium)
        Text("Choose a date range. Unsubmitted daily entries in this period will be grouped into one reimbursement report.",color=Color.Gray,style=MaterialTheme.typography.bodySmall)
        OutlinedTextField(expenseReportFrom,{expenseReportFrom=it},label={Text("From date (YYYY-MM-DD)")},singleLine=true,modifier=Modifier.fillMaxWidth())
        OutlinedTextField(expenseReportTo,{expenseReportTo=it},label={Text("To date (YYYY-MM-DD)")},singleLine=true,modifier=Modifier.fillMaxWidth())
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)){
         ExpenseSummaryTile("Travel",travelTotal,Modifier.weight(1f),Blue)
         ExpenseSummaryTile("Material",materialTotal,Modifier.weight(1f),Orange)
         ExpenseSummaryTile("Other",otherTotal,Modifier.weight(1f),Teal)
        }
        Card(colors=CardDefaults.cardColors(containerColor=Navy),shape=RoundedCornerShape(12.dp)){Row(Modifier.fillMaxWidth().padding(14.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Column{Text("TOTAL EXPENSES",color=Color(0xFFDCE6F5),fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelSmall);Text(reportEntries.size.toString()+" unsubmitted entries",color=Color(0xFFDCE6F5),style=MaterialTheme.typography.bodySmall)};Text("₹"+String.format(java.util.Locale.US,"%,.2f",reportTotal),color=Color.White,fontWeight=FontWeight.ExtraBold,style=MaterialTheme.typography.titleLarge)}}

        Button(enabled=!loading,onClick={
         val s=session?:return@Button
         scope.launch{loading=true;error="";try{
          val from=LocalDate.parse(expenseReportFrom);val to=LocalDate.parse(expenseReportTo);if(to.isBefore(from))throw IllegalArgumentException("End date must be on or after start date.")
          val entries=api.loadWorkspace(s,"Expenses","staff").filter{it.optString("status")=="draft"&&runCatching{val d=LocalDate.parse(it.optString("expense_date"));!d.isBefore(from)&&!d.isAfter(to)}.getOrDefault(false)}
          if(entries.isEmpty())throw IllegalStateException("No unsubmitted expenses found in this date range.")
          val reportId=java.util.UUID.randomUUID().toString();val org=api.organizationId(s)
          val report=JSONObject().put("id",reportId).put("organization_id",org).put("employee_id",api.employeeId(s)).put("employee_name",name).put("from_date",from.toString()).put("to_date",to.toString()).put("status","draft")
          api.insertRecord("expense_reports",report,s)
          entries.forEach{api.updateRecord("task_expenses",it.getString("id"),JSONObject().put("expense_report_id",reportId),s)}
          api.updateRecord("expense_reports",reportId,JSONObject().put("status","submitted").put("submitted_at",Instant.now().toString()),s)
          notice="Expense report submitted with "+entries.size+" entries.";load("Expenses")
         }catch(e:Exception){error=e.message?: "Could not submit expense report."};loading=false}
        },modifier=Modifier.fillMaxWidth()){Icon(Icons.Default.Send,null);Spacer(Modifier.width(8.dp));Text("Submit date-range report")}
       }
      }
     }
     }else if(rows.isEmpty()&&!loading){item{Card(colors=CardDefaults.cardColors(containerColor=Color.White)){Text("No records found.",Modifier.padding(22.dp),color=Color.Gray)}}}
     else{
      items(if(page=="Expenses"&&expenseFilterReportId.isNotBlank())rows.filter{it.optString("expense_report_id")==expenseFilterReportId}else rows){row->
       val heading=when(page){"Attendance","Leave Requests","Salary Management","Salary","Salary Payments"->row.optString("_employee_name").ifBlank{row.optString("full_name")}.ifBlank{"Employee"};"Inventory"->row.optString("item_name").ifBlank{"Inventory item"};"Equipment Register"->row.optString("equipment_code").ifBlank{row.optString("equipment_type")};"AMC & Warranty"->row.optString("contract_number").ifBlank{"Service contract"};"Service Visits","My Service Visits"->row.optString("contract_number").ifBlank{"Scheduled service visit"};else->listOf(row.optString("site_name"),row.optString("original_name"),row.optString("invoice_number"),row.optString("quotation_number"),row.optString("title"),row.optString("subject"),row.optString("work_done"),row.optString("customer_name"),row.optString("full_name"),row.optString("employee_name")).firstOrNull{it.isNotBlank()} ?: "Record"}
       val sub=if(page=="Work Sites")row.optString("site_address") else if(page=="Customers")row.optString("billing_address").ifBlank{listOf(row.optString("area"),row.optString("city"),row.optString("state"),row.optString("pincode")).filter{it.isNotBlank()}.joinToString(", ")} else if(page=="Documents")row.optString("mime_type")+" · "+String.format(java.util.Locale.US,"%.1f KB",row.optLong("size_bytes")/1024.0) else if(page=="Invoices"||page=="Quotations") "Total ₹%.2f".format(row.optDouble("grand_total")) else if(page=="Inventory")row.optString("item_code")+" · "+row.optString("category")+" · "+row.optString("quantity")+" "+row.optString("unit") else if(page=="Equipment Register")row.optString("equipment_type")+" · "+row.optString("status").uppercase() else if(page=="AMC & Warranty")row.optString("contract_type")+" · "+(if(row.optString("status")=="active"&&runCatching{LocalDate.parse(row.optString("completion_date")).isBefore(LocalDate.now())}.getOrDefault(false))"EXPIRED" else row.optString("status").replace("_"," ").uppercase()) else if(page=="Service Visits"||page=="My Service Visits")"Visit "+row.optString("visit_number")+" · "+row.optString("status").uppercase() else row.optString("description").takeUnless{it=="null"}.orEmpty().ifBlank{row.optString("status").takeUnless{it=="null"}.orEmpty()}
       Card(colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(16.dp)){
        Column(Modifier.fillMaxWidth().padding(16.dp)){
         Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
          Box(Modifier.width(5.dp).height(42.dp).background(when(page){"Customers"->Orange;"Employees"->Teal;"Tasks & Work","My Tasks"->Blue;"Complaints","My Complaints"->Violet;"Invoices"->Teal;"Quotations"->Orange;else->Blue},RoundedCornerShape(4.dp)))
          Spacer(Modifier.width(11.dp))
          Column(Modifier.weight(1f)){Text(heading,color=Navy,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.titleMedium);Text(page.uppercase(),color=when(page){"Customers"->Orange;"Employees"->Teal;"Invoices"->Teal;"Quotations"->Orange;else->Blue},style=MaterialTheme.typography.labelSmall,fontWeight=FontWeight.Bold)}
         }
         if(sub.isNotBlank())Text(sub,color=Color(0xFF59677A),modifier=Modifier.padding(top=8.dp))
         if(page in listOf("Tasks & Work","My Tasks","Complaints","My Complaints")){
          val customerName=row.optString("_customer_name").ifBlank{row.optString("applicant_name").takeUnless{it=="null"}.orEmpty()}.ifBlank{"Customer details unavailable"}
          val customerPhone=row.optString("_customer_phone").ifBlank{row.optString("contact").takeUnless{it=="null"}.orEmpty()}
          val siteName=row.optString("_site_name")
          val siteAddress=row.optString("_site_address").ifBlank{row.optString("site_address").takeUnless{it=="null"}.orEmpty()}
          val siteContact=row.optString("_site_contact_name").ifBlank{row.optString("site_contact_name").takeUnless{it=="null"}.orEmpty()}
          val siteDesignation=row.optString("_site_contact_designation")
          val sitePhone=row.optString("_site_contact_phone").ifBlank{row.optString("site_contact_phone").takeUnless{it=="null"}.orEmpty()}
          if(row.optString("service_type").isNotBlank())Text("SERVICE TYPE · "+row.optString("service_type"),color=Blue,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelSmall,modifier=Modifier.padding(top=7.dp))
          if(row.optString("priority").isNotBlank())Text("Priority · "+row.optString("priority").uppercase(),color=if(row.optString("priority")=="urgent"||row.optString("priority")=="high")Orange else Color.Gray,style=MaterialTheme.typography.bodySmall)
          Column(Modifier.fillMaxWidth().padding(top=10.dp).background(Color(0xFFF3F6FB),RoundedCornerShape(10.dp)).padding(12.dp),verticalArrangement=Arrangement.spacedBy(4.dp)){
           Text("CUSTOMER",color=Blue,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelSmall)
           Text(customerName,color=Navy,fontWeight=FontWeight.SemiBold)

           if(customerPhone.isNotBlank())Row(verticalAlignment=Alignment.CenterVertically){Text("Customer phone: "+customerPhone,color=Color(0xFF59677A),style=MaterialTheme.typography.bodySmall);Spacer(Modifier.weight(1f));TextButton(onClick={context.startActivity(Intent(Intent.ACTION_DIAL,Uri.parse("tel:"+Uri.encode(customerPhone))))}){Icon(Icons.Default.Call,null);Text("Call")}}
           if(siteName.isNotBlank()||siteAddress.isNotBlank()){
            Divider(color=Color(0xFFDCE4EF))
            Text("WORK SITE"+if(siteName.isNotBlank())" · "+siteName else "",color=Teal,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelSmall)
            if(siteAddress.isNotBlank())Text(siteAddress,color=Color(0xFF59677A),style=MaterialTheme.typography.bodySmall)
            if(siteContact.isNotBlank())Text("Site contact: "+siteContact+(if(siteDesignation.isNotBlank())" · "+siteDesignation else ""),color=Navy,style=MaterialTheme.typography.bodySmall)
            if(sitePhone.isNotBlank())Row(verticalAlignment=Alignment.CenterVertically){Text("Site mobile: "+sitePhone,color=Color(0xFF59677A),style=MaterialTheme.typography.bodySmall);Spacer(Modifier.weight(1f));TextButton(onClick={context.startActivity(Intent(Intent.ACTION_DIAL,Uri.parse("tel:"+Uri.encode(sitePhone))))}){Icon(Icons.Default.Call,null);Text("Call")}}
            if(siteAddress.isNotBlank())TextButton(onClick={val lat=row.optString("_site_latitude");val lon=row.optString("_site_longitude");val uri=if(lat.isNotBlank()&&lon.isNotBlank()&&lat!="null"&&lon!="null")Uri.parse("geo:$lat,$lon?q=$lat,$lon("+Uri.encode(siteName)+")") else Uri.parse("geo:0,0?q="+Uri.encode(siteAddress));context.startActivity(Intent(Intent.ACTION_VIEW,uri))}){Icon(Icons.Default.Map,null);Spacer(Modifier.width(5.dp));Text("Open in Maps")}
           }
           if(row.optString("_customer_name").isBlank()&&row.optString("applicant_name").isBlank())Text("Link this task to a customer to show the customer name here.",color=Orange,style=MaterialTheme.typography.bodySmall)
          }
         }

         if(page=="Attendance"){
          Text("Employee: "+row.optString("_employee_name").ifBlank{"Employee name unavailable"},color=Color.Gray,style=MaterialTheme.typography.bodySmall)
          Text("Date: "+displayBizDate(row.optString("attendance_date"),dateFormat)+" · "+row.optString("status").replace("_"," ").uppercase(),color=Navy,fontWeight=FontWeight.SemiBold)
          Text("In: "+row.optString("check_in").ifBlank{"—"}+"   Out: "+row.optString("check_out").ifBlank{"—"},color=Color.Gray,style=MaterialTheme.typography.bodySmall)
          if(role=="admin")TextButton(onClick={attendanceEditTarget=row;attendanceStatus=row.optString("status").ifBlank{"present"}}){Text("Correct attendance")}
         }
         if(page=="Leave Requests"){
          Text("Employee: "+row.optString("_employee_name").ifBlank{"Employee name unavailable"},color=Color.Gray,style=MaterialTheme.typography.bodySmall)
          Text(row.optString("leave_type")+" · "+displayBizDate(row.optString("start_date"),dateFormat)+" to "+displayBizDate(row.optString("end_date"),dateFormat),color=Navy,fontWeight=FontWeight.SemiBold)
          Text(row.optString("reason"),color=Color.Gray)
          Text("Status: "+row.optString("status").uppercase(),color=if(row.optString("status")=="approved")Teal else Orange,fontWeight=FontWeight.Bold)
          if(role=="admin"&&row.optString("status")=="pending")Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
           TextButton(onClick={val s=session?:return@TextButton;scope.launch{try{api.updateRecord("leave_requests",row.getString("id"),JSONObject().put("status","approved").put("reviewed_by",s.userId).put("reviewed_at",Instant.now().toString()),s);notice="Leave approved.";load("Leave Requests")}catch(e:Exception){error=e.message?: "Could not approve leave."}}}){Text("Approve")}
           TextButton(onClick={val s=session?:return@TextButton;scope.launch{try{api.updateRecord("leave_requests",row.getString("id"),JSONObject().put("status","rejected").put("reviewed_by",s.userId).put("reviewed_at",Instant.now().toString()),s);notice="Leave rejected.";load("Leave Requests")}catch(e:Exception){error=e.message?: "Could not reject leave."}}}){Text("Reject")}
          }
         }
         if(page=="Salary Management"){
          Text("Monthly fixed salary: ₹"+String.format(java.util.Locale.US,"%.2f",row.optDouble("base_salary")+row.optDouble("hra")+row.optDouble("other_allowances")),color=Navy,fontWeight=FontWeight.Bold)
          Text("Basic ₹"+row.optString("base_salary")+" · HRA ₹"+row.optString("hra")+" · Allowances ₹"+row.optString("other_allowances"),color=Color.Gray,style=MaterialTheme.typography.bodySmall)
          Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
           TextButton(onClick={salaryTarget=row;salaryBasic=row.optString("base_salary","0");salaryHra=row.optString("hra","0");salaryAllowances=row.optString("other_allowances","0");salaryFixedDeductions=row.optString("default_deductions","0");salaryWorkingDays=row.optString("standard_working_days","26")}){Text("Edit salary")}
           TextButton(onClick={salaryGenerateTarget=row;salaryMonth=LocalDate.now().withDayOfMonth(1).toString();salaryWorkingDays=row.optString("standard_working_days","26");salaryPayableDays=salaryWorkingDays;salaryPaidLeaveDays="0";salaryIncentive="0";salaryDeduction=row.optString("default_deductions","0")}){Text("Generate payroll")}
          }
         }
         if(page=="Salary"||page=="Salary Payments"){
          val salaryNet=row.optDouble("net_amount")
          Text("Salary period: "+displayBizDate(row.optString("salary_month"),"MMM yyyy"),color=Color.Gray,style=MaterialTheme.typography.bodySmall)
          Card(colors=CardDefaults.cardColors(containerColor=Navy),shape=RoundedCornerShape(16.dp),modifier=Modifier.fillMaxWidth().padding(top=8.dp)){Column(Modifier.fillMaxWidth().padding(16.dp)){Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Text("NET SALARY",color=Color(0xFFDCE6F5),fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelMedium);Surface(color=if(row.optString("status")=="paid")Teal else Orange,shape=RoundedCornerShape(20.dp)){Text(row.optString("status").uppercase(),modifier=Modifier.padding(horizontal=10.dp,vertical=5.dp),color=Color.White,style=MaterialTheme.typography.labelSmall,fontWeight=FontWeight.Bold)}};Text("₹"+String.format(java.util.Locale.US,"%,.2f",salaryNet),color=Color.White,fontWeight=FontWeight.ExtraBold,style=MaterialTheme.typography.headlineMedium);if(row.optString("status")=="paid")Text("Paid on "+displayBizDate(row.optString("payment_date"),dateFormat),color=Color(0xFFFFC58E),style=MaterialTheme.typography.bodySmall)}}
          Text("Salary breakdown",color=Navy,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=10.dp))
          listOf("Basic salary" to row.optDouble("basic_amount"),"HRA" to row.optDouble("hra_amount"),"Allowances" to row.optDouble("allowance_amount"),"Incentives / overtime" to row.optDouble("incentive_amount"),"Deductions" to -row.optDouble("deduction_amount")).forEach{(label,amount)->Row(Modifier.fillMaxWidth().padding(vertical=3.dp),horizontalArrangement=Arrangement.SpaceBetween){Text(label,color=Color(0xFF59677A),style=MaterialTheme.typography.bodySmall);Text((if(amount<0)"−" else "")+"₹"+String.format(java.util.Locale.US,"%,.2f",kotlin.math.abs(amount)),color=if(amount<0)Orange else Navy,fontWeight=FontWeight.SemiBold,style=MaterialTheme.typography.bodySmall)}}
          Text("Net payable: ₹"+String.format(java.util.Locale.US,"%.2f",salaryNet),color=Navy,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.titleMedium)
          Text("Gross ₹"+row.optString("gross_amount")+" · Deductions ₹"+row.optString("deduction_amount"),color=Color.Gray,style=MaterialTheme.typography.bodySmall)
          Text("Status: "+row.optString("status").uppercase(),color=if(row.optString("status")=="paid")Teal else Orange,fontWeight=FontWeight.Bold)
          TextButton(onClick={pendingSalaryPdf=row;salaryPdfLauncher.launch("Salary-Slip-"+row.optString("salary_month")+".pdf")}){Icon(Icons.Default.Download,null);Spacer(Modifier.width(6.dp));Text("Download payslip")}
          if(row.optString("status")=="paid")Text("Paid "+row.optString("payment_date")+" via "+row.optString("payment_method")+" · "+row.optString("payment_reference"),color=Teal,style=MaterialTheme.typography.bodySmall)
          if(role=="admin"&&row.optString("status")=="draft")TextButton(onClick={val s=session?:return@TextButton;scope.launch{try{api.updateRecord("salary_payments",row.getString("id"),JSONObject().put("status","approved").put("approved_by",s.userId),s);notice="Payroll approved.";load("Salary Payments")}catch(e:Exception){error=e.message?: "Could not approve payroll."}}}){Text("Approve payroll")}
          if(role=="admin"&&row.optString("status")=="approved")TextButton(onClick={salaryPayTarget=row;salaryPaymentReference="";salaryPaymentMethod="Bank transfer";salaryPaymentDate=LocalDate.now().toString()}){Text("Record payment")}
         }
         if(page=="Inventory"){
          val qty=row.optDouble("quantity");val reorder=row.optDouble("reorder_level")
          Text("Available: "+qty+" "+row.optString("unit")+" · Reorder alert: "+reorder,color=Navy,fontWeight=FontWeight.Bold)
          if(qty<=reorder)Text("LOW STOCK · Replenishment required",color=Color(0xFFB45309),fontWeight=FontWeight.Bold)
          Text("Brand / model: "+listOf(row.optString("brand"),row.optString("model")).filter{it.isNotBlank()}.joinToString(" ").ifBlank{"Not specified"},color=Color.Gray,style=MaterialTheme.typography.bodySmall)
          Text("Store location: "+row.optString("location").ifBlank{"Not specified"},color=Color.Gray,style=MaterialTheme.typography.bodySmall)
          Text("Unit cost ₹"+row.optString("unit_cost")+" · Selling price ₹"+row.optString("selling_price"),color=Color.Gray,style=MaterialTheme.typography.bodySmall)
          if(role=="admin")Row(horizontalArrangement=Arrangement.spacedBy(4.dp)){
           TextButton(onClick={stockEditTarget=row;stockEditName=row.optString("item_name");stockEditCategory=row.optString("category");stockEditBrand=row.optString("brand");stockEditModel=row.optString("model");stockEditUnit=row.optString("unit");stockEditReorder=row.optString("reorder_level");stockEditLocation=row.optString("location");stockEditCost=row.optString("unit_cost");stockEditPrice=row.optString("selling_price")}){Icon(Icons.Default.Edit,null);Text("Edit")}
           TextButton(onClick={stockMovementTarget=row;stockMovementType="receipt";stockMovementQuantity="";stockMovementReference="";stockMovementNotes=""}){Icon(Icons.Default.Add,null);Text("Receive")}
           TextButton(onClick={stockMovementTarget=row;stockMovementType="issue";stockMovementQuantity="";stockMovementReference="";stockMovementNotes=""}){Icon(Icons.Default.Remove,null);Text("Issue")}
           TextButton(onClick={stockMovementTarget=row;stockMovementType="adjustment";stockMovementQuantity=row.optString("quantity");stockMovementReference="";stockMovementNotes="Physical stock count"}){Icon(Icons.Default.Tune,null);Text("Adjust")}
           TextButton(onClick={deleteTarget=row;deleteTable="stock_items"}){Icon(Icons.Default.Delete,null);Text("Delete")}
          }
         }
         if(page=="Equipment Register"){
          Text("Customer: "+row.optString("_customer_name").ifBlank{"Customer"},color=Navy,fontWeight=FontWeight.SemiBold)
          if(row.optString("_site_name").isNotBlank())Text("Work site: "+row.optString("_site_name"),color=Teal)
          Text("Equipment: "+row.optString("equipment_type")+" · "+row.optString("brand")+" "+row.optString("model"),color=Color.Gray)
          Text("Serial number: "+row.optString("serial_number").ifBlank{"Not recorded"}+" · Qty: "+row.optString("quantity"),color=Color.Gray,style=MaterialTheme.typography.bodySmall)
          Text("Installed: "+displayBizDate(row.optString("installed_on"),dateFormat)+" · Warranty until: "+displayBizDate(row.optString("warranty_end"),dateFormat),color=Blue,style=MaterialTheme.typography.bodySmall)
          if(row.optString("notes").isNotBlank())Text(row.optString("notes"),color=Color.Gray,style=MaterialTheme.typography.bodySmall)
          if(role=="admin")Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
           TextButton(onClick={equipmentEditTarget=row;equipmentEditSerial=row.optString("serial_number");equipmentEditModel=row.optString("model");equipmentEditStatus=row.optString("status");equipmentEditNotes=row.optString("notes")}){Icon(Icons.Default.Edit,null);Text("Edit")}
           TextButton(onClick={deleteTarget=row;deleteTable="customer_equipment"}){Icon(Icons.Default.Delete,null);Text("Delete")}
          }
         }
         if(page=="AMC & Warranty"){
          Text("Customer: "+row.optString("_customer_name").ifBlank{"Customer"},color=Navy,fontWeight=FontWeight.SemiBold)
          if(row.optString("_site_name").isNotBlank())Text("Covered site: "+row.optString("_site_name"),color=Color.Gray)
          Text("Proposal date: "+displayBizDate(row.optString("proposal_date"),dateFormat),color=Color.Gray,style=MaterialTheme.typography.bodySmall)
          if(row.optString("approved_date").isNotBlank())Text("Approved / start date: "+displayBizDate(row.optString("approved_date"),dateFormat),color=Teal,fontWeight=FontWeight.SemiBold)
          if(row.optString("start_date").isNotBlank()&&row.optString("contract_type")!="AMC")Text("Service start: "+displayBizDate(row.optString("start_date"),dateFormat),color=Teal,fontWeight=FontWeight.SemiBold)
          if(row.optString("completion_date").isNotBlank())Text("One-year completion date: "+displayBizDate(row.optString("completion_date"),dateFormat),color=Orange,fontWeight=FontWeight.Bold)
          Text("Annual value: ₹"+String.format(java.util.Locale.US,"%,.2f",row.optDouble("annual_amount"))+" · "+row.optString("service_frequency"),color=Navy)
          if(row.optString("equipment_summary").isNotBlank())Text("Equipment: "+row.optString("equipment_summary"),color=Color(0xFF59677A),style=MaterialTheme.typography.bodySmall)
          if(row.optString("scope_of_work").isNotBlank())Text("Scope: "+row.optString("scope_of_work"),color=Color(0xFF59677A),style=MaterialTheme.typography.bodySmall)
          if(role=="admin"&&row.optString("status")=="proposal")TextButton(onClick={amcApprovalTarget=row;amcApprovalDate=LocalDate.now().toString()}){Icon(Icons.Default.CheckCircle,null);Text("Approve AMC proposal")}
          if(role=="admin"&&row.optString("contract_type")=="AMC"&&row.optString("status") in listOf("active","expired"))TextButton(onClick={
           amcRenewFromId=row.optString("id");amcContractType="AMC";amcFrequency=row.optString("service_frequency").ifBlank{"Quarterly"};amcAmount=row.optString("annual_amount");amcEquipment=row.optString("equipment_summary");amcScope=row.optString("scope_of_work");amcCoverage=row.optString("coverage_details");amcExclusions=row.optString("exclusions");amcTerms=row.optString("terms");selectedCustomerId=row.optString("customer_id");selectedSiteId=row.optString("site_id").takeUnless{it=="null"}.orEmpty();createMode="amc";scope.launch{try{val s=session?:return@launch;customerOptions=api.loadWorkspace(s,"Customers","admin");siteRows=api.loadCustomerSites(s,"admin")}catch(e:Exception){error=e.message?: "Could not prepare AMC renewal."}}
          }){Icon(Icons.Default.Autorenew,null);Text("Prepare renewal proposal")}
          if(role=="admin")TextButton(onClick={deleteTarget=row;deleteTable="service_contracts"}){Icon(Icons.Default.Delete,null);Text("Delete contract")}
         }
         if(page=="Service Visits"||page=="My Service Visits"){
          Text("Customer: "+row.optString("customer_name").ifBlank{"Customer name unavailable"},color=Navy,fontWeight=FontWeight.SemiBold)
          if(row.optString("site_name").isNotBlank())Text("Work site: "+row.optString("site_name"),color=Color.Gray)
          if(row.optString("site_address").isNotBlank())Text(row.optString("site_address"),color=Color.Gray,style=MaterialTheme.typography.bodySmall)
          Text("Due date: "+displayBizDate(row.optString("due_date"),dateFormat)+" · Visit "+row.optString("visit_number"),color=Blue,fontWeight=FontWeight.SemiBold)
          Text("Assigned engineer: "+row.optString("_assigned_to_name").ifBlank{"Not assigned"},color=Color.Gray,style=MaterialTheme.typography.bodySmall)
          if(row.optString("status")=="completed")Text("Completed: "+row.optString("completion_notes"),color=Teal,style=MaterialTheme.typography.bodySmall)
          if(role=="admin"&&row.optString("status") in listOf("scheduled","assigned"))TextButton(onClick={scope.launch{try{employeeRows=api.loadWorkspace(session!!,"Employees","admin");visitAssignTarget=row;visitAssignSelected=row.optString("assigned_to")}catch(e:Exception){error=e.message?: "Could not load engineers"}}}){Icon(Icons.Default.PersonAdd,null);Text("Assign engineer")}
          if(role=="staff"&&row.optString("assigned_to")==session?.userId&&row.optString("status") in listOf("assigned","scheduled","in_progress"))TextButton(onClick={visitCompleteTarget=row;visitCompletionNotes=""}){Icon(Icons.Default.TaskAlt,null);Text("Complete service visit")}
         }
         if(page=="Work Sites"){
          val contact=row.optString("contact_person");val phone=row.optString("contact_phone");val designation=row.optString("contact_designation")
          if(contact.isNotBlank())Text("Site contact: "+contact+(if(designation.isNotBlank())" · "+designation else ""),color=Teal,style=MaterialTheme.typography.bodySmall,modifier=Modifier.padding(top=5.dp))
          if(phone.isNotBlank())Text("Site mobile: "+phone,color=Color(0xFF59677A),style=MaterialTheme.typography.bodySmall)
         }
         Row(Modifier.fillMaxWidth().padding(top=8.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){
          OutlinedButton(onClick={selectedRecord=row},modifier=Modifier.weight(1f),contentPadding=PaddingValues(horizontal=8.dp,vertical=5.dp)){Icon(Icons.Default.Visibility,null,Modifier.size(17.dp));Spacer(Modifier.width(5.dp));Text("View details")}
          if(page=="Employees"&&role=="admin")TextButton(onClick={scope.launch{try{val s=session?:return@launch;val existing=api.loadWorkspace(s,"Salary Management","admin").firstOrNull{it.optString("employee_id")==row.optString("id")};salaryTarget=existing?:JSONObject().put("employee_id",row.optString("id"));salaryBasic=salaryTarget!!.optString("base_salary","0");salaryHra=salaryTarget!!.optString("hra","0");salaryAllowances=salaryTarget!!.optString("other_allowances","0");salaryFixedDeductions=salaryTarget!!.optString("default_deductions","0");salaryWorkingDays=salaryTarget!!.optString("standard_working_days","26")}catch(e:Exception){error=e.message?: "Could not load salary profile."}}}){Icon(Icons.Default.Payments,null);Text("Manage salary")}
         if(page=="Work Sites"&&row.optString("site_address").isNotBlank()){
           OutlinedButton(onClick={
            val lat=row.optString("latitude");val lon=row.optString("longitude")
            val uri=if(lat.isNotBlank()&&lon.isNotBlank())Uri.parse("geo:$lat,$lon?q=$lat,$lon("+Uri.encode(row.optString("site_name"))+")") else Uri.parse("geo:0,0?q="+Uri.encode(row.optString("site_address")))
            context.startActivity(Intent(Intent.ACTION_VIEW,uri))
           },modifier=Modifier.weight(1f),contentPadding=PaddingValues(horizontal=8.dp,vertical=5.dp)){Icon(Icons.Default.Map,null,Modifier.size(17.dp));Spacer(Modifier.width(5.dp));Text("Navigate")}
          }
           if (role in listOf("admin","staff") && page in listOf("Customers", "Employees", "Tasks & Work", "Complaints")) {
            Button(
             onClick = {
              if (page == "Customers") {
               editCustomer = row
               editCustomerName = row.optString("customer_name")
               editCustomerPhone = row.optString("phone")
               editCustomerContactPerson=row.optString("contact_person");editCustomerEmail=row.optString("email");editCustomerGstin=row.optString("gstin")
               editCustomerFlat=row.optString("flat_number");editCustomerFloor=row.optString("floor_number");editCustomerBuilding=row.optString("building_name");editCustomerStreet=row.optString("street").ifBlank{row.optString("billing_address")};editCustomerArea=row.optString("area");editCustomerLandmark=row.optString("landmark");editCustomerCity=row.optString("city");editCustomerState=row.optString("state");editCustomerPincode=row.optString("pincode");editCustomerCountry=row.optString("country").ifBlank{"India"};editCustomerLatitude=row.optString("latitude").takeUnless{it=="null"}.orEmpty();editCustomerLongitude=row.optString("longitude").takeUnless{it=="null"}.orEmpty()
               editBillingAddress = row.optString("billing_address")
               editShippingAddress = row.optString("shipping_address")
               editCustomerStatus = row.optString("status").ifBlank { "active" }
              } else {
               editGenericRecord = row
               editGenericField1 = when (page) {
                "Employees" -> row.optString("full_name")
                "Tasks & Work" -> row.optString("title")
                else -> row.optString("subject")
               }
               editGenericField2 = when (page) {
                "Employees" -> row.optString("designation")
                else -> row.optString("description")
               }
               editGenericField3 = if (page == "Employees") row.optString("employment_status") else row.optString("status")
               if(page=="Employees"){editEmployeeUsername=row.optString("staff_username");editEmployeePassword=""}
              }
             },
             modifier = Modifier.weight(1f),
             contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp),
             colors = ButtonDefaults.buttonColors(containerColor = Orange)
            ) {
             Icon(Icons.Default.Edit, null, Modifier.size(17.dp))
             Spacer(Modifier.width(5.dp))
             Text("Edit")
            }
           }
         }
         if(page=="Complaints"||page=="My Complaints"){
          Text("Complaint details",color=Blue,fontWeight=FontWeight.SemiBold,style=MaterialTheme.typography.labelMedium,modifier=Modifier.padding(top=6.dp))
          val category=row.optString("category")
          val priority=row.optString("priority")
          if(category.isNotBlank()||priority.isNotBlank())Text(listOf(category,priority.replaceFirstChar{it.uppercase()}).filter{it.isNotBlank()}.joinToString(" · "),color=Color.Gray,style=MaterialTheme.typography.bodySmall,modifier=Modifier.padding(top=4.dp))
          val resolution=row.optString("resolution_notes").ifBlank{row.optString("completion_report")}
          if(resolution.isNotBlank())Text("Resolution: $resolution",color=Color(0xFF237447),style=MaterialTheme.typography.bodySmall,modifier=Modifier.padding(top=6.dp))
         }
         if(page=="Documents")TextButton(onClick={val s=session?:return@TextButton;scope.launch{try{val url=api.createSignedDownloadUrl(row.optString("bucket_id"),row.optString("object_path"),300,s);context.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))}catch(e:Exception){error=e.message?:"Could not open document."}}}){Icon(Icons.Default.Download,null);Text("Open / download")}
          if(page=="Invoices"||page=="Quotations")TextButton(onClick={selectedDocument=row}){Text("View document details")}
         if(page=="Reports"||page=="My Reports"){
          Text(row.optString("work_done"),color=Color(0xFF526176),modifier=Modifier.padding(top=5.dp))
          if(row.optString("_submitted_by_name").isNotBlank())Text("Submitted by: "+row.optString("_submitted_by_name"),color=Color.Gray,style=MaterialTheme.typography.bodySmall)
          Text("Task: "+row.optString("_task_name").ifBlank{"Task details unavailable"},color=Color.Gray,style=MaterialTheme.typography.labelSmall)
          Text("Review: "+row.optString("report_status").replace("_"," ").uppercase(),color=Orange,style=MaterialTheme.typography.labelMedium,modifier=Modifier.padding(top=5.dp))
          if(row.optString("manager_feedback").isNotBlank())Text("Manager feedback: "+row.optString("manager_feedback"),color=Color(0xFF237447),style=MaterialTheme.typography.bodySmall)
          if(role=="admin"&&row.optString("report_status")=="pending_review")TextButton(onClick={selectedReview=row;reviewFeedback=""}){Text("Review report")}
         }
         if(page=="Expense Reports"){
          Text("Period: "+displayBizDate(row.optString("from_date"),dateFormat)+" – "+displayBizDate(row.optString("to_date"),dateFormat),color=Color.Gray,style=MaterialTheme.typography.bodySmall)
          Text("Total reimbursement: ₹"+String.format(java.util.Locale.US,"%.2f",row.optDouble("total_amount")),color=Navy,fontWeight=FontWeight.Bold)
          Text("Employee: "+row.optString("_employee_name").ifBlank{row.optString("employee_name").ifBlank{"Employee name unavailable"}},color=Color.Gray,style=MaterialTheme.typography.bodySmall)
          Text("Status: "+row.optString("status").replace("_"," ").uppercase(),color=if(row.optString("status")=="paid")Teal else Orange,fontWeight=FontWeight.Bold)
          if(row.optString("manager_feedback").isNotBlank())Text("Admin note: "+row.optString("manager_feedback"),color=Color.Gray,style=MaterialTheme.typography.bodySmall)
          if(role=="admin"&&row.optString("status")=="submitted")Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
           TextButton(onClick={val s=session?:return@TextButton;scope.launch{try{api.updateRecord("expense_reports",row.getString("id"),JSONObject().put("status","approved").put("reviewed_by",s.userId).put("manager_feedback","Approved for reimbursement"),s);notice="Expense report approved.";load("Expense Reports")}catch(e:Exception){error=e.message?: "Approval failed."}}}){Text("Approve")}
           TextButton(onClick={val s=session?:return@TextButton;scope.launch{try{api.updateRecord("expense_reports",row.getString("id"),JSONObject().put("status","rejected").put("reviewed_by",s.userId).put("manager_feedback","Rejected by admin"),s);notice="Expense report rejected.";load("Expense Reports")}catch(e:Exception){error=e.message?: "Rejection failed."}}}){Text("Reject")}
          }
          if(role=="admin"&&row.optString("status")=="approved")TextButton(onClick={expensePayTarget=row;expensePaymentReference="";expensePaymentMethod="Bank transfer"}){Text("Record disbursement")}
          TextButton(onClick={expenseFilterReportId=row.getString("id");page="Expenses";load("Expenses")}){Text("View report entries")}
          if(row.optString("status")=="paid")Text("Paid via "+row.optString("payment_method")+" · "+row.optString("payment_reference"),color=Teal,style=MaterialTheme.typography.bodySmall)
         }
         if(page=="Expenses"){
          Text(row.optString("expense_type").replace("_"," ").uppercase()+" · ₹"+row.optString("amount"),color=Navy,fontWeight=FontWeight.Bold)
          Text(row.optString("description"),color=Color(0xFF59677A))
          if(row.optString("_submitted_by_name").isNotBlank())Text("Recorded by: "+row.optString("_submitted_by_name"),color=Color.Gray,style=MaterialTheme.typography.bodySmall)
          Text("Date: "+displayBizDate(row.optString("expense_date"),dateFormat),color=Color.Gray,style=MaterialTheme.typography.bodySmall)
          val receiptPaths=row.optJSONArray("receipt_paths")?:JSONArray();if(receiptPaths.length()>0)TextButton(onClick={val s=session?:return@TextButton;scope.launch{try{val url=api.createSignedDownloadUrl("task-expenses",receiptPaths.getString(0),300,s);context.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(url)))}catch(e:Exception){error=e.message?: "Could not open receipt."}}}){Icon(Icons.Default.Receipt,null);Text("View receipt")}
          if(row.optString("vendor_name").isNotBlank())Text("Vendor: "+row.optString("vendor_name"),color=Color.Gray,style=MaterialTheme.typography.bodySmall)
          Text("Assignment: "+row.optString("_task_name").ifBlank{row.optString("_complaint_name").ifBlank{"Work assignment unavailable"}},color=Blue,style=MaterialTheme.typography.bodySmall)
          if(row.optString("_customer_name").isNotBlank())Text("Customer: "+row.optString("_customer_name")+(if(row.optString("_site_name").isNotBlank())" · "+row.optString("_site_name") else ""),color=Color.Gray,style=MaterialTheme.typography.bodySmall)
          Text("Status: "+row.optString("status").replace("_"," ").uppercase(),color=if(row.optString("status")=="approved")Teal else Orange,style=MaterialTheme.typography.labelMedium)
          if(false){
           Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
            TextButton(onClick={val currentSession=session;if(currentSession!=null)scope.launch{try{api.updateRecord("task_expenses",row.getString("id"),JSONObject().put("status","approved").put("reviewed_by",currentSession.userId).put("reviewed_at",Instant.now().toString()),currentSession);notice="Expense approved.";load("Expenses")}catch(e:Exception){error=e.message?: "Expense review failed."}}}){Text("Approve")}
            TextButton(onClick={val currentSession=session;if(currentSession!=null)scope.launch{try{api.updateRecord("task_expenses",row.getString("id"),JSONObject().put("status","rejected").put("reviewed_by",currentSession.userId).put("reviewed_at",Instant.now().toString()).put("manager_feedback","Rejected by manager"),currentSession);notice="Expense rejected.";load("Expenses")}catch(e:Exception){error=e.message?: "Expense review failed."}}}){Text("Reject")}
           }
          }
         }
         if(page=="Invoices"||page=="Quotations"){
          if(row.optString("_customer_name").isNotBlank())Text("Customer: "+row.optString("_customer_name"),color=Navy,fontWeight=FontWeight.SemiBold)
         }
         if(page=="Invoices"){
          val total=row.optDouble("grand_total");val paid=row.optDouble("amount_paid");val balance=(total-paid).coerceAtLeast(0.0)
          Text("Paid ₹%.2f · Balance ₹%.2f".format(paid,balance),color=Color.Gray,modifier=Modifier.padding(top=5.dp))
          Text(row.optString("payment_status").replace("_"," ").uppercase(),color=Orange,style=MaterialTheme.typography.labelMedium,modifier=Modifier.padding(top=5.dp))
          if(role=="admin"&&balance>0&&row.optString("payment_status")!="cancelled")TextButton(onClick={selectedInvoice=row;paymentAmount="";paymentMethod="UPI";paymentReference=""}){Text("Record payment")}
         }else if(page=="Quotations"){
          Text(row.optString("status").replace("_"," ").uppercase(),color=Orange,style=MaterialTheme.typography.labelMedium,modifier=Modifier.padding(top=8.dp))
         }else if(row.optString("status").isNotBlank())Text(row.optString("status").replace("_"," ").uppercase(),color=Orange,style=MaterialTheme.typography.labelMedium,modifier=Modifier.padding(top=8.dp))
         if(role=="staff"&&page=="My Tasks"){
          TextButton(onClick={reportTask=row;reportText="";reportIsComplaint=false}){Text("Submit work report")}
         }
         if(role=="staff"&&page=="My Tasks")TextButton(onClick={expenseTarget=row;expenseIsComplaint=false;expenseType="travel";expenseDescription="";expenseAmount="";expenseVendor="";expenseQuantity="";expenseUnit="";expenseTravelMode="Two-wheeler";expenseFrom="";expenseTo="";expenseDistance="";expenseReceipt=null}){Icon(Icons.Default.ReceiptLong,null);Text("Add expense")}
         if(role=="admin"&&page in listOf("Complaints","Tasks & Work","Quotations","Invoices"))TextButton(onClick={deleteTarget=row;deleteTable=when(page){"Complaints"->"grievances";"Tasks & Work"->"tasks";"Quotations"->"quotations";else->"invoices"}}){Icon(Icons.Default.Delete,null);Text("Delete record")}
         if((page=="Complaints"||page=="Tasks & Work")&&role=="admin"){
          TextButton(onClick={
           val s=session?:return@TextButton
           scope.launch{try{employeeRows=api.loadWorkspace(s,"Employees","admin");assignTarget=row;assignSelected=""}catch(e:Exception){error=e.message?: "Could not load employees"}}
          }){Text(if(page=="Complaints")"Assign complaint" else "Assign task")}
         }
         if(page=="Complaints"&&role=="staff"){
          TextButton(onClick={reportTask=row;reportText="";reportIsComplaint=true}){Text("Submit completion report")}
          TextButton(onClick={expenseTarget=row;expenseIsComplaint=true;expenseType="travel";expenseDescription="";expenseAmount="";expenseVendor="";expenseQuantity="";expenseUnit="";expenseTravelMode="Two-wheeler";expenseFrom="";expenseTo="";expenseDistance="";expenseReceipt=null}){Icon(Icons.Default.ReceiptLong,null);Text("Add expense")}
         }
        }
       }
      }
     }
    }
    if(page=="Documents"&&role in listOf("admin","staff")){Button(onClick={documentPicker.launch(arrayOf("image/*","application/pdf","application/msword","application/vnd.openxmlformats-officedocument.wordprocessingml.document","application/vnd.ms-excel","application/vnd.openxmlformats-officedocument.spreadsheetml.sheet","text/plain"))},modifier=Modifier.fillMaxWidth().padding(horizontal=16.dp,vertical=8.dp),enabled=!loading){Icon(Icons.Default.CloudUpload,null);Spacer(Modifier.width(8.dp));Text("Upload image or document")}}
     if((role in listOf("admin","staff")&&page in listOf("Customers"))||(role=="admin"&&page in listOf("Tasks & Work","Complaints","Employees","Customers","Work Sites","Quotations","Invoices","AMC & Warranty","Inventory","Equipment Register"))||(role=="customer"&&page in listOf("My Complaints","Work Sites"))){
     Button(onClick={createMode=when(page){"Tasks & Work"->"task";"Employees"->"employee";"Customers"->"customer";"Work Sites"->"site";"Quotations"->"quotation";"Invoices"->"invoice";"AMC & Warranty"->"amc";"Inventory"->"stock";"Equipment Register"->"equipment";else->"complaint"};if(page=="Quotations"||page=="Invoices"||page=="Tasks & Work"||page=="Complaints"||page=="AMC & Warranty"||page=="Equipment Register"){selectedCustomerId="";selectedSiteId="";documentItem="";documentQuantity="1";documentRate="";documentTax="0";documentDiscount="0";scope.launch{try{val s=session?:return@launch;customerOptions=api.loadWorkspace(s,"Customers",role);if(page=="Tasks & Work"||page=="Complaints"||page=="AMC & Warranty"||page=="Equipment Register")siteRows=api.loadCustomerSites(s,"admin")}catch(e:Exception){error=e.message?: "Could not load customers and work sites"}}};title="";description="";employeeName="";employeeDesignation="";employeeUsername="";employeePassword="";customerName="";customerPhone="";customerContactPerson="";customerEmail="";customerGstin="";customerFlat="";customerBuilding="";customerStreet="";customerArea="";customerLandmark="";customerCity="";customerState="";customerPincode="";customerCountry="India";customerLatitude="";customerLongitude="";customerLocationStatus="";billingAddress="";shippingAddress="";sameAddress=true;customerUsername="";customerPassword="";siteName="";siteAddress="";siteContactPerson="";siteContactPhone="";siteNotes="";selectedSiteId="";if(page=="Work Sites"||page=="Equipment Register")selectedCustomerId="";if(page=="Inventory"){stockCode="SKU-"+System.currentTimeMillis();stockName="";stockCategory="CCTV Camera";stockBrand="";stockModel="";stockUnit="Nos";stockQuantity="0";stockReorder="2";stockLocation="Main Store";stockUnitCost="0";stockSellingPrice="0";stockSerialTracking=false};if(page=="Equipment Register"){equipmentCode="EQP-"+System.currentTimeMillis();equipmentType="CCTV Camera";equipmentBrand="";equipmentModel="";equipmentSerial="";equipmentQuantity="1";equipmentInstalledDate=LocalDate.now().toString();equipmentNotes=""};notice="";error="";if(page=="Work Sites"&&role=="admin"){scope.launch{try{customerOptions=api.loadWorkspace(session!!,"Customers","admin")}catch(e:Exception){error=e.message?: "Could not load customers"}}};if(page=="Work Sites"&&role=="customer"){scope.launch{try{siteRows=api.loadCustomerSites(session!!,role)}catch(e:Exception){error=e.message?: "Could not load work sites"}}};if(page=="My Complaints"&&role=="customer"){scope.launch{try{siteRows=api.loadCustomerSites(session!!,role)}catch(e:Exception){error=e.message?: "Could not load work sites"}}}},modifier=Modifier.fillMaxWidth().padding(horizontal=16.dp,vertical=8.dp)){Icon(Icons.Default.Add,null);Spacer(Modifier.width(8.dp));Text(when(page){"Tasks & Work"->"Create task";"Employees"->"Add employee";"Customers"->"Add customer";"Work Sites"->"Add work site";"Quotations"->"Create quotation";"Invoices"->"Create invoice";"AMC & Warranty"->"New AMC / warranty";"Inventory"->"Add inventory item";"Equipment Register"->"Register equipment";else->"New complaint"})}
    }
    if(role=="staff"&&page=="My Tasks"){
     Text("Select a task to submit your work report.",color=Color.Gray,modifier=Modifier.padding(16.dp))
    }
    if(role=="staff"&&page=="Attendance"){
     val today=LocalDate.now().toString()
     val todayRecord=rows.firstOrNull{it.optString("attendance_date")==today}
     Card(Modifier.fillMaxWidth().padding(horizontal=16.dp,vertical=8.dp),colors=CardDefaults.cardColors(containerColor=Color.White)){
      Column(Modifier.fillMaxWidth().padding(16.dp)){
       Text("Today's attendance",color=Navy,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.titleMedium)
       Box(Modifier.fillMaxWidth().padding(vertical=14.dp),contentAlignment=Alignment.Center){
        Box(Modifier.size(142.dp).border(8.dp,if(todayRecord==null)Orange else Color(0xFF16B85B),CircleShape),contentAlignment=Alignment.Center){
         Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(3.dp)){
          Icon(if(todayRecord==null)Icons.Default.AccessTime else Icons.Default.Check,null,tint=if(todayRecord==null)Orange else Color(0xFF16B85B),modifier=Modifier.size(34.dp))
          Text(if(todayRecord==null)"Not started" else "Present",color=Navy,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.titleMedium)
          Text(if(todayRecord==null)"Awaiting check-in" else todayRecord.optString("check_in").take(5),color=Color.Gray,style=MaterialTheme.typography.bodySmall)
         }
        }
       }
       Text(if(todayRecord==null)"Check in when you arrive at work." else if(todayRecord.isNull("check_out"))"Checked in · "+todayRecord.optString("check_in") else "Completed · "+todayRecord.optString("check_in")+" to "+todayRecord.optString("check_out"),color=Color.Gray,modifier=Modifier.align(Alignment.CenterHorizontally))
       Spacer(Modifier.height(10.dp))
       Button(onClick={
        val s=session?:return@Button
        loading=true;error="";notice=""
        scope.launch{
         try{
          val org=api.organizationId(s)
          val employee=api.employeeId(s)
          if(todayRecord==null){
           val payload=JSONObject().put("organization_id",org).put("employee_id",employee).put("attendance_date",today).put("check_in",Instant.now().toString()).put("status","present").put("recorded_by",s.userId)
           api.insertRecord("attendance_records",payload,s)
           notice="Attendance check-in recorded."
          }else if(todayRecord.isNull("check_out")){
           api.updateRecord("attendance_records",todayRecord.getString("id"),JSONObject().put("check_out",Instant.now().toString()),s)
           notice="Attendance check-out recorded."
          }else{
           notice="Today's attendance is already complete."
          }
          rows=api.loadWorkspace(s,"Attendance",role)
         }catch(e:Exception){error=e.message?: "Attendance could not be saved."}
         loading=false
        }
       },enabled=!loading&&(todayRecord==null||todayRecord.isNull("check_out")),modifier=Modifier.fillMaxWidth()){
        Text(if(todayRecord==null)"Check in" else if(todayRecord.isNull("check_out"))"Check out" else "Attendance completed")
       }
      }
     }
    }

    if(role=="admin"&&page=="Attendance"){
      Card(colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(16.dp)){
       Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
        Text("Manual attendance entry",color=Navy,fontWeight=FontWeight.Bold)
        var employeeMenu by remember{mutableStateOf(false)}
        Box{OutlinedButton(onClick={employeeMenu=true;if(employeeRows.isEmpty())scope.launch{try{employeeRows=api.loadWorkspace(session!!,"Employees","admin")}catch(e:Exception){error=e.message?: "Could not load employees"}}},modifier=Modifier.fillMaxWidth()){Text(employeeRows.firstOrNull{it.optString("id")==attendanceEmployeeId}?.optString("full_name")?:"Select employee by name");Spacer(Modifier.weight(1f));Icon(Icons.Default.ArrowDropDown,null)}
         DropdownMenu(expanded=employeeMenu,onDismissRequest={employeeMenu=false}){employeeRows.filter{it.optString("employment_status")=="active"}.forEach{e->DropdownMenuItem(text={Text(e.optString("full_name")+(if(e.optString("designation").isNotBlank())" · "+e.optString("designation") else ""))},onClick={attendanceEmployeeId=e.optString("id");employeeMenu=false})}}
        }
        OutlinedTextField(attendanceDate,{attendanceDate=it},label={Text("Attendance date (YYYY-MM-DD)")},singleLine=true,modifier=Modifier.fillMaxWidth())
        var attendanceMenu by remember{mutableStateOf(false)}
        Box{OutlinedButton(onClick={attendanceMenu=true},modifier=Modifier.fillMaxWidth()){Text(attendanceStatus.replace("_"," ").uppercase());Spacer(Modifier.weight(1f));Icon(Icons.Default.ArrowDropDown,null)}
         DropdownMenu(expanded=attendanceMenu,onDismissRequest={attendanceMenu=false}){listOf("present","absent","half_day","leave","holiday","weekly_off","late").forEach{v->DropdownMenuItem(text={Text(v.replace("_"," ").uppercase())},onClick={attendanceStatus=v;attendanceMenu=false})}}
        }
        Button(enabled=!loading&&attendanceEmployeeId.isNotBlank(),onClick={val s=session?:return@Button;scope.launch{loading=true;try{val payload=JSONObject().put("organization_id",api.organizationId(s)).put("employee_id",attendanceEmployeeId).put("attendance_date",LocalDate.parse(attendanceDate).toString()).put("status",attendanceStatus).put("recorded_by",s.userId).put("remarks","Manually recorded by admin");val existing=rows.firstOrNull{it.optString("employee_id")==attendanceEmployeeId&&it.optString("attendance_date")==attendanceDate};if(existing!=null)api.updateRecord("attendance_records",existing.getString("id"),JSONObject().put("status",attendanceStatus).put("remarks","Manually updated by admin").put("updated_at",Instant.now().toString()),s) else api.insertRecord("attendance_records",payload,s);notice="Attendance saved.";load("Attendance")}catch(e:Exception){error=e.message?: "Could not save attendance."};loading=false}},modifier=Modifier.fillMaxWidth()){Text("Save attendance")}
       }
      }
    }
    if(page=="Leave Requests"&&role=="staff"){
     Card(colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(16.dp)){
      Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
       Text("Apply for leave",color=Navy,fontWeight=FontWeight.Bold)
       var leaveMenu by remember{mutableStateOf(false)}
       Box{OutlinedButton(onClick={leaveMenu=true},modifier=Modifier.fillMaxWidth()){Text(leaveType);Spacer(Modifier.weight(1f));Icon(Icons.Default.ArrowDropDown,null)}
        DropdownMenu(expanded=leaveMenu,onDismissRequest={leaveMenu=false}){listOf("Casual","Sick","Earned","Unpaid","Emergency").forEach{v->DropdownMenuItem(text={Text(v)},onClick={leaveType=v;leaveMenu=false})}}
       }
       OutlinedTextField(leaveStartDate,{leaveStartDate=it},label={Text("From date (YYYY-MM-DD)")},singleLine=true,modifier=Modifier.fillMaxWidth())
       OutlinedTextField(leaveEndDate,{leaveEndDate=it},label={Text("To date (YYYY-MM-DD)")},singleLine=true,modifier=Modifier.fillMaxWidth())
       OutlinedTextField(leaveReason,{leaveReason=it},label={Text("Reason")},modifier=Modifier.fillMaxWidth(),minLines=2)
       Button(enabled=!loading&&leaveReason.isNotBlank(),onClick={val s=session?:return@Button;scope.launch{loading=true;try{val start=LocalDate.parse(leaveStartDate);val end=LocalDate.parse(leaveEndDate);require(!end.isBefore(start)){"End date must be on or after start date."};val payload=JSONObject().put("organization_id",api.organizationId(s)).put("employee_id",api.employeeId(s)).put("leave_type",leaveType).put("start_date",start.toString()).put("end_date",end.toString()).put("reason",leaveReason.trim()).put("status","pending");api.insertRecord("leave_requests",payload,s);leaveReason="";notice="Leave request submitted.";load("Leave Requests")}catch(e:Exception){error=e.message?: "Could not submit leave request."};loading=false}},modifier=Modifier.fillMaxWidth()){Text("Submit leave request")}
      }
    }
    }
    if(page=="Salary Management"&&role=="admin"){
     Card(colors=CardDefaults.cardColors(containerColor=Color(0xFFFFF4E8)),shape=RoundedCornerShape(16.dp)){
      Text("Configure fixed monthly salary from each employee record. Generate monthly payroll after reviewing attendance and approved leave.",Modifier.padding(16.dp),color=Navy)
     }
    }
  }
  }
 }
 if(assignTarget!=null){
  AlertDialog(
   onDismissRequest={assignTarget=null},
   title={Text(if(page=="Tasks & Work")"Assign task to staff" else "Assign complaint to staff")},
   text={
    Column(Modifier.heightIn(max=360.dp).verticalScroll(androidx.compose.foundation.rememberScrollState())){
     Text("Only active employees with a staff login can receive assignments.",color=Color.Gray,style=MaterialTheme.typography.bodySmall)
     val assignableEmployees=employeeRows.filter{it.optString("employment_status")=="active"&&it.optString("user_id").isNotBlank()}
     if(assignableEmployees.isEmpty())Text("No active staff logins are available. Add an employee and create their staff login first.",color=Color.Gray)
     assignableEmployees.forEach{employee->
      val id=employee.optString("user_id")
      Row(Modifier.fillMaxWidth().padding(vertical=6.dp),verticalAlignment=Alignment.CenterVertically){
       RadioButton(selected=assignSelected==id,onClick={assignSelected=id},enabled=id.isNotBlank())
       Column{Text(employee.optString("full_name"),fontWeight=FontWeight.SemiBold);if(employee.optString("designation").isNotBlank())Text(employee.optString("designation"),color=Color.Gray,style=MaterialTheme.typography.bodySmall)}
      }
     }
    }
   },
   confirmButton={TextButton(onClick={
    val s=session?:return@TextButton
    val target=assignTarget?:return@TextButton
    if(assignSelected.isBlank()){error="Select an employee with an active login.";return@TextButton}
    loading=true
    scope.launch{
     try{
      val isTask=page=="Tasks & Work"
      api.updateRecord(if(isTask)"tasks" else "grievances",target.getString("id"),JSONObject().put("assigned_to",assignSelected).put("status",if(isTask)"pending" else "assigned"),s)
      assignTarget=null;notice=if(isTask)"Task assigned." else "Complaint assigned.";load(page)
     }catch(e:Exception){error=e.message?: "Assignment failed"}
     loading=false
    }
   }){Text("Assign")}},
   dismissButton={TextButton(onClick={assignTarget=null}){Text("Cancel")}}
  )
 }
 if(selectedReview!=null){
  val report=selectedReview!!
  AlertDialog(onDismissRequest={selectedReview=null},title={Text("Review work report")},text={
   Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
    Text(report.optString("work_done"),color=Navy)
    Text("Submitted: "+displayBizDate(report.optString("created_at"),dateFormat),color=Color.Gray,style=MaterialTheme.typography.bodySmall)
    OutlinedTextField(reviewFeedback,{reviewFeedback=it},label={Text("Feedback (required for revision)")},minLines=2,modifier=Modifier.fillMaxWidth())
   }
  },confirmButton={
   TextButton(enabled=!loading,onClick={
    val s=session?:return@TextButton
    if(reviewFeedback.isBlank()){error="Add feedback before requesting a revision.";return@TextButton}
    loading=true;error=""
    scope.launch{try{
     api.updateRecord("task_reports",report.getString("id"),JSONObject().put("report_status","revision_requested").put("manager_feedback",reviewFeedback.trim()),s)
     api.updateRecord("tasks",report.getString("task_id"),JSONObject().put("status","in_progress"),s)
     selectedReview=null;notice="Revision requested. The staff member can submit an updated report.";rows=api.loadWorkspace(s,"Reports",role)
    }catch(e:Exception){error=e.message?:"Could not request revision."}
     loading=false
    }
   }){Text("Request revision")}
   TextButton(enabled=!loading,onClick={
    val s=session?:return@TextButton
    loading=true;error=""
    scope.launch{try{
     api.updateRecord("task_reports",report.getString("id"),JSONObject().put("report_status","approved").put("manager_feedback",reviewFeedback.trim()),s)
     if(report.optString("task_status")=="completed")api.updateRecord("tasks",report.getString("task_id"),JSONObject().put("status","completed"),s)
     selectedReview=null;notice="Work report approved.";rows=api.loadWorkspace(s,"Reports",role)
    }catch(e:Exception){error=e.message?:"Could not approve report."}
     loading=false
    }
   }){Text("Approve report")}
  },dismissButton={TextButton(onClick={selectedReview=null}){Text("Cancel")}})
 }
 if(editGenericRecord!=null){
  val record=editGenericRecord!!
  val table=when(page){"Employees"->"employees";"Tasks & Work"->"tasks";else->"grievances"}
  val field1=when(page){"Employees"->"full_name";"Tasks & Work"->"title";else->"subject"}
  val field2=if(page=="Employees")"designation" else "description"
  val field3=if(page=="Employees")"employment_status" else "status"
  AlertDialog(onDismissRequest={editGenericRecord=null},title={Text("Edit "+page.removeSuffix("s"),color=Navy,fontWeight=FontWeight.Bold)},text={
   Column(Modifier.heightIn(max=420.dp).verticalScroll(androidx.compose.foundation.rememberScrollState()),verticalArrangement=Arrangement.spacedBy(9.dp)){
    OutlinedTextField(editGenericField1,{editGenericField1=it},label={Text(when(page){"Employees"->"Employee name";"Tasks & Work"->"Task title";else->"Complaint subject"})},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(editGenericField2,{editGenericField2=it},label={Text(if(page=="Employees")"Designation" else "Description")},minLines=if(page=="Employees")1 else 2,modifier=Modifier.fillMaxWidth())
    if(page=="Employees"){
     Divider();Text("EMPLOYEE APP LOGIN",color=Teal,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelLarge)
     OutlinedTextField(editEmployeeUsername,{editEmployeeUsername=it.lowercase()},label={Text("Employee username")},singleLine=true,modifier=Modifier.fillMaxWidth())
     OutlinedTextField(editEmployeePassword,{editEmployeePassword=it},label={Text("New password (leave blank to keep current)")},singleLine=true,visualTransformation=PasswordVisualTransformation(),modifier=Modifier.fillMaxWidth())
    }
    val statusOptions=when(page){"Employees"->listOf("active","on_leave","suspended","separated");"Tasks & Work"->listOf("pending","in_progress","blocked","completed","cancelled");else->listOf("received","assigned","in_progress","resolved","closed","rejected")}
    var statusMenuOpen by remember(editGenericRecord){mutableStateOf(false)}
    Box{OutlinedButton(onClick={statusMenuOpen=true},modifier=Modifier.fillMaxWidth()){Text("Status: "+editGenericField3.replace("_"," ").uppercase());Spacer(Modifier.weight(1f));Icon(Icons.Default.ArrowDropDown,null)}
     DropdownMenu(expanded=statusMenuOpen,onDismissRequest={statusMenuOpen=false}){statusOptions.forEach{option->DropdownMenuItem(text={Text(option.replace("_"," ").replaceFirstChar{it.uppercase()})},onClick={editGenericField3=option;statusMenuOpen=false})}}
    }
   }
  },confirmButton={TextButton(enabled=!loading&&editGenericField1.isNotBlank(),onClick={
   val s=session?:return@TextButton
   loading=true;error=""
   scope.launch{try{
    if(page=="Employees"&&(editEmployeeUsername.trim()!=record.optString("staff_username")||editEmployeePassword.isNotBlank())){if(editEmployeeUsername.length<3||editEmployeePassword.length<10)throw IllegalStateException("To change employee login, enter a username of at least 3 characters and a new password of at least 10 characters.");api.invokeFunction("admin-create-staff",JSONObject().put("organization_id",api.organizationId(s)).put("employee_id",record.getString("id")).put("username",editEmployeeUsername.trim()).put("password",editEmployeePassword),s)}
    api.updateRecord(table,record.getString("id"),JSONObject().put(field1,editGenericField1.trim()).put(field2,editGenericField2.trim()).put(field3,editGenericField3.trim()),s)
    editGenericRecord=null;editEmployeePassword="";notice=page.removeSuffix("s")+" updated.";rows=api.loadWorkspace(s,page,role)
   }catch(e:Exception){error=e.message?: "Record update failed."}
    loading=false
   }
  }){Text("Save changes")}},dismissButton={TextButton(onClick={editGenericRecord=null}){Text("Cancel")}})
 }

 if(salaryTarget!=null){
  val target=salaryTarget!!
  AlertDialog(onDismissRequest={salaryTarget=null},title={Text("Employee salary structure",color=Navy,fontWeight=FontWeight.Bold)},text={
   Column(Modifier.heightIn(max=440.dp).verticalScroll(androidx.compose.foundation.rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){
    Text("Monthly fixed components in INR",color=Color.Gray,style=MaterialTheme.typography.bodySmall)
    OutlinedTextField(salaryBasic,{salaryBasic=it},label={Text("Basic salary (₹)")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(salaryHra,{salaryHra=it},label={Text("House rent allowance (₹)")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(salaryAllowances,{salaryAllowances=it},label={Text("Other fixed allowances (₹)")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(salaryFixedDeductions,{salaryFixedDeductions=it},label={Text("Fixed monthly deductions (₹)")},singleLine=true,modifier=Modifier.fillMaxWidth())
    Text("Gross monthly: ₹"+String.format(java.util.Locale.US,"%.2f",(salaryBasic.toDoubleOrNull()?:0.0)+(salaryHra.toDoubleOrNull()?:0.0)+(salaryAllowances.toDoubleOrNull()?:0.0)),color=Navy,fontWeight=FontWeight.Bold)
   }
  },confirmButton={TextButton(enabled=!loading,onClick={val s=session?:return@TextButton;scope.launch{loading=true;try{
   val payload=JSONObject().put("organization_id",api.organizationId(s)).put("employee_id",target.optString("employee_id").ifBlank{target.optString("id")}).put("base_salary",salaryBasic.toDouble()).put("hra",salaryHra.toDouble()).put("other_allowances",salaryAllowances.toDouble()).put("default_deductions",salaryFixedDeductions.toDouble()).put("effective_from",LocalDate.now().toString()).put("is_active",true).put("pay_basis","monthly").put("standard_working_days",salaryWorkingDays.toDouble()).put("created_by",s.userId)
   if(target.has("id"))api.updateRecord("employee_salary_profiles",target.getString("id"),payload,s) else api.insertRecord("employee_salary_profiles",payload,s)
   salaryTarget=null;notice="Salary structure saved.";load("Salary Management")
  }catch(e:Exception){error=e.message?: "Could not save salary structure."};loading=false}}){Text("Save salary")}},dismissButton={TextButton(onClick={salaryTarget=null}){Text("Cancel")}})
 }
 if(salaryGenerateTarget!=null){
  val profile=salaryGenerateTarget!!
  AlertDialog(onDismissRequest={salaryGenerateTarget=null},title={Text("Generate monthly payroll",color=Navy,fontWeight=FontWeight.Bold)},text={
   Column(Modifier.heightIn(max=440.dp).verticalScroll(androidx.compose.foundation.rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){
    Text("Monthly salary: ₹"+String.format(java.util.Locale.US,"%.2f",profile.optDouble("base_salary")+profile.optDouble("hra")+profile.optDouble("other_allowances")),color=Navy,fontWeight=FontWeight.Bold)
    OutlinedTextField(salaryMonth,{salaryMonth=it},label={Text("Payroll month (YYYY-MM-01)")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(salaryWorkingDays,{salaryWorkingDays=it},label={Text("Working days in month")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(salaryPayableDays,{salaryPayableDays=it},label={Text("Payable days (attendance + paid leave)")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(salaryPaidLeaveDays,{salaryPaidLeaveDays=it},label={Text("Paid leave days included")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedButton(onClick={val s=session?:return@OutlinedButton;scope.launch{try{
     val month=LocalDate.parse(salaryMonth);val end=month.withDayOfMonth(month.lengthOfMonth())
     val attendance=api.loadWorkspace(s,"Attendance","admin").filter{it.optString("employee_id")==profile.optString("employee_id")&&runCatching{val d=LocalDate.parse(it.optString("attendance_date"));!d.isBefore(month)&&!d.isAfter(end)}.getOrDefault(false)}
     val attended=attendance.sumOf{when(it.optString("status")){"present","late"->1.0;"half_day"->0.5;else->0.0}}
     val leaves=api.loadWorkspace(s,"Leave Requests","admin").filter{it.optString("employee_id")==profile.optString("employee_id")&&it.optString("status")=="approved"&&it.optString("leave_type").lowercase()!="unpaid"}
     val paidLeave=leaves.sumOf{try{val start=maxOf(LocalDate.parse(it.getString("start_date")),month);val finish=minOf(LocalDate.parse(it.getString("end_date")),end);if(finish.isBefore(start))0.0 else (java.time.temporal.ChronoUnit.DAYS.between(start,finish)+1).toDouble()}catch(_:Exception){0.0}}
     salaryPaidLeaveDays=paidLeave.toString();salaryPayableDays=(attended+paidLeave).toString();notice="Attendance and approved paid leave totals loaded."
    }catch(e:Exception){error=e.message?: "Could not calculate payable days."}}}){Text("Calculate from attendance and approved leave")}

    OutlinedTextField(salaryIncentive,{salaryIncentive=it},label={Text("Incentive / overtime (₹)")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(salaryDeduction,{salaryDeduction=it},label={Text("Total deductions (₹)")},singleLine=true,modifier=Modifier.fillMaxWidth())
    Text("Payroll is prorated using payable days ÷ working days. Verify attendance and approved leave before generation.",color=Color.Gray,style=MaterialTheme.typography.bodySmall)
   }
  },confirmButton={TextButton(enabled=!loading,onClick={val s=session?:return@TextButton;scope.launch{loading=true;try{
   val month=LocalDate.parse(salaryMonth);require(month.dayOfMonth==1){"Use the first day of the payroll month."}
   val working=salaryWorkingDays.toDouble();val payable=salaryPayableDays.toDouble();require(working>0&&payable>=0&&payable<=working){"Payable days must be between zero and working days."}
   val paidLeave=salaryPaidLeaveDays.toDouble();require(paidLeave>=0&&paidLeave<=payable){"Paid leave days must be within payable days."}
   val ratio=payable/working;val basic=profile.optDouble("base_salary")*ratio;val hra=profile.optDouble("hra")*ratio;val allowances=profile.optDouble("other_allowances")*ratio;val incentive=salaryIncentive.toDouble();val deductions=salaryDeduction.toDouble();val gross=basic+hra+allowances+incentive;val net=(gross-deductions).coerceAtLeast(0.0)
   val payload=JSONObject().put("organization_id",api.organizationId(s)).put("employee_id",profile.getString("employee_id")).put("salary_profile_id",profile.getString("id")).put("salary_month",month.toString()).put("working_days",working).put("payable_days",payable).put("paid_leave_days",paidLeave).put("present_days",(payable-paidLeave).coerceAtLeast(0.0)).put("basic_amount",basic).put("hra_amount",hra).put("allowance_amount",allowances).put("incentive_amount",incentive).put("deduction_amount",deductions).put("gross_amount",gross).put("net_amount",net).put("status","draft").put("generated_by",s.userId)
   api.insertRecord("salary_payments",payload,s);salaryGenerateTarget=null;notice="Monthly payroll generated for approval.";load("Salary Payments")
  }catch(e:Exception){error=e.message?: "Could not generate payroll."};loading=false}}){Text("Generate payroll")}},dismissButton={TextButton(onClick={salaryGenerateTarget=null}){Text("Cancel")}})
 }
 if(salaryPayTarget!=null){
  val payroll=salaryPayTarget!!
  AlertDialog(onDismissRequest={salaryPayTarget=null},title={Text("Record salary payment",color=Navy,fontWeight=FontWeight.Bold)},text={
   Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
    Text("Net salary: ₹"+String.format(java.util.Locale.US,"%.2f",payroll.optDouble("net_amount")),color=Navy,fontWeight=FontWeight.Bold)
    OutlinedTextField(salaryPaymentDate,{salaryPaymentDate=it},label={Text("Payment date (YYYY-MM-DD)")},singleLine=true,modifier=Modifier.fillMaxWidth())
    var methodMenu by remember{mutableStateOf(false)}
    Box{OutlinedButton(onClick={methodMenu=true},modifier=Modifier.fillMaxWidth()){Text(salaryPaymentMethod);Spacer(Modifier.weight(1f));Icon(Icons.Default.ArrowDropDown,null)}
     DropdownMenu(expanded=methodMenu,onDismissRequest={methodMenu=false}){listOf("Bank transfer","UPI","Cash","Cheque").forEach{m->DropdownMenuItem(text={Text(m)},onClick={salaryPaymentMethod=m;methodMenu=false})}}
    }
    OutlinedTextField(salaryPaymentReference,{salaryPaymentReference=it},label={Text("UTR / transaction reference")},singleLine=true,modifier=Modifier.fillMaxWidth())
   }
  },confirmButton={TextButton(enabled=!loading,onClick={val s=session?:return@TextButton;scope.launch{loading=true;try{api.updateRecord("salary_payments",payroll.getString("id"),JSONObject().put("status","paid").put("payment_date",LocalDate.parse(salaryPaymentDate).toString()).put("payment_method",salaryPaymentMethod).put("payment_reference",salaryPaymentReference.trim().ifBlank{JSONObject.NULL}).put("paid_by",s.userId),s);salaryPayTarget=null;notice="Salary payment recorded.";load("Salary Payments")}catch(e:Exception){error=e.message?: "Could not record salary payment."};loading=false}}){Text("Confirm paid")}},dismissButton={TextButton(onClick={salaryPayTarget=null}){Text("Cancel")}})
 }
 if(attendanceEditTarget!=null){
  val attendance=attendanceEditTarget!!
  AlertDialog(onDismissRequest={attendanceEditTarget=null},title={Text("Correct attendance",color=Navy,fontWeight=FontWeight.Bold)},text={
   Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
    Text(attendance.optString("_employee_name")+" · "+attendance.optString("attendance_date"),color=Color.Gray)
    var statusMenu by remember{mutableStateOf(false)}
    Box{OutlinedButton(onClick={statusMenu=true},modifier=Modifier.fillMaxWidth()){Text(attendanceStatus.replace("_"," ").uppercase());Spacer(Modifier.weight(1f));Icon(Icons.Default.ArrowDropDown,null)}
     DropdownMenu(expanded=statusMenu,onDismissRequest={statusMenu=false}){listOf("present","absent","half_day","leave","holiday","weekly_off","late").forEach{v->DropdownMenuItem(text={Text(v.replace("_"," ").uppercase())},onClick={attendanceStatus=v;statusMenu=false})}}
    }
   }
  },confirmButton={TextButton(onClick={val s=session?:return@TextButton;scope.launch{try{api.updateRecord("attendance_records",attendance.getString("id"),JSONObject().put("status",attendanceStatus).put("admin_remarks","Corrected by admin").put("updated_at",Instant.now().toString()),s);attendanceEditTarget=null;notice="Attendance corrected.";load("Attendance")}catch(e:Exception){error=e.message?: "Could not update attendance."}}}){Text("Save changes")}},dismissButton={TextButton(onClick={attendanceEditTarget=null}){Text("Cancel")}})
 }
 if(expensePayTarget!=null){
  val report=expensePayTarget!!
  AlertDialog(onDismissRequest={expensePayTarget=null},title={Text("Record reimbursement",color=Navy,fontWeight=FontWeight.Bold)},text={
   Column(verticalArrangement=Arrangement.spacedBy(10.dp)){
    Text("Payable amount: ₹"+String.format(java.util.Locale.US,"%.2f",report.optDouble("total_amount")),color=Navy,fontWeight=FontWeight.Bold)
    var methodMenu by remember{mutableStateOf(false)}
    Box{OutlinedButton(onClick={methodMenu=true},modifier=Modifier.fillMaxWidth()){Text(expensePaymentMethod);Spacer(Modifier.weight(1f));Icon(Icons.Default.ArrowDropDown,null)}
     DropdownMenu(expanded=methodMenu,onDismissRequest={methodMenu=false}){listOf("Bank transfer","UPI","Cash","Cheque").forEach{m->DropdownMenuItem(text={Text(m)},onClick={expensePaymentMethod=m;methodMenu=false})}}
    }
    OutlinedTextField(expensePaymentReference,{expensePaymentReference=it},label={Text("Transaction / UTR / voucher reference")},singleLine=true,modifier=Modifier.fillMaxWidth())
   }
  },confirmButton={TextButton(enabled=!loading,onClick={val s=session?:return@TextButton;loading=true;scope.launch{try{api.updateRecord("expense_reports",report.getString("id"),JSONObject().put("status","paid").put("paid_by",s.userId).put("paid_at",Instant.now().toString()).put("payment_method",expensePaymentMethod).put("payment_reference",expensePaymentReference.trim().ifBlank{JSONObject.NULL}),s);expensePayTarget=null;notice="Reimbursement marked as paid.";load("Expense Reports")}catch(e:Exception){error=e.message?: "Could not record disbursement."};loading=false}}){Text("Confirm paid")}},dismissButton={TextButton(onClick={expensePayTarget=null}){Text("Cancel")}})
 }
 if(expenseTarget!=null){
  val assignment=expenseTarget!!
  val assignmentLabel=if(expenseIsComplaint)"Complaint: "+assignment.optString("subject") else "Task: "+assignment.optString("title")
  AlertDialog(onDismissRequest={expenseTarget=null},title={Text("Daily assignment expense",color=Navy,fontWeight=FontWeight.Bold)},text={
   Column(Modifier.heightIn(max=520.dp).verticalScroll(androidx.compose.foundation.rememberScrollState()),verticalArrangement=Arrangement.spacedBy(9.dp)){
    Text(assignmentLabel,color=Color.Gray,style=MaterialTheme.typography.bodySmall)
    OutlinedTextField(expenseEntryDate,{expenseEntryDate=it},label={Text("Expense date (YYYY-MM-DD)")},singleLine=true,modifier=Modifier.fillMaxWidth())
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){FilterChip(selected=expenseType=="travel",onClick={expenseType="travel"},label={Text("Travel")});FilterChip(selected=expenseType=="material",onClick={expenseType="material"},label={Text("Material")})}
    if(expenseType=="travel"){
     OutlinedTextField(expenseTravelMode,{expenseTravelMode=it},label={Text("Travel mode")},singleLine=true,modifier=Modifier.fillMaxWidth())
     OutlinedTextField(expenseFrom,{expenseFrom=it},label={Text("From location")},singleLine=true,modifier=Modifier.fillMaxWidth())
     OutlinedTextField(expenseTo,{expenseTo=it},label={Text("To location")},singleLine=true,modifier=Modifier.fillMaxWidth())
     OutlinedTextField(expenseDistance,{expenseDistance=it},label={Text("Distance (km)")},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),modifier=Modifier.fillMaxWidth())
    }else{
     OutlinedTextField(expenseVendor,{expenseVendor=it},label={Text("Supplier / shop (optional)")},singleLine=true,modifier=Modifier.fillMaxWidth())
     OutlinedTextField(expenseQuantity,{expenseQuantity=it},label={Text("Quantity")},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),modifier=Modifier.fillMaxWidth())
     OutlinedTextField(expenseUnit,{expenseUnit=it},label={Text("Unit (pcs, kg, m etc.)")},singleLine=true,modifier=Modifier.fillMaxWidth())
    }
    OutlinedTextField(expenseDescription,{expenseDescription=it},label={Text("Expense details")},minLines=2,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(expenseAmount,{expenseAmount=it},label={Text("Amount (₹)")},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),modifier=Modifier.fillMaxWidth())
    OutlinedButton(onClick={expenseReceiptPicker.launch("image/*")},modifier=Modifier.fillMaxWidth()){Icon(Icons.Default.AttachFile,null);Spacer(Modifier.width(8.dp));Text(if(expenseReceipt==null)"Attach receipt photo (optional)" else "Receipt attached · Change photo")}
    Text("This entry will be saved in your daily expense register. Submit a date-range report when ready.",color=Teal,style=MaterialTheme.typography.bodySmall)
   }
  },confirmButton={TextButton(enabled=!loading&&expenseDescription.isNotBlank()&&(expenseAmount.toDoubleOrNull()?:0.0)>0,onClick={
   val s=session?:return@TextButton
   loading=true
   scope.launch{try{
    val org=api.organizationId(s)
    val expenseId=java.util.UUID.randomUUID().toString();val receipt=expenseReceipt;val receiptPath=if(receipt!=null)org+"/expenses/"+expenseId+"/"+s.userId+"/receipt.jpg" else null
    val payload=JSONObject().put("id",expenseId).put("organization_id",org).put("task_id",if(expenseIsComplaint)JSONObject.NULL else assignment.getString("id")).put("grievance_id",if(expenseIsComplaint)assignment.getString("id") else JSONObject.NULL).put("submitted_by",s.userId).put("expense_date",LocalDate.parse(expenseEntryDate).toString()).put("expense_type",expenseType).put("description",expenseDescription.trim()).put("vendor_name",expenseVendor.trim().ifBlank{JSONObject.NULL}).put("quantity",expenseQuantity.toDoubleOrNull()?:JSONObject.NULL).put("unit",expenseUnit.trim().ifBlank{JSONObject.NULL}).put("amount",expenseAmount.toDouble()).put("travel_mode",if(expenseType=="travel")expenseTravelMode else JSONObject.NULL).put("from_location",expenseFrom.trim().ifBlank{JSONObject.NULL}).put("to_location",expenseTo.trim().ifBlank{JSONObject.NULL}).put("distance_km",expenseDistance.toDoubleOrNull()?:JSONObject.NULL).put("receipt_paths",if(receiptPath==null)JSONArray() else JSONArray().put(receiptPath)).put("status","draft")
    val inserted=api.insertRecord("task_expenses",payload,s);if(inserted.length()==0)throw IllegalStateException("Expense claim was not saved.");if(receipt!=null&&receiptPath!=null)api.uploadImage("task-expenses",receiptPath,receipt,s);expenseTarget=null;expenseReceipt=null;notice="Daily expense saved. Include it in your next date-range report.";load("Expenses")
   }catch(e:Exception){error=e.message?: "Expense could not be submitted."};loading=false}
  }){Text("Save daily expense")}},dismissButton={TextButton(onClick={expenseTarget=null}){Text("Cancel")}})
 }
 if(stockMovementTarget!=null){
  val item=stockMovementTarget!!
  AlertDialog(onDismissRequest={stockMovementTarget=null},title={Text(when(stockMovementType){"receipt"->"Receive stock";"issue"->"Issue stock";else->"Adjust physical stock"},color=Navy,fontWeight=FontWeight.Bold)},text={
   Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
    Text(item.optString("item_name")+" · Available "+item.optString("quantity")+" "+item.optString("unit"),color=Color.Gray)
    OutlinedTextField(stockMovementQuantity,{stockMovementQuantity=it.filter{ch->ch.isDigit()||ch=='.'}},label={Text(if(stockMovementType=="adjustment")"Counted physical quantity" else "Quantity")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(stockMovementReference,{stockMovementReference=it},label={Text("Reference / supplier / assignment")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(stockMovementNotes,{stockMovementNotes=it},label={Text("Notes")},minLines=2,modifier=Modifier.fillMaxWidth())
   }
  },confirmButton={TextButton(enabled=!loading&&(stockMovementQuantity.toDoubleOrNull()?:0.0)>0,onClick={val s=session?:return@TextButton;loading=true;scope.launch{try{
   val payload=JSONObject().put("organization_id",api.organizationId(s)).put("stock_item_id",item.getString("id")).put("movement_type",stockMovementType).put("quantity",stockMovementQuantity.toDouble()).put("reference_number",stockMovementReference.trim().ifBlank{JSONObject.NULL}).put("notes",stockMovementNotes.trim().ifBlank{JSONObject.NULL}).put("created_by",s.userId)
   api.insertRecord("stock_movements",payload,s)
   stockMovementTarget=null;notice=when(stockMovementType){"receipt"->"Stock received and quantity updated.";"issue"->"Stock issued and quantity updated.";else->"Physical stock balance adjusted."};load("Inventory")
  }catch(e:Exception){error=e.message?: "Stock movement failed."};loading=false}}){Text("Save movement")}},dismissButton={TextButton(onClick={stockMovementTarget=null}){Text("Cancel")}})
 }
 if(stockEditTarget!=null){
  val item=stockEditTarget!!
  AlertDialog(onDismissRequest={stockEditTarget=null},title={Text("Edit inventory item",color=Navy,fontWeight=FontWeight.Bold)},text={
   Column(Modifier.heightIn(max=420.dp).verticalScroll(androidx.compose.foundation.rememberScrollState()),verticalArrangement=Arrangement.spacedBy(7.dp)){
    OutlinedTextField(stockEditName,{stockEditName=it},label={Text("Item name")},modifier=Modifier.fillMaxWidth())
    OutlinedTextField(stockEditCategory,{stockEditCategory=it},label={Text("Category")},modifier=Modifier.fillMaxWidth())
    OutlinedTextField(stockEditBrand,{stockEditBrand=it},label={Text("Brand")},modifier=Modifier.fillMaxWidth())
    OutlinedTextField(stockEditModel,{stockEditModel=it},label={Text("Model")},modifier=Modifier.fillMaxWidth())
    OutlinedTextField(stockEditUnit,{stockEditUnit=it},label={Text("Unit")},modifier=Modifier.fillMaxWidth())
    OutlinedTextField(stockEditReorder,{stockEditReorder=it},label={Text("Reorder alert quantity")},modifier=Modifier.fillMaxWidth())
    OutlinedTextField(stockEditLocation,{stockEditLocation=it},label={Text("Store location")},modifier=Modifier.fillMaxWidth())
    OutlinedTextField(stockEditCost,{stockEditCost=it},label={Text("Unit cost (₹)")},modifier=Modifier.fillMaxWidth())
    OutlinedTextField(stockEditPrice,{stockEditPrice=it},label={Text("Selling price (₹)")},modifier=Modifier.fillMaxWidth())
    Text("Use Receive / Issue / Adjust for stock quantity changes so every movement is recorded.",color=Teal,style=MaterialTheme.typography.bodySmall)
   }
  },confirmButton={TextButton(enabled=!loading&&stockEditName.trim().length>=2,onClick={val s=session?:return@TextButton;loading=true;scope.launch{try{
   api.updateRecord("stock_items",item.getString("id"),JSONObject().put("item_name",stockEditName.trim()).put("category",stockEditCategory.trim()).put("brand",stockEditBrand.trim()).put("model",stockEditModel.trim()).put("unit",stockEditUnit.trim()).put("reorder_level",stockEditReorder.toDouble()).put("location",stockEditLocation.trim()).put("unit_cost",stockEditCost.toDouble()).put("selling_price",stockEditPrice.toDouble()),s)
   stockEditTarget=null;notice="Inventory item updated.";load("Inventory")
  }catch(e:Exception){error=e.message?: "Could not update inventory item."};loading=false}}){Text("Save changes")}},dismissButton={TextButton(onClick={stockEditTarget=null}){Text("Cancel")}})
 }
 if(equipmentEditTarget!=null){
  val equipment=equipmentEditTarget!!
  AlertDialog(onDismissRequest={equipmentEditTarget=null},title={Text("Edit installed equipment",color=Navy,fontWeight=FontWeight.Bold)},text={
   Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
    OutlinedTextField(equipmentEditModel,{equipmentEditModel=it},label={Text("Model")},modifier=Modifier.fillMaxWidth())
    OutlinedTextField(equipmentEditSerial,{equipmentEditSerial=it},label={Text("Serial number")},modifier=Modifier.fillMaxWidth())
    Box{var statusMenu by remember{mutableStateOf(false)};OutlinedButton(onClick={statusMenu=true},modifier=Modifier.fillMaxWidth()){Text("Status: "+equipmentEditStatus.replace("_"," "),modifier=Modifier.weight(1f));Icon(Icons.Default.ArrowDropDown,null)};DropdownMenu(expanded=statusMenu,onDismissRequest={statusMenu=false}){listOf("active","under_maintenance","replaced","decommissioned").forEach{v->DropdownMenuItem(text={Text(v.replace("_"," "))},onClick={equipmentEditStatus=v;statusMenu=false})}}}
    OutlinedTextField(equipmentEditNotes,{equipmentEditNotes=it},label={Text("Notes")},minLines=2,modifier=Modifier.fillMaxWidth())
   }
  },confirmButton={TextButton(enabled=!loading,onClick={val s=session?:return@TextButton;loading=true;scope.launch{try{
   api.updateRecord("customer_equipment",equipment.getString("id"),JSONObject().put("model",equipmentEditModel.trim()).put("serial_number",equipmentEditSerial.trim()).put("status",equipmentEditStatus).put("notes",equipmentEditNotes.trim()),s)
   equipmentEditTarget=null;notice="Equipment record updated.";load("Equipment Register")
  }catch(e:Exception){error=e.message?: "Could not update equipment record."};loading=false}}){Text("Save changes")}},dismissButton={TextButton(onClick={equipmentEditTarget=null}){Text("Cancel")}})
 }
 if(amcApprovalTarget!=null){
  val contract=amcApprovalTarget!!
  AlertDialog(onDismissRequest={amcApprovalTarget=null},title={Text("Approve AMC proposal",color=Navy,fontWeight=FontWeight.Bold)},text={
   Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
    Text(contract.optString("contract_number")+" · "+contract.optString("_customer_name").ifBlank{"Customer"},color=Color.Gray)
    Text("The selected approval date becomes the service start date. Completion is calculated exactly one calendar year later.",color=Teal,style=MaterialTheme.typography.bodySmall)
    OutlinedTextField(amcApprovalDate,{amcApprovalDate=it},label={Text("Customer approval date (YYYY-MM-DD)")},singleLine=true,modifier=Modifier.fillMaxWidth())
   }
  },confirmButton={TextButton(enabled=!loading,onClick={
   val s=session?:return@TextButton
   val approved=runCatching{LocalDate.parse(amcApprovalDate)}.getOrNull()
   if(approved==null){error="Enter a valid approval date in YYYY-MM-DD format."}else{
    loading=true;scope.launch{try{
     api.updateRecord("service_contracts",contract.getString("id"),JSONObject().put("status","active").put("approved_date",approved.toString()).put("approved_by",s.userId),s)
     amcApprovalTarget=null;notice="AMC approved. Start date: "+displayBizDate(approved.toString(),dateFormat)+" · Completion date: "+displayBizDate(approved.plusYears(1).toString(),dateFormat)+". Preventive visits have been scheduled."
     load("AMC & Warranty")
    }catch(e:Exception){error=e.message?: "AMC approval failed."};loading=false}
   }
  }){Text("Confirm approval")}},dismissButton={TextButton(onClick={amcApprovalTarget=null}){Text("Cancel")}})
 }
 if(visitAssignTarget!=null){
  val visit=visitAssignTarget!!
  AlertDialog(onDismissRequest={visitAssignTarget=null},title={Text("Assign service visit",color=Navy,fontWeight=FontWeight.Bold)},text={
   Column(Modifier.heightIn(max=380.dp).verticalScroll(androidx.compose.foundation.rememberScrollState())){
    Text("Customer: "+visit.optString("customer_name").ifBlank{"Customer"},color=Color.Gray)
    Text("Due: "+displayBizDate(visit.optString("due_date"),dateFormat),color=Blue)
    employeeRows.forEach{employee->
     val userId=employee.optString("user_id")
     Row(Modifier.fillMaxWidth().clickable{visitAssignSelected=userId}.padding(vertical=5.dp),verticalAlignment=Alignment.CenterVertically){
      RadioButton(selected=visitAssignSelected==userId&&userId.isNotBlank(),onClick={visitAssignSelected=userId},enabled=userId.isNotBlank())
      Column{Text(employee.optString("full_name"),color=Navy,fontWeight=FontWeight.SemiBold);Text(employee.optString("designation"),color=Color.Gray,style=MaterialTheme.typography.bodySmall)}
     }
    }
   }
  },confirmButton={TextButton(enabled=!loading&&visitAssignSelected.isNotBlank(),onClick={val s=session?:return@TextButton;loading=true;scope.launch{try{
   api.updateRecord("service_visits",visit.getString("id"),JSONObject().put("assigned_to",visitAssignSelected).put("status","assigned"),s)
   visitAssignTarget=null;notice="Service visit assigned.";load("Service Visits")
  }catch(e:Exception){error=e.message?: "Could not assign service visit."};loading=false}}){Text("Assign")}},dismissButton={TextButton(onClick={visitAssignTarget=null}){Text("Cancel")}})
 }
 if(visitCompleteTarget!=null){
  val visit=visitCompleteTarget!!
  AlertDialog(onDismissRequest={visitCompleteTarget=null},title={Text("Complete service visit",color=Navy,fontWeight=FontWeight.Bold)},text={
   Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
    Text(visit.optString("customer_name").ifBlank{"Customer"}+" · "+visit.optString("site_name"),color=Color.Gray)
    OutlinedTextField(visitCompletionNotes,{visitCompletionNotes=it},label={Text("Service report / work performed")},minLines=4,modifier=Modifier.fillMaxWidth())
   }
  },confirmButton={TextButton(enabled=!loading&&visitCompletionNotes.trim().length>=5,onClick={val s=session?:return@TextButton;loading=true;scope.launch{try{
   api.updateRecord("service_visits",visit.getString("id"),JSONObject().put("status","completed").put("completion_notes",visitCompletionNotes.trim()).put("completed_at",Instant.now().toString()),s)
   visitCompleteTarget=null;visitCompletionNotes="";notice="Service visit completion report submitted.";load("My Service Visits")
  }catch(e:Exception){error=e.message?: "Could not submit service visit report."};loading=false}}){Text("Submit completion")}},dismissButton={TextButton(onClick={visitCompleteTarget=null}){Text("Cancel")}})
 }
 if(deleteTarget!=null){val target=deleteTarget!!;AlertDialog(onDismissRequest={deleteTarget=null},title={Text("Delete "+page.removeSuffix("s")+"?")},text={Text("This permanently deletes this "+page.removeSuffix("s").lowercase()+" record and may also remove linked records. This cannot be undone.")},confirmButton={TextButton(enabled=!loading,onClick={val s=session?:return@TextButton;loading=true;scope.launch{try{api.deleteRecord(deleteTable,target.getString("id"),s);deleteTarget=null;notice="Record deleted successfully.";load(page)}catch(e:Exception){error=e.message?: "Delete failed."};loading=false}}){Text("Delete",color=MaterialTheme.colorScheme.error)}},dismissButton={TextButton(onClick={deleteTarget=null}){Text("Cancel")}})}
 if(selectedRecord!=null){
  val record=selectedRecord!!
  AlertDialog(onDismissRequest={selectedRecord=null},title={Text("Record details",color=Navy,fontWeight=FontWeight.Bold)},text={
   Column(Modifier.heightIn(max=440.dp).verticalScroll(androidx.compose.foundation.rememberScrollState()),verticalArrangement=Arrangement.spacedBy(9.dp)){
    val assignedId=record.optString("assigned_to")
    if(assignedId.isNotBlank()){
     val assignedName=record.optString("_assigned_to_name").ifBlank{
      if(assignedId==session?.userId)name else "Employee name unavailable"
     }
     Column{
      Text("Assigned to",color=Color(0xFF718096),style=MaterialTheme.typography.labelSmall,fontWeight=FontWeight.Bold)
      Text(assignedName,color=Navy,style=MaterialTheme.typography.bodyMedium)
     }
    }else if(record.has("assigned_to")){
     Column{
      Text("Assigned to",color=Color(0xFF718096),style=MaterialTheme.typography.labelSmall,fontWeight=FontWeight.Bold)
      Text("Unassigned",color=Navy,style=MaterialTheme.typography.bodyMedium)
     }
    }
    val checklist=record.optJSONArray("_checklist")?:JSONArray()
    if(checklist.length()>0){
     val completedCount=(0 until checklist.length()).count{checklist.optJSONObject(it)?.optBoolean("is_checked")==true}
     Divider()
     Text("WORK CHECKLIST · $completedCount / ${checklist.length()} COMPLETED",color=Teal,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelLarge)
     LinearProgressIndicator(progress={completedCount.toFloat()/checklist.length().coerceAtLeast(1)},modifier=Modifier.fillMaxWidth(),color=Teal)
     for(index in 0 until checklist.length()){
      val checklistItem=checklist.getJSONObject(index)
      val checked=checklistItem.optBoolean("is_checked")
      Row(Modifier.fillMaxWidth().padding(vertical=2.dp),verticalAlignment=Alignment.CenterVertically){
       Checkbox(checked=checked,enabled=role=="staff",onCheckedChange={value->
        val s=session?:return@Checkbox
        scope.launch{try{
         api.updateRecord("task_checklist_items",checklistItem.getString("id"),JSONObject().put("is_checked",value).put("checked_at",if(value)Instant.now().toString() else JSONObject.NULL).put("checked_by",if(value)s.userId else JSONObject.NULL),s)
         checklistItem.put("is_checked",value);if(value)checklistItem.put("checked_at",Instant.now().toString())else checklistItem.put("checked_at",JSONObject.NULL)
         record.put("_checklist",checklist);selectedRecord=JSONObject(record.toString())
        }catch(e:Exception){error=e.message?: "Could not update checklist item."}}
       })
       Text(checklistItem.optString("item_text"),color=if(checked)Color(0xFF237447)else Navy,style=MaterialTheme.typography.bodySmall,modifier=Modifier.weight(1f))
      }
     }
     if(role=="admin")Text("Employees assigned to this task can tick off the checklist items.",color=Color.Gray,style=MaterialTheme.typography.bodySmall)
    }
    record.keys().asSequence().filter{it !in listOf("id","organization_id","user_id","created_by","updated_by","_kind","_checklist","assigned_to","_assigned_to_name","customer_id","grievance_id","task_id","employee_id","conversation_id","employee_code","customer_code","tracking_number")&&!it.endsWith("_id")&&!record.isNull(it)}.forEach{key->
     val value=record.opt(key)?.toString().orEmpty()
     if(value.isNotBlank()&&value!="null")Column{
      Text(key.replace("_"," ").replaceFirstChar{it.uppercase()},color=Color(0xFF718096),style=MaterialTheme.typography.labelSmall,fontWeight=FontWeight.Bold)
      Text(value,color=Navy,style=MaterialTheme.typography.bodyMedium)
     }
    }
   }
  },confirmButton={TextButton(onClick={selectedRecord=null}){Text("Close")}})
 }

 if(showCustomerMapPicker){
  CustomerMapPicker(customerLatitude.toDoubleOrNull(),customerLongitude.toDoubleOrNull(),onDismiss={showCustomerMapPicker=false},onConfirm={selected->
   customerLatitude=selected.latitude.toString();customerLongitude=selected.longitude.toString()
   customerStreet=selected.street;customerArea=selected.area;customerLandmark=selected.landmark;customerCity=selected.city;customerState=selected.state;customerPincode=selected.pincode;customerCountry=selected.country.ifBlank{"India"}
   customerLocationStatus=selected.formattedAddress.ifBlank{"Map pin selected; verify the address details."}
   showCustomerMapPicker=false
  })
 }
 if(showEditCustomerMapPicker){
  CustomerMapPicker(editCustomerLatitude.toDoubleOrNull(),editCustomerLongitude.toDoubleOrNull(),onDismiss={showEditCustomerMapPicker=false},onConfirm={selected->
   editCustomerLatitude=selected.latitude.toString();editCustomerLongitude=selected.longitude.toString()
   editCustomerStreet=selected.street;editCustomerArea=selected.area;editCustomerLandmark=selected.landmark;editCustomerCity=selected.city;editCustomerState=selected.state;editCustomerPincode=selected.pincode;editCustomerCountry=selected.country.ifBlank{"India"}
   showEditCustomerMapPicker=false
  })
 }
 if(editCustomer!=null){
  val customer=editCustomer!!
  AlertDialog(onDismissRequest={editCustomer=null},title={Text("Edit customer",color=Navy,fontWeight=FontWeight.Bold)},text={
   Column(Modifier.heightIn(max=520.dp).verticalScroll(androidx.compose.foundation.rememberScrollState()),verticalArrangement=Arrangement.spacedBy(9.dp)){
    Text("CUSTOMER DETAILS",color=Teal,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelLarge)
    OutlinedTextField(editCustomerName,{editCustomerName=it},label={Text("Customer / company name *")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(editCustomerContactPerson,{editCustomerContactPerson=it},label={Text("Contact person")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(editCustomerPhone,{editCustomerPhone=it},label={Text("Mobile number")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(editCustomerEmail,{editCustomerEmail=it},label={Text("Email address")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(editCustomerGstin,{editCustomerGstin=it.uppercase()},label={Text("GSTIN")},singleLine=true,modifier=Modifier.fillMaxWidth())
    Divider()
    Text("REGISTERED ADDRESS",color=Blue,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelLarge)
    OutlinedTextField(editCustomerFlat,{editCustomerFlat=it},label={Text("Flat / door / unit number")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(editCustomerFloor,{editCustomerFloor=it},label={Text("Floor number")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(editCustomerBuilding,{editCustomerBuilding=it},label={Text("Building / apartment / office name")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(editCustomerStreet,{editCustomerStreet=it},label={Text("Street / road")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(editCustomerArea,{editCustomerArea=it},label={Text("Area / locality *")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(editCustomerLandmark,{editCustomerLandmark=it},label={Text("Landmark")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(editCustomerCity,{editCustomerCity=it},label={Text("City / town *")},singleLine=true,modifier=Modifier.fillMaxWidth())
    IndianStateDropdown(editCustomerState,{editCustomerState=it},"State *")
    OutlinedTextField(editCustomerPincode,{editCustomerPincode=it.filter{ch->ch.isDigit()}.take(6)},label={Text("PIN code *")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(editCustomerCountry,{editCustomerCountry=it},label={Text("Country")},singleLine=true,modifier=Modifier.fillMaxWidth())
    Text("Map pin: "+if(editCustomerLatitude.isNotBlank()&&editCustomerLongitude.isNotBlank())editCustomerLatitude+", "+editCustomerLongitude else "Not selected",color=Color.Gray,style=MaterialTheme.typography.bodySmall)
     Button(onClick={showEditCustomerMapPicker=true},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFFC2185B)),shape=RoundedCornerShape(12.dp)){Icon(Icons.Default.LocationOn,null);Spacer(Modifier.width(7.dp));Text("Select / change location on map")}
     OutlinedTextField(editShippingAddress,{editShippingAddress=it},label={Text("Shipping address (if different)")},minLines=2,modifier=Modifier.fillMaxWidth())
    Divider()
    Text("CUSTOMER PORTAL LOGIN",color=Teal,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelLarge)
    OutlinedTextField(customer.optString("portal_username"),{},label={Text("Portal username (managed login)")},singleLine=true,readOnly=true,modifier=Modifier.fillMaxWidth())
    Text("Use the account recovery process to change a customer's password.",color=Color.Gray,style=MaterialTheme.typography.bodySmall)
    Divider()
    Text("CUSTOMER STATUS",color=Navy,fontWeight=FontWeight.SemiBold)
    var editCustomerStatusMenu by remember(editCustomer){mutableStateOf(false)}
    Box{OutlinedButton(onClick={editCustomerStatusMenu=true},modifier=Modifier.fillMaxWidth()){Text(editCustomerStatus.replaceFirstChar{it.uppercase()});Spacer(Modifier.weight(1f));Icon(Icons.Default.ArrowDropDown,null)};DropdownMenu(expanded=editCustomerStatusMenu,onDismissRequest={editCustomerStatusMenu=false}){listOf("active","inactive","prospect").forEach{status->DropdownMenuItem(text={Text(status.replaceFirstChar{it.uppercase()})},onClick={editCustomerStatus=status;editCustomerStatusMenu=false})}}}
   }
  },confirmButton={TextButton(enabled=!loading&&editCustomerName.isNotBlank(),onClick={
   val s=session?:return@TextButton
   loading=true;error=""
   scope.launch{try{
    val address=listOf(editCustomerFlat,editCustomerBuilding,editCustomerStreet,editCustomerArea,editCustomerLandmark,editCustomerCity,editCustomerState,editCustomerPincode,editCustomerCountry).filter{it.isNotBlank()}.joinToString(", ");api.updateRecord("customers",customer.getString("id"),JSONObject().put("customer_name",editCustomerName.trim()).put("contact_person",editCustomerContactPerson.trim()).put("phone",editCustomerPhone.trim()).put("email",editCustomerEmail.trim()).put("gstin",editCustomerGstin.trim()).put("flat_number",editCustomerFlat.trim()).put("floor_number",editCustomerFloor.trim()).put("building_name",editCustomerBuilding.trim()).put("street",editCustomerStreet.trim()).put("area",editCustomerArea.trim()).put("landmark",editCustomerLandmark.trim()).put("city",editCustomerCity.trim()).put("state",editCustomerState.trim()).put("pincode",editCustomerPincode.trim()).put("country",editCustomerCountry.trim()).put("billing_address",address).put("shipping_address",editShippingAddress.trim().ifBlank{address}).put("latitude",editCustomerLatitude.toDoubleOrNull()?:JSONObject.NULL).put("longitude",editCustomerLongitude.toDoubleOrNull()?:JSONObject.NULL).put("status",editCustomerStatus),s)
    editCustomer=null;notice="Customer details updated.";rows=api.loadWorkspace(s,"Customers",role)
   }catch(e:Exception){error=e.message?:"Customer update failed."}
    loading=false
   }
  }){Text("Save changes")}},dismissButton={TextButton(onClick={editCustomer=null}){Text("Cancel")}})
 }
 if(selectedDocument!=null){
  val doc=selectedDocument!!
  val isInvoice=page=="Invoices"
  val lineItems=doc.optJSONArray("line_items")?:JSONArray()
  AlertDialog(
   onDismissRequest={selectedDocument=null},
   title={Text(if(isInvoice)"Invoice details" else "Quotation details")},
   text={Column(Modifier.heightIn(max=420.dp).verticalScroll(androidx.compose.foundation.rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){
    Text(if(isInvoice)doc.optString("invoice_number") else doc.optString("quotation_number"),fontWeight=FontWeight.Bold,color=Navy)
    Text("Date: "+displayBizDate(if(isInvoice)doc.optString("invoice_date") else doc.optString("quotation_date"),dateFormat))
    if(doc.optString("due_date").isNotBlank())Text("Due date: "+displayBizDate(doc.optString("due_date"),dateFormat))
    for(i in 0 until lineItems.length()){
     val item=lineItems.optJSONObject(i)?:continue
     Divider()
     Text(item.optString("description"),fontWeight=FontWeight.SemiBold)
     Text("Qty: "+item.optString("quantity")+" · Rate: ₹"+item.optString("unit_price")+" · Amount: ₹"+item.optString("amount"),color=Color.Gray)
    }
    Divider()
    Text("Subtotal: ₹%.2f".format(doc.optDouble("subtotal")))
    Text("Discount: ₹%.2f".format(doc.optDouble("discount_amount")))
    Text("Tax: ₹%.2f".format(doc.optDouble("tax_amount")))
    Text("Grand total: ₹%.2f".format(doc.optDouble("grand_total")),fontWeight=FontWeight.Bold,color=Navy)
    if(isInvoice){
     Text("Paid: ₹%.2f".format(doc.optDouble("amount_paid")))
     Text("Balance: ₹%.2f".format((doc.optDouble("grand_total")-doc.optDouble("amount_paid")).coerceAtLeast(0.0)))
     Text("Payment status: "+doc.optString("payment_status").replace("_"," "))
    }else Text("Status: "+doc.optString("status"))
    if(doc.optString("terms").isNotBlank())Text("Terms: "+doc.optString("terms"))
    if(doc.optString("notes").isNotBlank())Text("Notes: "+doc.optString("notes"))
   }},
   confirmButton={Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
    TextButton(onClick={pendingPdf=doc to isInvoice;val number=if(isInvoice)doc.optString("invoice_number") else doc.optString("quotation_number");pdfLauncher.launch((number.ifBlank{if(isInvoice)"Invoice" else "Quotation"})+".pdf")}){Text("Export PDF")}
    TextButton(onClick={selectedDocument=null}){Text("Close")}
   }}
  )
 }
 if(selectedInvoice!=null){
  val invoice=selectedInvoice!!
  val total=invoice.optDouble("grand_total")
  val paid=invoice.optDouble("amount_paid")
  val balance=(total-paid).coerceAtLeast(0.0)
  AlertDialog(
   onDismissRequest={selectedInvoice=null},
   title={Text("Record invoice payment")},
   text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
    Text(invoice.optString("invoice_number"),fontWeight=FontWeight.Bold,color=Navy)
    Text("Outstanding balance: ₹%.2f".format(balance),color=Color.Gray)
    OutlinedTextField(paymentAmount,{paymentAmount=it.filter{ch->ch.isDigit()||ch=='.'}},label={Text("Payment amount (₹)")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(paymentMethod,{paymentMethod=it},label={Text("Payment method (Cash / UPI / Bank)")},singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(paymentReference,{paymentReference=it},label={Text("Transaction reference (optional)")},singleLine=true,modifier=Modifier.fillMaxWidth())
   }},
   confirmButton={TextButton(enabled=!loading,onClick={
    val s=session?:return@TextButton
    val amount=paymentAmount.toBigDecimalOrNull()
    if(amount==null||amount<=java.math.BigDecimal.ZERO){error="Enter a valid payment amount.";return@TextButton}
    if(amount>java.math.BigDecimal.valueOf(balance)){error="Payment cannot exceed the outstanding balance.";return@TextButton}
    if(paymentMethod.isBlank()){error="Enter the payment method.";return@TextButton}
    loading=true;error=""
    scope.launch{try{
     api.recordInvoicePayment(invoice.getString("id"),amount.toPlainString(),LocalDate.now().toString(),paymentMethod.trim(),paymentReference.trim(),s)
     selectedInvoice=null;paymentAmount="";paymentReference="";notice="Payment recorded and invoice balance updated.";rows=api.loadWorkspace(s,"Invoices",role)
    }catch(e:Exception){error=e.message?:"Payment could not be recorded."}
     loading=false
    }
   }){Text("Save payment")}},
   dismissButton={TextButton(onClick={selectedInvoice=null}){Text("Cancel")}}
  )
 }
 if(reportTask!=null){
  AlertDialog(onDismissRequest={reportTask=null;reportPhoto=null},title={Text(if(reportIsComplaint)"Complete complaint" else "Submit work report")},text={
   Column{Text(reportTask?.optString("title").orEmpty().ifBlank{reportTask?.optString("subject").orEmpty()},fontWeight=FontWeight.Bold)
    OutlinedTextField(reportText,{reportText=it},label={Text("Work completed / progress")},minLines=3,modifier=Modifier.fillMaxWidth())
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically){
     OutlinedButton(onClick={cameraPicker.launch(null)}){Icon(Icons.Default.PhotoCamera,null);Spacer(Modifier.width(4.dp));Text("Camera")}
     OutlinedButton(onClick={galleryPicker.launch("image/*")}){Icon(Icons.Default.Image,null);Spacer(Modifier.width(4.dp));Text("Gallery")}
    }
    Text(if(reportPhoto!=null)"Photo attached" else "Photo optional",color=Color.Gray,style=MaterialTheme.typography.bodySmall)
    if(!reportIsComplaint){Row(verticalAlignment=Alignment.CenterVertically){Checkbox(checked=reportCompleted,onCheckedChange={reportCompleted=it});Text("Mark task as completed")}}}
  },confirmButton={
   TextButton(onClick={
    val s=session?:return@TextButton;val task=reportTask?:return@TextButton
    if(reportText.isBlank()){error="Enter the work report.";return@TextButton}
    loading=true
    scope.launch{
     try{
      if(reportIsComplaint){
       val payload=JSONObject().put("resolution_notes",reportText.trim()).put("completion_report",reportText.trim()).put("status","resolved")
       api.updateRecord("grievances",task.getString("id"),payload,s)
       notice="Complaint completion report submitted."
      }else{
       val payload=JSONObject().put("organization_id",api.organizationId(s)).put("task_id",task.getString("id")).put("submitted_by",s.userId).put("work_done",reportText.trim()).put("task_status",if(reportCompleted)"completed" else "in_progress").put("report_status","pending_review")
       val created=api.insertRecord("task_reports",payload,s)
       if(created.length()==0)throw IllegalStateException("Report was saved but no report ID was returned.")
       val reportId=created.getJSONObject(0).getString("id")
       val photo=reportPhoto
       if(photo!=null){
        val org=api.organizationId(s)
        val path=org+"/task-reports/"+reportId+"/"+s.userId+"/"+System.currentTimeMillis()+".jpg"
        require(photo.size<=15*1024*1024) { "Report photo must be 15 MB or smaller." }
        api.uploadImage("task-reports",path,photo,s)
        api.registerMediaFile(org,"task-reports",path,"work-report.jpg","image/jpeg",photo.size.toLong(),"task_report",reportId,s)
       }
       api.updateRecord("tasks",task.getString("id"),JSONObject().put("status","in_progress"),s)
       notice=if(reportCompleted)"Task completion report submitted." else "Work report submitted."
      }
      reportTask=null;reportText="";reportIsComplaint=false;reportCompleted=false;reportPhoto=null;load(page)
     }catch(e:Exception){error=e.message?: "Report submission failed"}
     loading=false
    }
   }){Text("Submit")}
  },dismissButton={TextButton(onClick={reportTask=null;reportPhoto=null}){Text("Cancel")}})
 }
 if(showProfilePanel&&session!=null){ModalBottomSheet(onDismissRequest={showProfilePanel=false},containerColor=Color(0xFFF9FAFC),shape=RoundedCornerShape(topStart=26.dp,topEnd=26.dp)){
  Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal=22.dp,vertical=10.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(10.dp)){
   Box(Modifier.size(92.dp).clip(CircleShape).background(Color(0xFFFFEAD5)),contentAlignment=Alignment.Center){if(profileAvatarUrl.isNotBlank())AsyncImage(model=profileAvatarUrl,contentDescription="Profile picture",modifier=Modifier.fillMaxSize().clip(CircleShape))else Icon(Icons.Default.AccountCircle,null,tint=Orange,modifier=Modifier.size(76.dp))}
   Text(profileFullName.ifBlank{name},color=Navy,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.titleLarge);Text(session?.email.orEmpty(),color=Color(0xFF68778C),style=MaterialTheme.typography.bodyMedium)
   if(profilePhone.isNotBlank())Text(profilePhone,color=Color(0xFF68778C),style=MaterialTheme.typography.bodySmall)
   Surface(color=Color(0xFFFFEAD5),shape=RoundedCornerShape(30.dp)){Text(role.replaceFirstChar{it.uppercase()}+" account",modifier=Modifier.padding(horizontal=14.dp,vertical=6.dp),color=Navy,fontWeight=FontWeight.SemiBold,style=MaterialTheme.typography.labelMedium)}
   Button(onClick={showProfilePanel=false;page="Profile";load("Profile")},modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(13.dp)){Icon(Icons.Default.Edit,null);Spacer(Modifier.width(8.dp));Text("View / edit profile")}
   OutlinedButton(onClick={showProfilePanel=false;page="App settings";load("App settings")},modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(13.dp)){Icon(Icons.Default.Settings,null);Spacer(Modifier.width(8.dp));Text("App settings")}
   OutlinedButton(onClick={showProfilePanel=false;api.clearSession();session=null;role="";profileAvatarUrl="";profileAvatarPath=""},modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(13.dp),colors=ButtonDefaults.outlinedButtonColors(contentColor=MaterialTheme.colorScheme.error)){Icon(Icons.Default.Logout,null);Spacer(Modifier.width(8.dp));Text("Sign out")};Spacer(Modifier.height(10.dp))
  }
 }}
}

}


@Composable private fun WelcomeBrandCard(name:String,subtitle:String,date:String){
 Box(Modifier.fillMaxWidth().heightIn(min=150.dp).background(Brush.linearGradient(listOf(Color(0xFF073A70),Color(0xFF102D52),Color(0xFF061B35))),RoundedCornerShape(26.dp))){
  Column(Modifier.fillMaxWidth().padding(start=20.dp,end=20.dp,top=20.dp,bottom=28.dp)){
   Text("Welcome, $name",color=Color.White,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.ExtraBold)
   Text(subtitle,color=Color(0xFFDCE8F7),style=MaterialTheme.typography.bodyLarge)
   Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.padding(top=16.dp)){
    Icon(Icons.Default.CalendarMonth,null,tint=Color(0xFFFFC58E),modifier=Modifier.size(18.dp))
    Spacer(Modifier.width(8.dp));Text(date,color=Color(0xFFFFC58E),fontWeight=FontWeight.SemiBold)
   }
  }
  Box(Modifier.align(Alignment.BottomEnd).width(116.dp).height(16.dp).clip(RoundedCornerShape(topStart=70.dp,bottomEnd=26.dp)).background(Brush.horizontalGradient(listOf(Orange,Color(0xFFFFB04B)))))
  Box(Modifier.align(Alignment.BottomEnd).padding(bottom=16.dp).width(76.dp).height(8.dp).clip(RoundedCornerShape(topStart=40.dp)).background(Color(0xFF08A5D9)))
 }
}

@Composable private fun ExpenseSummaryTile(label:String,total:Double,modifier:Modifier,tint:Color){
 Card(modifier,colors=CardDefaults.cardColors(containerColor=Color(0xFFF4F7FC)),shape=RoundedCornerShape(12.dp),border=androidx.compose.foundation.BorderStroke(1.dp,Color(0xFFE6EBF3))){
  Column(Modifier.fillMaxWidth().padding(10.dp),verticalArrangement=Arrangement.spacedBy(4.dp)){
   Text(label,color=tint,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelSmall)
   Text("₹"+String.format(java.util.Locale.US,"%.0f",total),color=Navy,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.titleMedium)
  }
 }
}

@Composable private fun DashboardMetric(label:String,value:String,icon:androidx.compose.ui.graphics.vector.ImageVector,modifier:Modifier=Modifier){
 Card(modifier,colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(20.dp),border=androidx.compose.foundation.BorderStroke(1.dp,Color(0xFFE5EAF3)),elevation=CardDefaults.cardElevation(defaultElevation=4.dp)){
  Row(Modifier.fillMaxWidth().padding(13.dp),verticalAlignment=Alignment.CenterVertically){
   Icon(icon,contentDescription=null,tint=Orange,modifier=Modifier.size(25.dp))
   Spacer(Modifier.width(10.dp))
   Column(Modifier.weight(1f)){Text(value,color=Navy,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.titleLarge);Text(label,color=Color.Gray,style=MaterialTheme.typography.bodySmall)}
  }
 }
}
@Composable private fun DashboardAction(label:String,icon:androidx.compose.ui.graphics.vector.ImageVector,modifier:Modifier=Modifier,onClick:()->Unit){
 Card(onClick=onClick,modifier=modifier,colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(19.dp),border=androidx.compose.foundation.BorderStroke(1.dp,Color(0xFFE5EAF3)),elevation=CardDefaults.cardElevation(defaultElevation=4.dp)){
  Row(Modifier.fillMaxWidth().padding(horizontal=12.dp,vertical=15.dp),verticalAlignment=Alignment.CenterVertically){
   Icon(icon,contentDescription=null,tint=Orange,modifier=Modifier.size(21.dp))
   Spacer(Modifier.width(8.dp))
   Text(label,color=Navy,fontWeight=FontWeight.SemiBold,style=MaterialTheme.typography.labelLarge)
  }
 }
}

private fun buildSalarySlipPdf(data:JSONObject,employeeName:String):ByteArray{
 val pdf=PdfDocument()
 val page=pdf.startPage(PdfDocument.PageInfo.Builder(595,842,1).create())
 val canvas=page.canvas
 val regular=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=android.graphics.Color.DKGRAY;textSize=12f;typeface=Typeface.create("sans-serif",Typeface.NORMAL)}
 val bold=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=android.graphics.Color.rgb(23,37,59);textSize=14f;typeface=Typeface.create("sans-serif",Typeface.BOLD)}
 val accent=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=android.graphics.Color.rgb(231,123,24);textSize=11f;typeface=Typeface.create("sans-serif",Typeface.BOLD)}
 canvas.drawColor(android.graphics.Color.WHITE)
 canvas.drawRect(0f,0f,595f,112f,Paint().apply{color=android.graphics.Color.rgb(23,37,59)})
 canvas.drawText("BIZ FOX ERP",40f,48f,Paint(bold).apply{color=android.graphics.Color.WHITE;textSize=24f})
 canvas.drawText("EMPLOYEE SALARY SLIP",40f,78f,Paint(accent).apply{color=android.graphics.Color.rgb(255,197,142);textSize=13f})
 var y=150f
 fun label(k:String,v:String){canvas.drawText(k,42f,y,regular);canvas.drawText(v,240f,y,bold);y+=28f}
 label("Employee",employeeName)
 label("Salary month",data.optString("salary_month"))
 label("Payment status",data.optString("status").replace("_"," ").uppercase())
 if(data.optString("payment_date").isNotBlank())label("Payment date",data.optString("payment_date"))
 y+=12f;canvas.drawLine(40f,y,555f,y,regular);y+=30f
 canvas.drawText("EARNINGS AND DEDUCTIONS",42f,y,bold);y+=30f
 fun amount(k:String,v:Double,negative:Boolean=false){canvas.drawText(k,42f,y,regular);canvas.drawText((if(negative)"- " else "")+"Rs. "+String.format(java.util.Locale.US,"%,.2f",kotlin.math.abs(v)),405f,y,bold);y+=28f}
 amount("Basic salary",data.optDouble("basic_amount"))
 amount("House rent allowance",data.optDouble("hra_amount"))
 amount("Other allowances",data.optDouble("allowance_amount"))
 amount("Incentive / overtime",data.optDouble("incentive_amount"))
 amount("Deductions",data.optDouble("deduction_amount"),true)
 y+=8f;canvas.drawLine(40f,y,555f,y,regular);y+=32f
 amount("Gross earnings",data.optDouble("gross_amount"))
 amount("NET PAYABLE",data.optDouble("net_amount"))
 y+=20f
 canvas.drawText("Working days: "+data.optString("working_days")+"   Payable days: "+data.optString("payable_days")+"   Paid leave: "+data.optString("paid_leave_days"),42f,y,regular);y+=45f
 if(data.optString("payment_method").isNotBlank())canvas.drawText("Payment method: "+data.optString("payment_method"),42f,y,regular)
 if(data.optString("payment_reference").isNotBlank()){y+=22f;canvas.drawText("Reference: "+data.optString("payment_reference"),42f,y,regular)}
 canvas.drawLine(40f,790f,555f,790f,regular);canvas.drawText("Generated by Biz FOX ERP",40f,812f,regular)
 pdf.finishPage(page);val output=ByteArrayOutputStream();pdf.writeTo(output);pdf.close();return output.toByteArray()
}

private fun buildDocumentPdf(data:JSONObject,isInvoice:Boolean):ByteArray{
 val pdf=PdfDocument()
 val page=pdf.startPage(PdfDocument.PageInfo.Builder(595,842,1).create())
 val canvas=page.canvas
 val regular=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=android.graphics.Color.DKGRAY;textSize=11f;typeface=Typeface.create("sans-serif",Typeface.NORMAL)}
 val bold=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=android.graphics.Color.BLACK;textSize=12f;typeface=Typeface.create("sans-serif",Typeface.BOLD)}
 val brand=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=android.graphics.Color.rgb(23,37,59);textSize=25f;typeface=Typeface.create("sans-serif",Typeface.BOLD)}
 var y=58f
 canvas.drawText("BIZ FOX ERP",40f,y,brand);y+=34f
 canvas.drawText(if(isInvoice)"TAX INVOICE" else "QUOTATION",40f,y,bold)
 val number=if(isInvoice)data.optString("invoice_number") else data.optString("quotation_number")
 canvas.drawText(number,390f,y,bold);y+=24f
 val date=if(isInvoice)data.optString("invoice_date") else data.optString("quotation_date")
 canvas.drawText("Date: "+date,40f,y,regular)
 if(isInvoice&&data.optString("due_date").isNotBlank())canvas.drawText("Due: "+data.optString("due_date"),390f,y,regular)
 y+=24f;canvas.drawLine(40f,y,555f,y,regular);y+=28f
 canvas.drawText("Description",40f,y,bold);canvas.drawText("Qty",340f,y,bold);canvas.drawText("Rate",405f,y,bold);canvas.drawText("Amount",490f,y,bold)
 y+=14f;canvas.drawLine(40f,y,555f,y,regular);y+=24f
 val items=data.optJSONArray("line_items")?:JSONArray()
 for(i in 0 until items.length()){
  val item=items.optJSONObject(i)?:continue
  canvas.drawText(item.optString("description").take(42),40f,y,regular)
  canvas.drawText(item.optString("quantity"),340f,y,regular)
  canvas.drawText("Rs. "+item.optString("unit_price"),405f,y,regular)
  canvas.drawText("Rs. "+item.optString("amount"),490f,y,regular);y+=25f
 }
 y+=8f;canvas.drawLine(330f,y,555f,y,regular);y+=24f
 fun total(label:String,value:Double,strong:Boolean=false){canvas.drawText(label,350f,y,if(strong)bold else regular);canvas.drawText("Rs. "+String.format(java.util.Locale.US,"%.2f",value),475f,y,if(strong)bold else regular);y+=22f}
 total("Subtotal",data.optDouble("subtotal"));total("Discount",data.optDouble("discount_amount"));total("Tax",data.optDouble("tax_amount"));total("Grand Total",data.optDouble("grand_total"),true)
 if(isInvoice){y+=8f;total("Amount Paid",data.optDouble("amount_paid"));total("Balance",(data.optDouble("grand_total")-data.optDouble("amount_paid")).coerceAtLeast(0.0),true);canvas.drawText("Payment status: "+data.optString("payment_status").replace("_"," "),40f,y,regular);y+=24f}
 else{canvas.drawText("Status: "+data.optString("status"),40f,y,regular);y+=24f}
 if(data.optString("terms").isNotBlank()){y+=12f;canvas.drawText("Terms & Conditions",40f,y,bold);y+=20f;data.optString("terms").chunked(85).take(5).forEach{canvas.drawText(it,40f,y,regular);y+=16f}}
 if(data.optString("notes").isNotBlank()){y+=10f;canvas.drawText("Notes",40f,y,bold);y+=20f;data.optString("notes").chunked(85).take(5).forEach{canvas.drawText(it,40f,y,regular);y+=16f}}
 canvas.drawLine(40f,790f,555f,790f,regular);canvas.drawText("Generated by Biz FOX ERP",40f,812f,regular)
 pdf.finishPage(page);val output=ByteArrayOutputStream();pdf.writeTo(output);pdf.close();return output.toByteArray()
}
