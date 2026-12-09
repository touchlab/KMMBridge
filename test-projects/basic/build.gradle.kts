plugins {
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kmmbridge) apply false
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}
