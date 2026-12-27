#!/usr/bin/env bash
# GSG Launcher: Termux icin PetLib duzeltmesi.  Kullanim: bash termux_fix.sh [proje_klasoru]
# - PetLib (Rust) artik -Darch=arm64 ile yalnizca arm64'u derler (Termux'ta tek hedef gercekci).
# - rustup yoksa (Termux) rustc sysroot'unda hedefin varligina bakar.
# Yedek: build.gradle.kts.bak
set -euo pipefail
P="${1:-.}"; P="$(cd "$P" && pwd)"
T="$P/PetLib/build.gradle.kts"
[ -f "$P/gradlew" ] && [ -f "$T" ] || { echo "HATA: $P bir GSG proje koku degil"; exit 1; }
grep -q "gsgArch" "$T" && { echo "Zaten uygulanmis."; exit 0; }
cp "$T" "$T.bak"
cat > "$T" <<'GSG_EOF'
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.movtery.petlib"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        minSdk = 26
        consumerProguardFiles("proguard-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.material3)
}

/*
 * Rust 交叉编译：经 cargo-ndk 构建 cdylib 并注入 jniLibs。
 * 需要本机安装 rustup、cargo-ndk（cargo install cargo-ndk），
 * 以及四个 Android target（rustup target add <triple>）。
 */
val allRustAbis = mapOf(
    "arm64-v8a" to "aarch64-linux-android",
    "armeabi-v7a" to "armv7-linux-androideabi",
    "x86" to "i686-linux-android",
    "x86_64" to "x86_64-linux-android",
)
// GSG: -Darch=arm64 (veya armeabi-v7a, x86, x86_64) verilirse yalnızca o hedef derlenir (ör. Termux).
val gsgArch: String = System.getProperty("arch", "all")
val gsgAbiAlias = mapOf("arm64" to "arm64-v8a", "arm" to "armeabi-v7a", "armv7" to "armeabi-v7a")
val rustAbis: Map<String, String> = if (gsgArch == "all") allRustAbis else {
    val abi = gsgAbiAlias[gsgArch] ?: gsgArch
    allRustAbis.filterKeys { it == abi }.ifEmpty { allRustAbis }
}
val petlibJniLibs = layout.buildDirectory.dir("petlib-jniLibs")

val cargoBuild = tasks.register("cargoBuild") {
    group = "build"
    description = "Cross-compiles the PetLib Rust core (cdylib) for the selected ABIs via cargo-ndk."
    inputs.dir("rust/src")
    inputs.file("rust/Cargo.toml")
    inputs.file("rust/Cargo.lock")
    outputs.dir(petlibJniLibs)
    doLast {
        fun tool(command: String, args: List<String>): String? = try {
            val process = ProcessBuilder(listOf(command) + args)
                .redirectErrorStream(true)
                .start()
            val output = process.inputStream.bufferedReader().readText()
            process.waitFor()
            if (process.exitValue() == 0) output.trim() else null
        } catch (_: java.io.IOException) {
            null
        }

        if (tool("cargo", listOf("--version")) == null) {
            logger.warn("PetLib: Rust toolchain (cargo) is not installed. Skipping PetLib Rust core build.")
            return@doLast
        }
        if (tool("cargo", listOf("ndk", "--version")) == null) {
            logger.warn("PetLib: cargo-ndk is not installed. Skipping PetLib Rust core build. (Install with: cargo install cargo-ndk)")
            return@doLast
        }
        // GSG: rustup yoksa (ör. Termux) rustc sysroot'unda hedefin standart kitaplığı var mı bakılır
        val installedTargets = tool("rustup", listOf("target", "list", "--installed")) ?: run {
            val sysroot = tool("rustc", listOf("--print", "sysroot"))
            if (sysroot == null) "" else
                java.io.File(sysroot, "lib/rustlib").listFiles()?.joinToString("\n") { it.name } ?: ""
        }
        val missing = rustAbis.values.filter { triple -> !installedTargets.contains(triple) }
        if (missing.isNotEmpty()) {
            logger.warn("PetLib: Missing Rust Android targets (${missing.joinToString(" ")}). Skipping PetLib Rust core build.")
            return@doLast
        }

        val outDir = petlibJniLibs.get().asFile.apply { mkdirs() }
        val command = listOf(
            "cargo", "ndk",
            "--platform", "26",
            "--output-dir", outDir.absolutePath,
        ) + rustAbis.values.flatMap { listOf("--target", it) } +
            listOf("build", "--release")
        try {
            val processBuilder = ProcessBuilder(command)
                .directory(project.file("rust"))
                .redirectErrorStream(true)
            val env = processBuilder.environment()
            env["PATH"] = "/data/data/com.termux/files/usr/bin:" + (env["PATH"] ?: "")
            env["CC_aarch64_linux_android"] = "/data/data/com.termux/files/usr/bin/clang"
            env["CXX_aarch64_linux_android"] = "/data/data/com.termux/files/usr/bin/clang++"
            env["CARGO_TARGET_AARCH64_LINUX_ANDROID_LINKER"] = "/data/data/com.termux/files/usr/bin/clang"
            val process = processBuilder.start()
            val output = process.inputStream.bufferedReader().readText()
            val exit = process.waitFor()
            println(output)
            if (exit != 0) {
                logger.warn("PetLib: cargo-ndk build failed with exit code $exit. Skipping PetLib Rust core build.\n$output")
            }
        } catch (e: Exception) {
            logger.warn("PetLib: Failed to execute cargo-ndk build: \${e.message}. Skipping PetLib Rust core build.")
        }
    }
}

androidComponents {
    onVariants { variant ->
        // cargo-ndk 产物目录（build/petlib-jniLibs/<abi>/libpetlib.so）。
        variant.sources.jniLibs?.addStaticSourceDirectory(
            petlibJniLibs.get().asFile.apply { mkdirs() }.absolutePath
        )
    }
}

tasks.named("preBuild") {
    dependsOn(cargoBuild)
}
GSG_EOF
echo "Tamam: $T guncellendi (yedek: $T.bak)"
echo "Derleme: cd $P && gradle build -x test -x lint -Darch=arm64"
