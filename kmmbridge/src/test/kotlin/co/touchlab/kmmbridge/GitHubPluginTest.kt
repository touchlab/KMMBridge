package co.touchlab.kmmbridge

import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test

class GitHubPluginTest : BasePluginTest() {
    override fun testProjectPath(): String = "test-projects/basic"

    /**
     * Dry run (`-m`) so nothing calls GitHub: configures and serializes the task graph for publishing and for
     * `setupDeployKeys` without executing any tasks.
     */
    @Test
    fun configureGitHubPluginTasks() {
        val result =
            ProcessHelper.runSh(
                "./gradlew kmmBridgePublish setupDeployKeys -m --stacktrace " +
                    "-PARTIFACT_MANAGER=github " +
                    "-PENABLE_PUBLISHING=true " +
                    "-PGITHUB_PUBLISH_TOKEN=fake-token " +
                    "-PGITHUB_REPO=touchlab/fake-repo " +
                    "-PgithubDeploySourceRepo=touchlab/fake-source " +
                    "-PgithubDeployTargetRepo=touchlab/fake-target",
                workingDir = testProjectDir,
            )
        logExecResult(result)

        assertEquals(0, result.status)
        assertTrue(result.output.contains(":allshared:setupDeployKeys SKIPPED"))
        assertTrue(result.output.contains(":allshared:kmmBridgePublish SKIPPED"))
    }
}
