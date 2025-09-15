/*
 * Copyright 2024 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

plugins {
    id("com.android.application")
    id("com.google.android.libraries.mapsplatform.secrets-gradle-plugin")
}

//sintaxis de groovy a kotlin
//ya no se ocupa la siguinte linea asi que se comentara
//val mapsApiKey = project.findProperty("MAPS_API_KEY") as  String? ?: ""

repositories {
    mavenCentral()
}


android {
    //compileSdk = libs.versions.compileSdk.get().toInt()
    compileSdk = 34
    defaultConfig {
        applicationId = "com.example.polygons"
        //minSdk = libs.versions.minSdk.get().toInt()
        minSdk = 21
        //targetSdk = libs.versions.targetSdk.get().toInt()
        targetSdk = 34
        //versionCode = libs.versions.versionCode.get().toInt()
        versionCode = 1
        //versionName = libs.versions.versionName.get()
        versionName = "1.0"
        testInstrumentationRunner = "android.support.test.runner.AndroidJUnitRunner"

        //resValue "string", "google_maps_key", mapsApiKey
    }
    buildFeatures {
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android.txt"), "proguard-rules.pro")
        }
    }

    namespace = "com.example.polygons"

}



dependencies {
    implementation(libs.appcompat)
    implementation(libs.playServicesMaps)
    implementation(platform(libs.kotlinBom))
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidxTestExtJunit)
    androidTestImplementation(libs.espressoCore)
    implementation("com.google.maps.android:android-maps-utils:2.2.5")
    implementation("xmlpull:xmlpull:1.1.3.4d_b4_min")

}
configurations.all {
    exclude(group = "xmlpull", module = "xmlpull")
}


secrets {
    // To add your Maps API key to this project:
    // 1. If the secrets.properties file does not exist, create it in the same folder as the local.properties file.
    // 2. Add this line, where YOUR_API_KEY is your API key:
    //        MAPS_API_KEY=YOUR_API_KEY
    propertiesFileName = "secrets.properties"

    // A properties file containing default secret values. This file can be
    // checked in version control.
    defaultPropertiesFileName = "local.defaults.properties"
}
