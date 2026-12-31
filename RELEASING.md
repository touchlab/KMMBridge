# Releasing

## Overview

The `release` workflow (`.github/workflows/release.yml`) does the release. You start it manually. It has two jobs:

1. **Deploy**: Builds, signs, and publishes all modules to Maven Central through the Sonatype Central Portal. For a release version, the deployment is published automatically. You do not have to publish it manually in the portal. A `SNAPSHOT` version goes to the Central Portal snapshot repository.
2. **Release**: Reads `VERSION_NAME` from `gradle.properties`. Then it creates a Git tag and a GitHub release with that name. This job starts only if the Deploy job is successful.

If `VERSION_NAME` contains `SNAPSHOT`, the Release job does not create a tag or a GitHub release.

## Procedure

1. Make sure that `main` contains all the changes for the release.
2. Make sure that the CI builds on `main` are successful.
3. Change `VERSION_NAME` in `gradle.properties` to the new version (for example, `1.2.2`). Do not include a `v` prefix. The tag name will be the same as this value.
4. Merge this change into `main`.
5. In GitHub, go to **Actions** > **release**.
6. Click **Run workflow**.
7. Select the `main` branch. Then click **Run workflow**.
8. Wait for the two jobs to complete. If only the Release job fails, use **Re-run failed jobs**, not **Re-run all jobs**. Deploy has already published the version, and Central rejects a second publish of the same version.

The workflow uses the commit that is at the head of the branch when you start it. The tag points to this commit.

## Verification

1. Make sure that the GitHub release and the tag are on the [Releases page](https://github.com/touchlab/KMMBridge/releases).
2. Look at the generated release notes. Edit them if necessary.
3. Make sure that the new version is on [Maven Central](https://central.sonatype.com/namespace/co.touchlab.kmmbridge). It can take some time before the artifacts are available.

## Update the Quick start templates (always)

Users create new projects from these repositories.

| Repository | Used by |
| --- | --- |
| [KMMBridgeSPMQuickStart](https://github.com/touchlab/KMMBridgeSPMQuickStart) | [SPM Quick Start](https://touchlab.co/kmmbridge/spmquickstart) |
| [KMMBridgeCocoaPodsQuickStart](https://github.com/touchlab/KMMBridgeCocoaPodsQuickStart) | [CocoaPods Quick Start](https://touchlab.co/kmmbridge/cocoapodsquickstart) |

For each repository:

1. In `gradle/libs.versions.toml`, change `kmmBridge` to the new version.
2. If the release changes the plugin IDs, the Gradle DSL, or the Gradle tasks, update the build files and the workflows in `.github/workflows`.
3. Create a test repository from the template. Do the steps in the quick start guide with it. Make sure that the publish workflow is successful.
4. Merge the change into `main`.

You do not have to change the companion app repositories (`KMMBridgeSPMQuickStart-iOS`, `KMMBridgeSPMQuickStart-Android`, and `KMMBridgeCocoaPodsQuickStart-iOS`). These apps use the library that the template publishes. They do not use KMMBridge directly.

## Update Documentation (when behavior changes)

The documentation currently lives in a private repo. Update it: 
- If the release adds or changes a feature, a setting, or a Gradle task, update the relevant pages.
- If the release has a breaking change, add an upgrade page.
