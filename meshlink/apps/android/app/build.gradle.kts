plugins { id("com.android.application") }
android {
    namespace = "org.meshlink.app"
    compileSdk = 35
    defaultConfig { applicationId = "org.meshlink.app"; minSdk = 26; targetSdk = 35; versionCode = 1; versionName = "0.1.0-experimental"; testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"; javaCompileOptions { annotationProcessorOptions { arguments["room.schemaLocation"] = "$projectDir/schemas" } } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    buildTypes { release { isMinifyEnabled = false } }
}
dependencies {
    implementation(project(":core:protocol"))
    implementation("com.google.android.gms:play-services-nearby:19.5.1")
    implementation("androidx.room:room-runtime:2.6.1")
    annotationProcessor("androidx.room:room-compiler:2.6.1")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.room:room-testing:2.6.1")
}
