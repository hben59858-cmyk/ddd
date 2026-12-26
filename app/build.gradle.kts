plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
val midrollMinutes = (providers.gradleProperty("midrollMinutes").orNull
    ?: Regex("""midroll_minutes:\s*(\d+)""").find(rootProject.file("app_config.yaml").readText())!!.groupValues[1]).toLong()

android {
    namespace = "dev.mome.nativeapp"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.fromdevstudio.devxcinema"
        // Release ads stay off until your real AdMob App ID is supplied with -PadmobAppId=...
        buildConfigField("String", "ADMOB_APP_ID", "\"${providers.gradleProperty("admobAppId").getOrElse("")}\"")
        buildConfigField("String", "LIVE_AD_UNIT_ID", "\"ca-app-pub-3739652302319174/7404549858\"")
        buildConfigField("long", "MIDROLL_MS", "${midrollMinutes * 60_000}L")
        minSdk = 24
        targetSdk = 35
        versionCode = 2009
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    signingConfigs {
        create("debugConfig") {
            storeFile = file("${rootDir}/debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }
    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("debugConfig")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation("com.google.android.libraries.ads.mobile.sdk:ads-mobile-sdk:1.7.0")
    implementation("androidx.work:work-runtime-ktx:2.10.0")
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    // implementation("com.github.jeziellago:compose-markdown:0.5.4")
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("androidx.media3:media3-exoplayer:1.5.1")
    implementation("org.jellyfin.media3:media3-ffmpeg-decoder:1.5.0+1")
    implementation("androidx.media3:media3-exoplayer-hls:1.5.1")
    implementation("androidx.media3:media3-exoplayer-dash:1.5.1")
    implementation("androidx.media3:media3-ui:1.5.1")
    implementation("androidx.media3:media3-session:1.5.1")
    implementation("com.google.android.gms:play-services-cast-framework:22.3.1")
    implementation("androidx.mediarouter:mediarouter:1.8.0-beta01")
    implementation("org.nanohttpd:nanohttpd:2.3.1")
    // androidTestImplementation("androidx.test:core-ktx:1.6.1")
    // androidTestImplementation("androidx.test.ext:junit:1.2.1")
    // androidTestImplementation("androidx.test:runner:1.6.2")
}

configurations.configureEach {
    exclude(group = "com.google.android.gms", module = "play-services-ads")
    exclude(group = "com.google.android.gms", module = "play-services-ads-lite")
}
