import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.posely"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.posely"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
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

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

/**
 * 编译 debug APK 并复制到根目录 dist/，文件名带版本号与时间戳。
 *
 * 用法：./gradlew distApk
 * 产物：dist/Posely_v1.0_debug_20261210_2054.apk
 *
 * dist/ 不做自动清理，旧文件需手动删除。
 */
tasks.register("distApk") {
    group = "distribution"
    description = "编译 debug APK 并复制到 dist/，文件名带版本号与时间戳"

    dependsOn("assembleDebug")

    // 配置期就把这些值取出来，避免执行期访问 project（configuration cache 要求）
    val appName = rootProject.name
    val versionName = android.defaultConfig.versionName ?: "unknown"
    val apkFile = layout.buildDirectory.file("outputs/apk/debug/app-debug.apk")
    val distDir = rootProject.layout.projectDirectory.dir("dist")

    doLast {
        val source = apkFile.get().asFile
        if (!source.exists()) {
            throw GradleException("找不到 APK：${source.absolutePath}")
        }

        val targetDir = distDir.asFile.apply { mkdirs() }

        // 构建产物没变化就不重复复制，避免每次 Run 都往 dist/ 堆一个几十 MB 的文件
        val newest = targetDir.listFiles { file -> file.extension == "apk" }
            ?.maxByOrNull { it.lastModified() }
        if (newest != null &&
            newest.length() == source.length() &&
            newest.lastModified() >= source.lastModified()
        ) {
            logger.lifecycle("APK 内容未变化，跳过复制")
            return@doLast
        }

        val stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm"))
        val target = targetDir.resolve("${appName}_v${versionName}_debug_$stamp.apk")

        source.copyTo(target, overwrite = true)
        logger.lifecycle("APK 已复制到 ${target.absolutePath}")
    }
}

// 让 Android Studio 的普通构建（assembleDebug）也自动产出一份带时间戳的副本。
// 注意不要改成 assembleDebug.dependsOn(distApk)，那会形成循环依赖。
tasks.matching { it.name == "assembleDebug" }.configureEach {
    finalizedBy("distApk")
}