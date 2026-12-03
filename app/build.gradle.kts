plugins {
 id("com.android.application")
 id("org.jetbrains.kotlin.android")
 id("org.jetbrains.kotlin.plugin.compose")
 id("com.google.gms.google-services")
}
val releaseStoreFile=System.getenv("BIZFOX_KEYSTORE_FILE")
android {
 namespace="com.digitalfox.bizfoxerp"; compileSdk=35
 defaultConfig {
  applicationId="com.digitalfox.bizfoxerp"; minSdk=23; targetSdk=35
  versionCode = 48
  versionName = "2.5.1"
  buildConfigField("String","SUPABASE_URL","\"https://ulhnkrtbswolpywesbgx.supabase.co\"")
  buildConfigField("String","SUPABASE_KEY","\"sb_publishable_TbdpsU_kyvXHuc9bo2R-bQ_QjFoFaW7\"")
 }
 buildFeatures { compose=true; buildConfig=true }
 signingConfigs { create("release") { if(!releaseStoreFile.isNullOrBlank()) storeFile=file(releaseStoreFile); storePassword=System.getenv("BIZFOX_KEYSTORE_PASSWORD"); keyAlias=System.getenv("BIZFOX_KEY_ALIAS"); keyPassword=System.getenv("BIZFOX_KEY_PASSWORD") } }
 buildTypes { getByName("release") { signingConfig=signingConfigs.getByName("release"); isMinifyEnabled=false } }
 compileOptions { sourceCompatibility=JavaVersion.VERSION_17; targetCompatibility=JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget="17" }
}
dependencies {
 implementation("androidx.core:core-ktx:1.15.0")
 implementation("io.coil-kt:coil-compose:2.7.0")
 implementation(platform("androidx.compose:compose-bom:2025.03.00"))
 implementation("androidx.activity:activity-compose:1.10.1")
 implementation("androidx.compose.ui:ui")
 implementation("androidx.compose.ui:ui-tooling-preview")
 implementation("androidx.compose.material3:material3")
 implementation("androidx.compose.material:material-icons-extended")
 implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
 implementation("com.squareup.okhttp3:okhttp:4.12.0")
 implementation("org.osmdroid:osmdroid-android:6.1.20")
 implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
 implementation("com.google.firebase:firebase-messaging")
}
