import co.touchlab.kmmbridge.test.TestArtifactManager

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kmmbridge)
}

val GROUP: String by project
val LIBRARY_VERSION: String by project
group = GROUP
version = LIBRARY_VERSION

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

kmmbridge {
    testArtifacts()
    spm(swiftToolVersion = "5.8", spmDirectory = "../") {
        iOS { v("14") }
    }
}
