package co.touchlab.kmmbridge.github

import co.touchlab.kmmbridge.BaseKMMBridgePlugin
import co.touchlab.kmmbridge.TASK_GROUP_NAME
import co.touchlab.kmmbridge.findStringProperty
import co.touchlab.kmmbridge.github.internal.procRunFailLog
import java.io.File
import java.nio.file.Files
import org.gradle.api.Action
import org.gradle.api.Project
import org.gradle.api.Task

@Suppress("unused")
class KMMBridgeGitHubPlugin : BaseKMMBridgePlugin() {
    override fun apply(project: Project) {
        super.apply(project)
        val githubDeploySourceRepo = project.findStringProperty("githubDeploySourceRepo")
        val githubDeployTargetRepo = project.findStringProperty("githubDeployTargetRepo")
        if (githubDeploySourceRepo != null && githubDeployTargetRepo != null) {
            project.tasks.register("setupDeployKeys") {
                group = TASK_GROUP_NAME
                description =
                    "Helper task to setup GitHub deploy keys. Creates an ssh public/private key pair and adds them to the target and source repos."
                outputs.upToDateWhen { false } // This should always run
                // Resolved at configuration time: the task action must not reference Project (configuration cache)
                val githubDeployKeyPrefix = project.findStringProperty("githubDeployKeyPrefix") ?: "KMMBridge"

                @Suppress("ObjectLiteralToLambda")
                doLast(
                    object : Action<Task> {
                        override fun execute(t: Task) {
                            val keyname = "$githubDeployKeyPrefix Key"

                            val tempDir = Files.createTempDirectory("kmmbridge")
                            println("Generated temp dir: $tempDir")
                            val deployKeyName = "deploykey"
                            val deployKeyPrivateFilePath = File(tempDir.toFile(), deployKeyName)
                            val deployKeyPublicFilePath = File(tempDir.toFile(), "$deployKeyName.pub")

                            try {
                                t.logger.procRunFailLog(
                                    "ssh-keygen",
                                    "-t",
                                    "ed25519",
                                    "-f",
                                    deployKeyPrivateFilePath.toString(),
                                    "-C",
                                    "git@github.com:$githubDeployTargetRepo",
                                    "-P",
                                    "",
                                )

                                t.logger.procRunFailLog(
                                    "gh",
                                    "repo",
                                    "deploy-key",
                                    "add",
                                    deployKeyPublicFilePath.toString(),
                                    "-w",
                                    "-R",
                                    githubDeployTargetRepo,
                                    "-t",
                                    keyname,
                                )

                                try {
                                    t.logger.procRunFailLog(
                                        "gh",
                                        "secret",
                                        "set",
                                        "${githubDeployKeyPrefix}_SSH_KEY",
                                        "-R",
                                        githubDeploySourceRepo,
                                        stdin = deployKeyPrivateFilePath,
                                    )
                                } catch (e: Exception) {
                                    t.logger.error(
                                        "Deploy key was added to $githubDeployTargetRepo, but saving its " +
                                            "private key as a secret in $githubDeploySourceRepo failed. Remove " +
                                            "that deploy key from $githubDeployTargetRepo before " +
                                            "running setupDeployKeys again.",
                                    )
                                    throw e
                                }
                            } finally {
                                deployKeyPrivateFilePath.delete()
                                deployKeyPublicFilePath.delete()
                                Files.deleteIfExists(tempDir)
                            }
                        }
                    },
                )
            }
        }
    }
}
