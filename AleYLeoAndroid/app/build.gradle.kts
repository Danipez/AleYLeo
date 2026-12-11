import java.util.Properties

plugins {
 alias(libs.plugins.android.application)
 alias(libs.plugins.kotlin.android)
 alias(libs.plugins.kotlin.compose)
 alias(libs.plugins.ksp)
}
android {
 namespace = "cl.aleyleo"
 compileSdk = 36
 defaultConfig {
  applicationId = "cl.aleyleo"
  minSdk = 26
  targetSdk = 36
  versionCode = 10
  versionName = "1.0.0"
  testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
 }
 val archivoFirma = rootProject.file("../firma/firma.properties")
 if(archivoFirma.exists()) {
  val datosFirma = Properties().apply { archivoFirma.inputStream().use { load(it) } }
  signingConfigs { create("distribucion") {
   storeFile = rootProject.file("../firma/aleyleo.jks")
   storePassword = datosFirma.getProperty("storePassword")
   keyAlias = "aleyleo"
   keyPassword = datosFirma.getProperty("keyPassword")
  } }
  buildTypes { getByName("release") { signingConfig = signingConfigs.getByName("distribucion"); isMinifyEnabled = false } }
 }
 compileOptions {
  sourceCompatibility = JavaVersion.VERSION_17
  targetCompatibility = JavaVersion.VERSION_17
 }
 kotlinOptions { jvmTarget = "17" }
 buildFeatures { compose = true }
}
dependencies {
 implementation("com.squareup.okhttp3:okhttp:4.12.0")
 implementation("com.squareup.retrofit2:retrofit:2.11.0")
 implementation("com.squareup.retrofit2:converter-gson:2.11.0")
 implementation(libs.androidx.core.ktx)
 implementation(libs.androidx.lifecycle.runtime.ktx)
 implementation(libs.androidx.activity.compose)
 implementation(platform(libs.androidx.compose.bom))
 implementation(libs.androidx.compose.ui)
 implementation(libs.androidx.compose.ui.tooling.preview)
 implementation(libs.androidx.compose.material3)
 implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
 implementation("androidx.lifecycle:lifecycle-runtime-compose:2.10.0")
 implementation("androidx.navigation:navigation-compose:2.9.5")
 implementation("androidx.compose.material:material-icons-extended")
 implementation("androidx.room:room-runtime:2.8.3")
 implementation("androidx.room:room-ktx:2.8.3")
 ksp("androidx.room:room-compiler:2.8.3")
 implementation("com.google.android.gms:play-services-code-scanner:16.1.0")
 implementation("com.google.zxing:core:3.5.4")
 testImplementation("junit:junit:4.13.2")
 androidTestImplementation("androidx.test.ext:junit:1.3.0")
 androidTestImplementation("androidx.test:runner:1.7.0")
 androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
 androidTestImplementation("androidx.test.espresso:espresso-intents:3.7.0")
 androidTestImplementation("androidx.room:room-testing:2.8.3")
 androidTestImplementation(platform(libs.androidx.compose.bom))
 androidTestImplementation("androidx.compose.ui:ui-test-junit4")
 debugImplementation("androidx.compose.ui:ui-test-manifest")
 debugImplementation(libs.androidx.compose.ui.tooling)
}
