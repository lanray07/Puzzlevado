plugins {
 id("com.android.application") version "8.11.1"
 id("org.jetbrains.kotlin.android") version "2.1.20"
 id("org.jetbrains.kotlin.plugin.compose") version "2.1.20"
 id("com.google.devtools.ksp") version "2.1.20-1.0.32"
}
android {
 namespace="com.puzzlevado.game"
 compileSdk=36
 defaultConfig {
  applicationId="com.puzzlevado.game"
  minSdk=26
  targetSdk=35
  versionCode=1
  versionName="0.1.0"
  testInstrumentationRunner="androidx.test.runner.AndroidJUnitRunner"
 }
 buildFeatures { compose=true; buildConfig=true }
 if (providers.gradleProperty("fireQa").isPresent) {
  buildTypes.getByName("debug").applicationIdSuffix = ".qa"
 }
 // Opt-in, non-debuggable release for physical testing without production keys.
 if (providers.gradleProperty("fireReleaseQa").isPresent) {
  buildTypes.getByName("release") {
   applicationIdSuffix = ".releaseqa"
   signingConfig = signingConfigs.getByName("debug")
   resValue("string", "fire_test_name", "Puzzlevado Release QA")
   manifestPlaceholders["appLabel"] = "@string/fire_test_name"
  }
 }
 defaultConfig.manifestPlaceholders["appLabel"] = "Puzzlevado"
 compileOptions { sourceCompatibility=JavaVersion.VERSION_17; targetCompatibility=JavaVersion.VERSION_17 }
}
kotlin { jvmToolchain(17) }
ksp { arg("room.schemaLocation","$projectDir/schemas") }
dependencies {
 implementation(platform("androidx.compose:compose-bom:2025.06.01"))
 implementation("androidx.activity:activity-compose:1.10.1")
 implementation("androidx.compose.material3:material3")
 implementation("androidx.compose.material:material-icons-core")
 implementation("androidx.room:room-runtime:2.6.1")
 implementation("androidx.room:room-ktx:2.6.1")
 ksp("androidx.room:room-compiler:2.6.1")
 implementation("androidx.datastore:datastore-preferences:1.1.7")
 implementation("androidx.work:work-runtime-ktx:2.10.1")
 implementation("com.amazon.device:amazon-appstore-sdk:3.0.9")
 testImplementation("junit:junit:4.13.2")
 androidTestImplementation(platform("androidx.compose:compose-bom:2025.06.01"))
 androidTestImplementation("androidx.compose.ui:ui-test-junit4")
 androidTestImplementation("androidx.test.ext:junit:1.2.1")
 debugImplementation("androidx.compose.ui:ui-test-manifest")
}
