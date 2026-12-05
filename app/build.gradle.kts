plugins {
    id("com.android.application")
}

android {
    namespace = "dev.linkora.community.sample.subdomain"
    compileSdk = 37

    defaultConfig {
        applicationId = "dev.linkora.community.sample.subdomain"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("communityDebug") {
            storeFile = rootProject.file(".keys/community-debug.jks")
            storePassword = "community-sample"
            keyAlias = "community-subdomain-sample"
            keyPassword = "community-sample"
        }
    }

    flavorDimensions += "host"
    productFlavors {
        create("production") {
            dimension = "host"
            manifestPlaceholders["linkoraModulePermission"] = "top.linkora.permission.BIND_MODULE"
        }
        create("qa") {
            dimension = "host"
            applicationIdSuffix = ".qa"
            versionNameSuffix = "-qa"
            manifestPlaceholders["linkoraModulePermission"] = "top.linkora.permission.BIND_MODULE_QA"
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("communityDebug")
        }
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        aidl = true
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
