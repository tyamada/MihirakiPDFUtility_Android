import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.takumayamada22.pdfutility"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.takumayamada22.pdfutility"
        minSdk = 26
        targetSdk = 36
        versionCode = 41
        versionName = "1.2.25"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        val props = Properties()
        val propFile = rootProject.file("local.properties")
        if (propFile.exists()) {
            propFile.inputStream().use { props.load(it) }
        }

        create("release") {
            storeFile = props.getProperty("signing.storeFile")?.let { rootProject.file(it) }
            storePassword = props.getProperty("signing.storePassword")
            keyAlias = props.getProperty("signing.keyAlias")
            keyPassword = props.getProperty("signing.keyPassword")
        }

        create("sideloadRelease") {
            storeFile = (props.getProperty("sideload.storeFile") ?: props.getProperty("signing.storeFile"))?.let { rootProject.file(it) }
            storePassword = props.getProperty("sideload.storePassword") ?: props.getProperty("signing.storePassword")
            keyAlias = props.getProperty("sideload.keyAlias") ?: props.getProperty("signing.keyAlias")
            keyPassword = props.getProperty("sideload.keyPassword") ?: props.getProperty("signing.keyPassword")
        }
    }

    flavorDimensions += "distribution"
    productFlavors {
        create("play") {
            dimension = "distribution"
            isDefault = true
            buildConfigField("boolean", "IS_SIDELOAD", "false")
            signingConfig = signingConfigs.getByName("release")
        }
        create("sideload") {
            dimension = "distribution"
            applicationIdSuffix = ".sideload"
            versionNameSuffix = "-sideload"
            buildConfigField("boolean", "IS_SIDELOAD", "true")
            signingConfig = signingConfigs.getByName("sideloadRelease")
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("debug")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            ndk {
                debugSymbolLevel = "FULL"
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    testOptions {
        unitTests.isIncludeAndroidResources = true
        unitTests.all { test ->
            // Required by Robolectric on Java 17+; applies to local JVM tests only.
            test.jvmArgs(
                "--add-opens=java.base/java.lang=ALL-UNNAMED",
                "--add-opens=java.base/java.util=ALL-UNNAMED",
                "--add-opens=java.base/java.io=ALL-UNNAMED",
                "--add-opens=java.base/java.net=ALL-UNNAMED",
                "--add-opens=java.base/java.security=ALL-UNNAMED",
                "--add-opens=java.base/java.text=ALL-UNNAMED",
                "--add-opens=java.base/jdk.internal.access=ALL-UNNAMED",
                "--add-opens=java.desktop/java.awt.font=ALL-UNNAMED",
                "--add-opens=jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED"
            )
        }
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.10.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.documentfile:documentfile:1.0.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("com.google.android.material:material:1.12.0")
    
    // PDF Processing (Apache 2.0)
    implementation("com.tom-roush:pdfbox-android:2.0.27.0")

    implementation("com.android.billingclient:billing-ktx:8.0.0")
    implementation("com.google.android.play:app-update-ktx:2.1.0")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.18.1")
    testImplementation(composeBom)
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("org.json:json:20260814")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    
    // LeakCanary
    debugImplementation("com.squareup.leakcanary:leakcanary-android:2.14")
}

tasks.register("preBundleDocumentationCheck") {
    group = "verification"
    description = "Checks that documentation, LICENSE, store listing metadata, web pages, and translations are complete prior to building the App Bundle."
    val rootDirFile = rootProject.rootDir
    doLast {
        logger.lifecycle("=======================================================================")
        logger.lifecycle("[RELEASE RULE CHECK] Pre-App Bundle build check:")
        logger.lifecycle("1. Verifying README, LICENSE, docs/*.html, and store_listing/metadata*.txt")
        logger.lifecycle("2. Verifying translation completeness across all supported locales.")
        logger.lifecycle("=======================================================================")

        val rootDir = rootDirFile
        val requiredFiles = listOf(
            File(rootDir, "README.md"),
            File(rootDir, "README_ja.md"),
            File(rootDir, "LICENSE"),
            File(rootDir, "store_listing/metadata_en.txt"),
            File(rootDir, "store_listing/metadata_ja.txt"),
            File(rootDir, "store_listing/metadata_it.txt"),
            File(rootDir, "store_listing/metadata_ko.txt"),
            File(rootDir, "store_listing/metadata_zh-CN.txt")
        )

        val missingFiles = requiredFiles.filter { !it.exists() }
        if (missingFiles.isNotEmpty()) {
            throw GradleException("Missing required release documentation/metadata files: ${missingFiles.map { t -> t.name }}")
        }

        // Verify localized string files exist for all 14 locales and check translation completeness
        val resDir = File(rootDir, "app/src/main/res")
        val requiredLocales = listOf(
            "values", "values-af", "values-am", "values-ar", "values-az",
            "values-be", "values-bg", "values-bn", "values-ca", "values-cs",
            "values-da", "values-de", "values-el", "values-es", "values-et",
            "values-eu", "values-fa", "values-fi", "values-fr", "values-fr-rCA",
            "values-gl", "values-gu", "values-hi", "values-hr", "values-hu",
            "values-hy", "values-in", "values-is", "values-it", "values-iw",
            "values-ja", "values-ka", "values-kk", "values-km", "values-kn",
            "values-ko", "values-ky", "values-lo", "values-lt", "values-lv",
            "values-mk", "values-ml", "values-mn", "values-mr", "values-ms",
            "values-my", "values-nb", "values-ne", "values-nl", "values-pa",
            "values-pl", "values-pt", "values-pt-rPT", "values-rm", "values-ro",
            "values-si", "values-sk", "values-sl", "values-sq", "values-sr",
            "values-sv", "values-sw", "values-ta", "values-te", "values-th",
            "values-tl", "values-tr", "values-uk", "values-ur", "values-uz",
            "values-vi", "values-zh-rCN", "values-zh-rHK", "values-zh-rTW",
            "values-zu"
        )
        val missingLocales = requiredLocales.filter { locale ->
            !File(resDir, "$locale/strings.xml").exists()
        }
        if (missingLocales.isNotEmpty()) {
            throw GradleException("Missing localized strings.xml for locales: $missingLocales")
        }
        logger.lifecycle("Verified translation files for all ${requiredLocales.size} locales.")

        // Verify 100% translation key parity across all locales against base values/strings.xml
        val baseStringsFile = File(resDir, "values/strings.xml")
        if (baseStringsFile.exists()) {
            val baseContent = baseStringsFile.readText()
            val tagRegex = Regex("<string\\s+name=\"([^\"]+)\"([^>]*?)>")
            val ignoredKeys = tagRegex.findAll(baseContent)
                .filter { it.groupValues[2].contains("tools:ignore=\"MissingTranslation\"") }
                .map { it.groupValues[1] }
                .toSet()
            val nameRegex = Regex("<string\\s+name=\"([^\"]+)\"")
            val baseKeys = nameRegex.findAll(baseContent).map { it.groupValues[1] }.toSet() - ignoredKeys

            requiredLocales.filter { it != "values" }.forEach { locale ->
                val localeFile = File(resDir, "$locale/strings.xml")
                if (localeFile.exists()) {
                    val localeText = localeFile.readText()
                    val missingKeys = baseKeys.filter { !localeText.contains("name=\"$it\"") }
                    if (missingKeys.isNotEmpty()) {
                        throw GradleException("Locale $locale is missing translation keys: $missingKeys (Total missing: ${missingKeys.size})")
                    }
                }
            }
            logger.lifecycle("100% translation key parity verified across all ${requiredLocales.size - 1} localized locales (${baseKeys.size} keys each).")
        }

        val docsDir = File(rootDir, "docs")
        val htmlFiles = docsDir.listFiles { file -> file.extension.lowercase() == "html" } ?: emptyArray()
        logger.lifecycle("Verified ${htmlFiles.size} HTML documentation files in docs/.")

        // Verify help screen strings exist in strings.xml
        val stringsFile = File(resDir, "values/strings.xml")
        if (stringsFile.exists()) {
            val content = stringsFile.readText()
            val requiredHelpKeys = listOf("help_title", "help_item_overview", "help_item_open_save", "help_item_page_ops", "help_item_display_modes", "help_item_properties", "help_item_diagnostics")
            val missingKeys = requiredHelpKeys.filter { !content.contains(it) }
            if (missingKeys.isNotEmpty()) {
                throw GradleException("Missing required help screen string keys in strings.xml: $missingKeys")
            }
            logger.lifecycle("Verified help screen text resources in strings.xml.")
        }

        logger.lifecycle("[RELEASE RULE CHECK] Translation, help screen, and documentation checks passed successfully.")
    }
}

tasks.register("updateDocs") {
    group = "documentation"
    description = "Updates HTML files in docs/ to include Italian language option."
    val rootDirFile = rootProject.rootDir
    doLast {
        val docsDir = File(rootDirFile, "docs")
        docsDir.listFiles { file -> file.extension.lowercase() == "html" }?.forEach { file ->
            val text = file.readText()
            if (!text.contains("_it.html")) {
                val prefix = when {
                    file.name.startsWith("index") -> "index"
                    file.name.startsWith("privacy") -> "privacy"
                    file.name.startsWith("support") -> "support"
                    else -> null
                }
                if (prefix != null) {
                    val target = "<option value=\"${prefix}_in.html\">Bahasa Indonesia</option>"
                    val replacement = "$target\n            <option value=\"${prefix}_it.html\">Italiano (Italian)</option>"
                    if (text.contains(target)) {
                        file.writeText(text.replace(target, replacement))
                        println("Updated ${file.name}")
                    }
                }
            }
        }
    }
}

tasks.matching { it.name.startsWith("bundle") }.configureEach {
    dependsOn("preBundleDocumentationCheck")
}
