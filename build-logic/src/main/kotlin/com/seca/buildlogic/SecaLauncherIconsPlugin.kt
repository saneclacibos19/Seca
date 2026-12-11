package com.seca.buildlogic

import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * Puts the generated launcher icons and aliases into an app.
 *
 * One line in an app's build file rather than 24 drawables and 48 manifest entries in it.
 */
class SecaLauncherIconsPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        project.plugins.withId("com.android.application") {
            val android = project.extensions.getByType(ApplicationAndroidComponentsExtension::class.java)
            val generate = project.tasks.register("generateSecaLauncherIcons", GenerateLauncherIcons::class.java) {
                resources.set(project.layout.buildDirectory.dir("generated/secaLauncherIcons/res"))
                manifest.set(project.layout.buildDirectory.file("generated/secaLauncherIcons/AndroidManifest.xml"))
            }
            android.onVariants { variant ->
                variant.sources.res?.addGeneratedSourceDirectory(generate, GenerateLauncherIcons::resources)
                variant.sources.manifests.addGeneratedManifestFile(generate, GenerateLauncherIcons::manifest)
            }
        }
    }
}
