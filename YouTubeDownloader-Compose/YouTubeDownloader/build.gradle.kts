import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm") version "2.0.21"
    id("org.jetbrains.compose") version "1.7.0"
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21"
}

group = "com.example"
version = "1.0.0"

repositories {
    mavenCentral()
    google()
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.9.0")
}

compose.desktop {
    application {
        mainClass = "MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Exe)
            packageName = "YouTubeDownloader"
            packageVersion = "1.0.0"
            description = "Compose for Desktop YouTube Downloader"
            vendor = "MyName"
            includeAllModules = true

            // OS별 yt-dlp 바이너리를 설치 파일에 함께 패키징
            appResourcesRootDir.set(project.layout.projectDirectory.dir("appResources"))

            windows {
                menuGroup = "YouTubeDownloader"
                shortcut = true
                perUserInstall = true
            }

            macOS {
                bundleID = "com.example.youtubedownloader"
            }
        }
    }
}
