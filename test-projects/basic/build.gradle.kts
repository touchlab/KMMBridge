plugins {
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kmmbridge) apply false
    alias(libs.plugins.kmmbridge.github) apply false
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}

/** Fails unless Gradle isolated projects is active. Used by KMMBridge's IsolatedProjectsTest. */
abstract class VerifyIsolatedProjects : DefaultTask() {
    @get:Inject
    abstract val buildFeatures: BuildFeatures

    @TaskAction
    fun verify() {
        check(buildFeatures.isolatedProjects.active.get()) { "Isolated projects is not active" }
    }
}

tasks.register<VerifyIsolatedProjects>("verifyIsolatedProjects")
