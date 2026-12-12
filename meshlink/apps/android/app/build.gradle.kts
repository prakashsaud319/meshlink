plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "org.meshlink.app"
    compileSdk = 35
    defaultConfig { applicationId = "org.meshlink.app"; minSdk = 26; targetSdk = 35; versionCode = 2; versionName = "0.2.0-experimental"; testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"; javaCompileOptions { annotationProcessorOptions { arguments["room.schemaLocation"] = "$projectDir/schemas" } } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    buildTypes { release { isMinifyEnabled = false } }
    bundle { language { enableSplit = false } }
}
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
dependencies {
    implementation(project(":core:protocol"))
    implementation("com.google.android.gms:play-services-nearby:19.5.1")
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("org.maplibre.gl:android-sdk-opengl:13.5.5")
    annotationProcessor("androidx.room:room-compiler:2.6.1")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.room:room-testing:2.6.1")
    androidTestImplementation("androidx.test:core:1.6.1")
}
