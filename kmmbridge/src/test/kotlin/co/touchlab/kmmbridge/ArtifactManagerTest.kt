package co.touchlab.kmmbridge

import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test

class ArtifactManagerTest : BasePluginTest() {
    override fun testProjectPath(): String = "test-projects/basic"

    @Test
    fun runKmmBridgePublishNoPublishingEnabled() {
        val result =
            ProcessHelper.runSh(
                "./gradlew kmmBridgePublish " +
                    "--stacktrace",
                workingDir = testProjectDir,
            )
        logExecResult(result)
        assertEquals(1, result.status)
        // Without publishing enabled the task isn't registered. Check the reason so other failures don't pass.
        assertTrue(
            (result.output + result.error).contains("Task 'kmmBridgePublish' not found"),
            "Expected kmmBridgePublish to be missing",
        )
    }

    @Test
    fun runKmmBridgePublish() {
        val urlFile = File(testProjectDir, "allshared/build/kmmbridge/url")
        if (urlFile.exists()) urlFile.delete()

        val result =
            ProcessHelper.runSh(
                "./gradlew clean kmmBridgePublish " +
                    "-PENABLE_PUBLISHING=true " +
                    "--stacktrace",
                workingDir = testProjectDir,
            )
        logExecResult(result)

        assertEquals(0, result.status)
        assertTrue(urlFile.exists())
        assertEquals("test://0.1.8", urlFile.readText())
    }

    @Test
    fun runKmmBridgePublishWithMavenArtifacts() {
        val result =
            ProcessHelper.runSh(
                "./gradlew clean kmmBridgePublish " +
                    "-PENABLE_PUBLISHING=true " +
                    "-PARTIFACT_MANAGER=maven " +
                    "--stacktrace",
                workingDir = testProjectDir,
            )
        logExecResult(result)

        assertEquals(0, result.status)
        val artifact =
            File(
                testProjectDir,
                "allshared/build/repo/co/touchlab/kmmbridgespmquickstart/allshared-kmmbridge/0.1.8/allshared-kmmbridge-0.1.8.zip",
            )
        assertTrue(artifact.exists(), "Expected published artifact at $artifact")
    }
}
