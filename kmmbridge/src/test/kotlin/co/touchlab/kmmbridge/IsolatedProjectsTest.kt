package co.touchlab.kmmbridge

import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class IsolatedProjectsTest : BasePluginTest() {
    override fun testProjectPath(): String = "test-projects/basic"

    /**
     * Confirms that isolated projects is enabled on the test project. All the tests should be running with isolation enabled, if the
     * feature changes or the test-project is accidentally changed, this should catch it
     */
    @Test
    fun checkIsolatedProjectsEnabled() {
        val result = ProcessHelper.runSh(
            "./gradlew verifyIsolatedProjects",
            workingDir = testProjectDir,
        )
        logExecResult(result)

        assertEquals(0, result.status)
    }
}
