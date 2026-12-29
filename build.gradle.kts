import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.targets.js.yarn.YarnPlugin
import org.jetbrains.kotlin.gradle.targets.js.yarn.YarnRootExtension

plugins {
    kotlin("multiplatform") version "2.5.0"
    id("maven-publish")
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

kotlin {
    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
        testRuns["test"].executionTask.configure {
            useJUnitPlatform()
        }
    }
    js {
        browser {
            commonWebpackConfig {
                cssSupport {
                    enabled.set(true)
                }
            }
        }
    }
    val hostOs = System.getProperty("os.name")
    val isMingwX64 = hostOs.startsWith("Windows")
    when {
        hostOs == "Mac OS X" -> macosArm64("native")
        hostOs == "Linux" -> linuxX64("native")
        isMingwX64 -> mingwX64("native")
        else -> throw GradleException("Host OS is not supported in Kotlin/Native.")
    }

    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

val projectArtifactId = "hello-kmp"
val validPublications = listOf("jvm", "js", "kotlinMultiplatform")

publishing {
    publications {
        withType<MavenPublication> {
            artifactId = when (name) {
                "kotlinMultiplatform" -> projectArtifactId
                else -> "$projectArtifactId-$name"
            }
        }

        afterEvaluate {
            matching { it.name !in validPublications }.all {
                val targetPublication = this
                tasks.withType<AbstractPublishToMaven>()
                    .matching { it.publication == targetPublication }
                    .configureEach { enabled = false }
            }
        }
    }

    repositories {
        val uploadMavenUser = project.findPropertyAsString("uploadMavenUser")
        val uploadMavenPassword = project.findPropertyAsString("uploadMavenPassword")

        if (uploadMavenUser != null && uploadMavenPassword != null) {
            maven {
                name = "GitHubPackages"
                url = uri("https://maven.pkg.github.com/fukusaka/template-gradle-kmp-library")
                credentials {
                    username = uploadMavenUser
                    password = uploadMavenPassword
                }
            }
        }
    }
}

// Override vulnerable transitive npm dependencies of the Kotlin/JS test tooling (mocha, karma-webpack).
// Remove these once the Kotlin Gradle plugin ships versions that no longer need them.
plugins.withType<YarnPlugin> {
    the<YarnRootExtension>().apply {
        resolution("**/mocha/diff", "8.0.4")
        resolution("**/mocha/glob", "15.0.19")
        resolution("**/mocha/minimatch", "11.0.30")
        resolution("**/mocha/serialize-javascript", "7.1.7")
        resolution("**/karma-webpack/minimatch", "11.0.30")
    }
}
