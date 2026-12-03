import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.multiplatform)
}

/*
 * Código compartilhado com o app Android (mesmos arquivos, sem cópia):
 * domínio, base de alimentos/parser/IA, contrato de persistência, tema e componentes Compose.
 * Só entra aqui o que não depende de APIs Android.
 */
val shared = rootProject.file("app/src/main/java/com/metabol/app")

sourceSets {
    main {
        kotlin.srcDirs(
            "src/main/kotlin",
            "$shared/domain",
            "$shared/data/nutrition",
            "$shared/data/store",
            "$shared/ui/theme",
            "$shared/ui/dashboard/components",
            "$shared/ui/dashboard/common",
        )
    }
    test {
        kotlin.srcDirs("src/test/kotlin", rootProject.file("app/src/test/java"))
    }
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(libs.compose.mp.icons.core)
    implementation(libs.kotlinx.coroutines.swing)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.anthropic.java)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}

compose.desktop {
    application {
        mainClass = "com.metabol.desktop.MainKt"
        jvmArgs += listOf("-Dfile.encoding=UTF-8")

        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Exe, TargetFormat.Dmg, TargetFormat.Deb)
            packageName = "Metabol"
            packageVersion = "1.0.0"
            description = "Calorias, carga glicêmica, índice insulinêmico e jejum intermitente"
            vendor = "Metabol"
            copyright = "© 2026 Metabol"
            // Inclui o runtime Java completo (o SDK da Anthropic usa Jackson/OkHttp via reflexão).
            includeAllModules = true

            windows {
                iconFile.set(project.file("icons/metabol.ico"))
                menuGroup = "Metabol"
                shortcut = true
                menu = true
                dirChooser = true
                perUserInstall = true
                // Mantém o mesmo UUID entre versões para que o instalador atualize em vez de duplicar.
                upgradeUuid = "5b0f3a52-7c1e-4a39-9d55-2f6a8c1e9b47"
            }
            macOS {
                iconFile.set(project.file("icons/metabol.icns"))
                bundleID = "com.metabol.desktop"
                appCategory = "public.app-category.healthcare-fitness"
                dockName = "Metabol"
            }
            linux {
                iconFile.set(project.file("icons/metabol.png"))
            }
        }

        buildTypes.release.proguard {
            isEnabled.set(false)
        }
    }
}
