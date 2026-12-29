import co.touchlab.kmmbridge.KmmBridgeExtension

plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

val GROUP: String by project
val LIBRARY_VERSION: String by project
group = GROUP
version = LIBRARY_VERSION

/**
 * Which artifact manager to configure. KMMBridge's tests switch this with -PARTIFACT_MANAGER=...
 * - test: the test plugin's TestArtifactManager (default)
 * - maven: maven-publish to a local repo in build/repo
 * - github: the GitHub plugin's release artifacts and GitHub Packages repository
 */
val artifactManagerType = providers.gradleProperty("ARTIFACT_MANAGER").getOrElse("test")

when (artifactManagerType) {
    "test", "maven" -> apply(plugin = "co.touchlab.kmmbridge.test")
    "github" -> apply(plugin = "co.touchlab.kmmbridge.github")
    else -> error("Unknown ARTIFACT_MANAGER '$artifactManagerType'")
}
if (artifactManagerType != "test") {
    apply(plugin = "maven-publish")
}

kotlin {
    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64()
    ).forEach {
        it.binaries.framework {
            isStatic = true
        }
    }
}

configure<KmmBridgeExtension> {
    when (artifactManagerType) {
        "test" -> testArtifacts()
        "maven" -> {
            configure<PublishingExtension> {
                repositories.maven {
                    name = "local"
                    url = uri(layout.buildDirectory.dir("repo"))
                }
            }
            mavenPublishArtifacts(repository = "local")
        }
        "github" -> {
            gitHubReleaseArtifacts()
            addGithubPackagesRepository()
        }
    }
    spm(swiftToolVersion = "5.8", spmDirectory = "../") {
        iOS { v("14") }
    }
}
