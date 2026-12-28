@file:OptIn(ExperimentalWasmDsl::class)

import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.kotlin.dsl.assign
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.targets.js.nodejs.NodeJsEnvSpec
import org.jetbrains.kotlin.gradle.targets.js.nodejs.NodeJsPlugin
import org.jetbrains.kotlin.gradle.targets.js.yarn.YarnPlugin
import org.jetbrains.kotlin.gradle.targets.js.yarn.YarnRootEnvSpec
import org.jetbrains.kotlin.gradle.targets.js.yarn.yarn
import org.jetbrains.kotlin.gradle.targets.wasm.nodejs.WasmNodeJsEnvSpec
import org.jetbrains.kotlin.gradle.targets.wasm.yarn.WasmYarnRootEnvSpec
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

plugins {
    signing
    `maven-publish`
    kotlin("multiplatform") version "2.2.10"
    id("org.jetbrains.dokka") version "2.1.0"
}
val rawgroup = "com.mingliqiye.exception"
group = rawgroup
version = "1.1.5-Final"

repositories {
    mavenCentral()
}

val buildDir = file("./build")

kotlin {
    withSourcesJar()
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    jvmToolchain(8)
    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.fromTarget("1.8"))
        }
    }
    androidNativeX64()
    androidNativeX86()
    androidNativeArm32()
    androidNativeArm64()
    iosX64()
    iosArm64()
    macosArm64()
    macosX64()
    iosSimulatorArm64()
    watchosArm32()
    watchosArm64()
    watchosX64()
    watchosSimulatorArm64()
    watchosDeviceArm64()
    tvosX64()
    tvosArm64()
    tvosSimulatorArm64()
    linuxX64()
    linuxArm64()
    mingwX64()
    wasmJs {
        browser()
        nodejs()
    }
    wasmWasi {
        nodejs()
    }
    js {
        browser()
        nodejs()
        binaries.library()
        generateTypeScriptDefinitions()
    }
}
tasks.named<Test>("jvmTest") {
    useJUnitPlatform()
}

rootProject.plugins.withType<NodeJsPlugin> {
    rootProject.extensions.configure<NodeJsEnvSpec>("kotlinNodeJsSpec") { download = false }
}
rootProject.plugins.withType<YarnPlugin> {
    rootProject.extensions.configure<YarnRootEnvSpec>("kotlinYarnSpec") { download = false }
}
rootProject.extensions.configure<WasmNodeJsEnvSpec>("kotlinWasmNodeJsSpec") { download = false }
rootProject.extensions.configure<WasmYarnRootEnvSpec>("kotlinWasmYarnSpec") { download = false }

tasks.register<Jar>("kotlinDocJar") {
    group = "build"
    archiveClassifier.set("kotlindoc")
    dependsOn("dokkaGeneratePublicationHtml")
    from(buildDir.resolve("dokka/html"))
}

publishing {
    publications.withType<MavenPublication>().configureEach {
        // 文档 jar 是同一个物理文件，只能挂到根发布（kotlinMultiplatform）。
        // 如果所有 target 发布都挂它，signing 会为每个发布生成 Sign 任务，并都去写同一个
        // ...-kotlindoc.jar.asc，触发 Gradle 的 overlapping outputs / implicit dependency 校验失败。
        if (name == "kotlinMultiplatform") {
            artifact(tasks.named("kotlinDocJar"))
        }
        pom {
            name = "mingli-exception"
            url = "https://mingli-exception.mingliqiye.com"
            description = "Mingli BaseException"
            licenses {
                license {
                    name = "The Apache License, Version 2.0"
                    url = "http://www.apache.org/licenses/LICENSE-2.0.txt"
                }
            }
            developers {
                developer {
                    id = "minglipro"
                    name = "mingli"
                    email = "minglipro@163.com"
                }
            }
            scm {
                connection = "scm:git:https://git.mingliqiye.com/minglipro/mingli-exception.git"
                developerConnection = "scm:git:https://git.mingliqiye.com:minglipro/mingli-exception.git"
                url = "https://git.mingliqiye.com/minglipro/mingli-exception"
            }
        }
    }
    signing {
        sign(publishing.publications)
    }
}

tasks.build {
    dependsOn("kotlinDocJar")
}

tasks.withType<org.gradle.jvm.tasks.Jar> {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from("LICENSE") { into("META-INF") }
    from("NOTICE") { into("META-INF") }
    manifest {
        attributes(
            mapOf(
                "Specification-Title" to name,
                "Specification-Version" to version,
                "Specification-Vendor" to "minglipro",
                "Specification-Build-Time" to
                    LocalDateTime
                        .now()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSSS")),
                "Specification-Package" to rawgroup,
                "Specification-Build-Number" to "1",
                "Specification-Build-Toolchain-Jvm" to
                    java.toolchain.languageVersion
                        .get()
                        .asInt(),
                "Specification-Build-OS" to System.getProperty("os.name"),
                "Specification-Build-Java" to System.getProperty("java.version"),
                "Specification-Build-Java-Vendor" to System.getProperty("java.vendor"),
                "Specification-Build-Java-Vendor-URL" to System.getProperty("java.vendor.url"),
                "Implementation-Title" to name,
                "Implementation-Version" to version,
                "Implementation-Package" to rawgroup,
                "Implementation-Vendor" to "minglipro",
                "Implementation-Build-Time" to
                    LocalDateTime
                        .now()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSSS")),
            ),
        )
    }
}

val repoUser = System.getenv("MAVEN_REPO_USER")
val repoPass = System.getenv("MAVEN_REPO_PASS")

publishing {
    repositories {
        maven {
            name = "MingliqiyeReleases"
            url = uri("https://repository.mingliqiye.com/repository/maven-releases/")
            credentials {
                username = repoUser
                password = repoPass
            }
            mavenContent {
                releasesOnly()
            }
        }
        maven {
            name = "MingliqiyeSnapshots"
            url = uri("https://repository.mingliqiye.com/repository/maven-snapshots/")
            credentials {
                username = repoUser
                password = repoPass
            }
            mavenContent {
                snapshotsOnly()
            }
        }
        maven {
            name = "MingliqiyeGradlePluginReleases"
            url = uri("https://repository.mingliqiye.com/repository/gradle-plugin-releases/")
            credentials {
                username = repoUser
                password = repoPass
            }
            mavenContent {
                releasesOnly()
            }
        }
        maven {
            name = "MingliqiyeGradlePluginSnapshots"
            url = uri("https://repository.mingliqiye.com/repository/gradle-plugin-snapshots/")
            credentials {
                username = repoUser
                password = repoPass
            }
            mavenContent {
                snapshotsOnly()
            }
        }
    }
}

val gpgPrivateKey = System.getenv("GPG_PRIVATE_KEY")?.replace("\r\n", "\n")
val gpgPassphrase: String? = System.getenv("GPG_PASSPHRASE")

signing {
    if (!gpgPrivateKey.isNullOrBlank()) {
        useInMemoryPgpKeys(gpgPrivateKey, gpgPassphrase ?: "")
    } else {
        useGpgCmd()
    }
}
