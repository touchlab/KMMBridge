package co.touchlab.kmmbridge

import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test

/**
 * Smoke tests KMMBridge with Gradle isolated projects (which also enables the configuration cache).
 * Reading another project's state, or referencing `Project` from a task action, fails these builds.
 */
class IsolatedProjectsTest : BasePluginTest() {
    override fun testProjectPath(): String = "test-projects/basic"

    private val allsharedBuildFile get() = File(testProjectDir, "allshared/build.gradle.kts")

    /**
     * Runs Gradle with isolated projects enabled. Also runs the test project's `verifyIsolatedProjects` task, which
     * fails the build unless the feature is actually active.
     */
    private fun runIsolated(args: String): ExecutionResult {
        val result =
            ProcessHelper.runSh(
                "./gradlew verifyIsolatedProjects $args --stacktrace -Dorg.gradle.unsafe.isolated-projects=true",
                workingDir = testProjectDir,
            )
        logExecResult(result)
        return result
    }

    /** Edits the test project, failing loudly if the fixture no longer contains [old]. */
    private fun File.replaceExact(old: String, new: String) {
        val text = readText()
        require(text.contains(old)) { "Expected '$old' in $path" }
        writeText(text.replace(old, new))
    }

    @Test
    fun runKmmBridgePublish() {
        val result = runIsolated("clean kmmBridgePublish -PENABLE_PUBLISHING=true")

        assertEquals(0, result.status)
        assertTrue(File(testProjectDir, "allshared/build/kmmbridge/url").exists())
    }

    @Test
    fun runSpmDevBuild() {
        val result = runIsolated("spmDevBuild")

        assertEquals(0, result.status)
    }

    @Test
    fun runKmmBridgePublishWithMavenArtifacts() {
        allsharedBuildFile.replaceExact(
            "kmmbridge {",
            """
            apply(plugin = "maven-publish")
            extensions.configure<PublishingExtension> {
                repositories.maven {
                    name = "local"
                    url = uri(layout.buildDirectory.dir("repo"))
                }
            }

            kmmbridge {
            """.trimIndent(),
        )
        allsharedBuildFile.replaceExact("testArtifacts()", "mavenPublishArtifacts(repository = \"local\")")

        val result = runIsolated("clean kmmBridgePublish -PENABLE_PUBLISHING=true")

        assertEquals(0, result.status)
        val artifact =
            File(
                testProjectDir,
                "allshared/build/repo/co/touchlab/kmmbridgespmquickstart/allshared-kmmbridge/0.1.8/allshared-kmmbridge-0.1.8.zip",
            )
        assertTrue(artifact.exists(), "Expected published artifact at $artifact")
    }

    /**
     * Dry run (`-m`) so nothing calls GitHub: configures and serializes the task graph for publishing and for
     * `setupDeployKeys` without executing any tasks.
     */
    @Test
    fun configureGitHubPluginTasks() {
        // The root build loads the test plugin, which would shadow the GitHub plugin's top-level extensions.
        File(testProjectDir, "build.gradle.kts").replaceExact("    alias(libs.plugins.kmmbridge) apply false\n", "")
        allsharedBuildFile.replaceExact("import co.touchlab.kmmbridge.test.TestArtifactManager\n", "")
        allsharedBuildFile.replaceExact(
            "    alias(libs.plugins.kmmbridge)\n",
            "    id(\"co.touchlab.kmmbridge.github\") version \"9.9.9\"\n    `maven-publish`\n",
        )
        allsharedBuildFile.replaceExact("testArtifacts()", "gitHubReleaseArtifacts()")
        allsharedBuildFile.appendText("\naddGithubPackagesRepository()\n")

        val result =
            runIsolated(
                "kmmBridgePublish setupDeployKeys -m " +
                    "-PENABLE_PUBLISHING=true " +
                    "-PGITHUB_PUBLISH_TOKEN=fake-token " +
                    "-PGITHUB_REPO=touchlab/fake-repo " +
                    "-PgithubDeploySourceRepo=touchlab/fake-source " +
                    "-PgithubDeployTargetRepo=touchlab/fake-target",
            )

        assertEquals(0, result.status)
        assertTrue(result.output.contains(":allshared:setupDeployKeys SKIPPED"))
        assertTrue(result.output.contains(":allshared:kmmBridgePublish SKIPPED"))

        // -m skips the isolation check. Do a separate check
        assertEquals(0, runIsolated("").status)
    }
}
