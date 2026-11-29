import java.util.Properties
import java.io.FileInputStream



plugins {
    id("com.android.application")
    id("dev.flutter.flutter-gradle-plugin")
    id("com.google.gms.google-services")
}

// Đọc cấu hình ký release từ android/key.properties (không commit file này vì
// build). Nếu file không tồn tại, app vẫn build được nhờ ci-fallback-keystore.jks bên dưới.
val keystoreProperties = Properties()
val keystorePropertiesFile = rootProject.file("key.properties")
val hasReleaseSigning = keystorePropertiesFile.exists()
if (hasReleaseSigning) {
    keystoreProperties.load(FileInputStream(keystorePropertiesFile))
}

val ciFallbackKeystoreFile = file("ci-fallback-keystore.jks")
val hasCiFallbackSigning = ciFallbackKeystoreFile.exists()
val ciFallbackAlias = "eyecare_ci_fallback"
val ciFallbackPassword = "eyecare_ci_fallback"

android {
    namespace = "com.eyecare.eye_care_ai"
    compileSdk = flutter.compileSdkVersion
    ndkVersion = flutter.ndkVersion

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        isCoreLibraryDesugaringEnabled = true
    }

    defaultConfig {
        applicationId = "com.eyecare.eye_care_ai"
        // health plugin (HealthKit/Health Connect) requires minSdk 26+;
        // flutter.minSdkVersion mặc định thấp hơn nên phải ghi đè ở đây.
        minSdk = 26
        targetSdk = flutter.targetSdkVersion
        versionCode = flutter.versionCode
        versionName = flutter.versionName
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                keyAlias = keystoreProperties["keyAlias"] as String
                keyPassword = keystoreProperties["keyPassword"] as String
                storeFile = file(keystoreProperties["storeFile"] as String)
                storePassword = keystoreProperties["storePassword"] as String
            }
        } else if (hasCiFallbackSigning) {
            create("ciFallback") {
                keyAlias = ciFallbackAlias
                keyPassword = ciFallbackPassword
                storeFile = ciFallbackKeystoreFile
                storePassword = ciFallbackPassword
            }
        }
    }

    buildTypes {
        release {
            signingConfig = when {
                hasReleaseSigning -> signingConfigs.getByName("release")
                hasCiFallbackSigning -> signingConfigs.getByName("ciFallback")
                else -> signingConfigs.getByName("debug")
            }
        }
    }
}

dependencies {
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
    implementation("androidx.work:work-runtime-ktx:2.9.0")
}

flutter {
    source = "../.."
}