import java.net.HttpURLConnection
import java.net.URI
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.Properties
import java.util.zip.ZipInputStream

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Release signing: environment variables (CI) or the gitignored keystore.properties (local). Without them the release
// APK is left unsigned — never signed with a debug key.
val keystoreProps = Properties().apply {
    rootProject.file("keystore.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}

fun signingValue(env: String, prop: String): String? = System.getenv(env) ?: keystoreProps.getProperty(prop)

val releaseStoreFile = signingValue("SUFLYOR_KEYSTORE_FILE", "storeFile")

android {
    namespace = "com.rodolfostanic.teleponto"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.rodolfostanic.teleponto"
        minSdk = 29
        targetSdk = 36
        versionCode = 12
        versionName = "0.12"
        ndk {
            abiFilters += "arm64-v8a"
        }
        // English and Portuguese models are inside the APK; the lite build leaves them out (see below).
        buildConfigField("boolean", "BUNDLED_MODELS", "true")
    }

    signingConfigs {
        if (releaseStoreFile != null) {
            create("release") {
                storeFile = file(releaseStoreFile)
                storePassword = signingValue("SUFLYOR_KEYSTORE_PASSWORD", "storePassword")
                keyAlias = signingValue("SUFLYOR_KEY_ALIAS", "keyAlias")
                keyPassword = signingValue("SUFLYOR_KEY_PASSWORD", "keyPassword")
                enableV1Signing = false
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    buildTypes {
        debug {
            // Installs next to the release app, so testing never touches the real script library.
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-dev"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release")
        }
        // Suflyor-<version>-lite.apk: the release build without speech models (about 100 MB smaller). Every language,
        // English and Portuguese too, is a speech pack installed from Settings. Same package and key as the full
        // APK, so either installs over the other and keeps the scripts.
        create("lite") {
            initWith(getByName("release"))
            matchingFallbacks += "release"
            versionNameSuffix = "-lite"
            buildConfigField("boolean", "BUNDLED_MODELS", "false")
        }
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    androidResources {
        // The speech model is read straight from assets; keep it uncompressed so loading is fast.
        noCompress += listOf("onnx")
        // Only the app's own languages: library strings (Compose, Material) otherwise show up in a third language.
        localeFilters += listOf("en", "pt-rBR")
    }

    packaging {
        jniLibs {
            // The JNI library links only onnxruntime; sherpa-onnx's C and C++ API libraries are not used.
            excludes += listOf("**/libsherpa-onnx-c-api.so", "**/libsherpa-onnx-cxx-api.so")
        }
    }

    // CI runs lintDebug: new problems fail the build, the ones known when lint was added sit in the baseline.
    lint {
        baseline = file("lint-baseline.xml")
        abortOnError = true
        checkReleaseBuilds = false
    }

    // No encrypted dependency blob for Google in the APK: keeps builds reproducible and scanners quiet.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

dependencies {
    // sherpa-onnx v1.13.8 (Apache-2.0), downloaded by fetchSpeechAssets.
    implementation(files("libs/sherpa-onnx-1.13.8.aar"))

    // 2026.06.01 = Compose 1.11 / Material3 1.4: the last line that builds with AGP 9.0 and compileSdk 36.
    implementation(platform("androidx.compose:compose-bom:2026.06.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.13.0")

    testImplementation("junit:junit:4.13.2")
}

// ---- Speech engine, English and Portuguese models -------------------------------------------------------------
// Not stored in git: downloaded once from their official sources, pinned to exact revisions and checked by SHA-256.
// Licenses: see THIRD_PARTY_NOTICES.md.

private val enModelBase =
    "https://huggingface.co/csukuangfj/sherpa-onnx-streaming-zipformer-en-2023-06-26/resolve/672fbf1b30579d6585301139bb363f42a0ad4a24"

private val speechAssets = listOf(
    Triple(
        "libs/sherpa-onnx-1.13.8.aar",
        "https://github.com/k2-fsa/sherpa-onnx/releases/download/v1.13.8/sherpa-onnx-1.13.8.aar",
        "633c24321e06b1fe79feafa03ea16cbc0f8a286641e2da3559bac91bdb13bd96",
    ),
    // English: streaming Zipformer trained on LibriSpeech (icefall 2023-05-17, 320 ms chunks), int8 encoder and joiner.
    Triple("src/main/assets/asr-en/encoder.int8.onnx", "$enModelBase/encoder-epoch-99-avg-1-chunk-16-left-128.int8.onnx", "563fde436d16cf7607cf408cd6b30909819d03162652ef389c2450ced3f45ac1"),
    Triple("src/main/assets/asr-en/decoder.onnx", "$enModelBase/decoder-epoch-99-avg-1-chunk-16-left-128.onnx", "7bf787f90b194b307e5a4ad6a34fadb4e748304c35f78a8d66358a05b13ee6ef"),
    Triple("src/main/assets/asr-en/joiner.int8.onnx", "$enModelBase/joiner-epoch-99-avg-1-chunk-16-left-128.int8.onnx", "d944208d660d67c8d72cd2acaeac971fa5ceb8c80e76c1968148846fedd6e297"),
    Triple("src/main/assets/asr-en/tokens.txt", "$enModelBase/tokens.txt", "49e3c2646595fd907228b3c6787069658f67b17377c60aeb8619c4551b2316fb"),
    // The same LibriSpeech BPE-500 vocabulary (its model file equals the one in the repo above), for script-word hints.
    Triple(
        "src/main/assets/asr-en/bpe.vocab",
        "https://huggingface.co/csukuangfj/icefall-asr-librispeech-conformer-ctc-jit-bpe-500-2021-11-09/resolve/66448a2164b7a67cc4d2118a2f1b2709d9fde148/data/lang_bpe_500/unigram_500.vocab",
        "28c02989b3cd8c2ffa974b1e33f97ec6cded170bda622ca627b7330b41c6c827",
    ),
)

// Portuguese: Kroko PT community 64-L (CC BY-SA), extracted from the pinned speech pack zip into assets/asr-pt.
private val ptPackUrl =
    "https://github.com/olerast67/voice-teleprompter-android/releases/download/speech-packs-1/suflyor-speech-pt-1.zip"
private val ptPackSha = "cd010ecdf64ab99c75c36b2c640f5621c958a78fb36e1033e9ce44557a3095b6"
private val ptPackFiles = setOf("encoder.onnx", "decoder.onnx", "joiner.onnx", "tokens.txt")

private fun sha256(file: File): String {
    val md = MessageDigest.getInstance("SHA-256")
    file.inputStream().use { input ->
        val buf = ByteArray(1 shl 16)
        while (true) {
            val n = input.read(buf)
            if (n < 0) break
            md.update(buf, 0, n)
        }
    }
    return md.digest().joinToString("") { "%02x".format(it) }
}

private fun download(url: String, to: File) {
    var lastError: Exception? = null
    repeat(3) { attempt ->
        try {
            val conn = URI(url).toURL().openConnection() as HttpURLConnection
            conn.connectTimeout = 30_000
            conn.readTimeout = 60_000
            conn.instanceFollowRedirects = true
            conn.inputStream.use { input -> to.outputStream().use { input.copyTo(it) } }
            return
        } catch (e: Exception) {
            lastError = e
            if (attempt < 2) Thread.sleep(2_000L * (attempt + 1))
        }
    }
    throw GradleException("Could not download $url", lastError)
}

val fetchSpeechAssets by tasks.registering {
    group = "build setup"
    description = "Downloads the speech recognition library and the speech models (not stored in git)."
    val dir = layout.projectDirectory.asFile
    doLast {
        for ((path, url, sha) in speechAssets) {
            val target = File(dir, path)
            if (target.exists() && sha256(target) == sha) continue
            target.parentFile.mkdirs()
            logger.lifecycle("Downloading $url")
            val part = File(target.parentFile, target.name + ".part")
            download(url, part)
            val got = sha256(part)
            if (got != sha) {
                part.delete()
                throw GradleException("Checksum mismatch for $path: expected $sha, got $got")
            }
            Files.move(part.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }
        // Remove any leftover Russian/Turkish models from earlier builds.
        listOf("src/main/assets/asr-ru", "src/main/assets/asr-tr").forEach { oldDir ->
            File(dir, oldDir).takeIf { it.exists() }?.deleteRecursively()
        }
        val ptDir = File(dir, "src/main/assets/asr-pt")
        if (!ptPackFiles.all { File(ptDir, it).isFile }) {
            ptDir.mkdirs()
            val zipPart = File(ptDir, "pt-pack.zip.part")
            logger.lifecycle("Downloading $ptPackUrl")
            download(ptPackUrl, zipPart)
            val got = sha256(zipPart)
            if (got != ptPackSha) {
                zipPart.delete()
                throw GradleException("Checksum mismatch for suflyor-speech-pt-1.zip: expected $ptPackSha, got $got")
            }
            ZipInputStream(zipPart.inputStream().buffered()).use { zin ->
                while (true) {
                    val entry = zin.nextEntry ?: break
                    if (!entry.isDirectory && entry.name in ptPackFiles) {
                        File(ptDir, entry.name).outputStream().use { zin.copyTo(it) }
                    }
                }
            }
            zipPart.delete()
        }
    }
}

tasks.named("preBuild") { dependsOn(fetchSpeechAssets) }

// The lite build packs no model folders (asr-en, asr-pt); they stay in src/main/assets for the other builds.
androidComponents {
    onVariants(selector().withBuildType("lite")) { variant ->
        variant.androidResources.ignoreAssetsPatterns.add("<dir>asr-*")
    }
}
