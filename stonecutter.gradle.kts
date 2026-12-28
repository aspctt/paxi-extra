import me.modmuss50.mpp.PublishModTask

plugins {
    id("dev.kikugie.stonecutter")
    // No version: settings.gradle.kts declares it, for the reason given there
    id("me.modmuss50.mod-publish-plugin")
}

stonecutter active "1.21.1-neoforge"

// Runs the targets' builds one at a time, in version order, rather than side by side. Not needed for
// correctness: each target preprocesses the shared source into its own build directory and never writes
// back to it, so this only keeps a full build's output grouped per target.
stonecutter tasks {
    order("build", versionComparator)
}

// A named entry point for CI and release runs. A plain ./gradlew build from the root builds every target
// too, since it runs build in each of them.
tasks.register("buildAll") {
    group = "project"
    description = "Builds every Stonecutter target."
    dependsOn(stonecutter.tasks.named("build"))
}

stonecutter parameters {
    // Available to source files as `//$ minecraft` swaps and in `//? if` conditions.
    swaps["minecraft"] = "\"${node.metadata.version}\";"

    // Which loader this target builds for, so the handful of places the two genuinely differ can say so
    // inline. Everything else compiles for both unchanged, apart from what sits in a package named after
    // its loader, which the other loader's build script leaves out.
    val fabric = node.metadata.project.endsWith("-fabric")
    constants.put("fabric", fabric)
    constants.put("neoforge", !fabric)

    // Renames belong here, and anything that changes arity, arguments or semantics belongs in an inline
    // `//? if` where it is visible. Every Minecraft and Paxi class this mod touches has the same shape on
    // both Minecraft versions, so the only one is Fabric API's, which renamed its pack sorting helper.
    replacements.string(node.metadata.parsed >= "26.1") {
        replace(
            "net.fabricmc.fabric.impl.resource.loader.ModResourcePackUtil",
            "net.fabricmc.fabric.impl.resource.pack.ModPackResourcesUtil",
        )
    }
}

// Releasing. `./gradlew publishMods` puts every target on Modrinth and CurseForge and attaches each jar to
// one GitHub release for the version. The per-target half lives in common.gradle.kts.

val releaseVersion: String = providers.gradleProperty("mod_version").get()

// Uploads only happen with all three tokens set. Missing any one makes the whole run a dry run, which
// writes what would have been sent under each project's build/publishMods and contacts nothing, so a
// forgotten token can never leave a release up on some platforms and not others.
// A provider rather than a value, so only a build that publishes ever reads the tokens. That holds only
// while nothing creates a publish task during configuration, since each one evaluates this as it is
// created: see parent() in common.gradle.kts.
val releaseTokens = listOf("MODRINTH_TOKEN", "CURSEFORGE_TOKEN", "GITHUB_TOKEN")
val isReleaseDryRun: Provider<Boolean> = releaseTokens
    .map { name -> providers.environmentVariable(name).map { it.isBlank() }.orElse(true) }
    .reduce { isMissing, isOtherMissing -> isMissing.zip(isOtherMissing) { first, second -> first || second } }

// The configuration cache would store the tokens the publish tasks read, encrypted, under .gradle in this
// folder. A build that publishes skips the cache instead, so the tokens are never written to disk.
allprojects {
    tasks.withType<PublishModTask>().configureEach {
        notCompatibleWithConfigurationCache("Keeps the publishing tokens out of the configuration cache.")
    }
}

// A link reference at the foot of CHANGELOG.md, such as "[1.2.1]: https://...", which ends the last section
val changelogLinkReference = Regex("""^\[[^\]]+]: .*""")

/**
 * One version's notes from CHANGELOG.md: everything under its "## [x.y.z]" heading, up to the next
 * heading or the link references. Called when a publish task runs rather than while configuring, so a
 * version without a section yet stops only a release, never a build.
 */
fun changelogSection(version: String): String {
    val lines = file("CHANGELOG.md").readLines()
    val start = lines.indexOfFirst { it.startsWith("## [$version]") }
    check(start >= 0) { "CHANGELOG.md has no section for $version, so there is nothing to publish as its changelog." }

    return lines.drop(start + 1)
        .takeWhile { !it.startsWith("## ") && !changelogLinkReference.matches(it) }
        .joinToString("\n")
        .trim()
}

publishMods {
    // GitHub's release notes, without the version heading its title already shows. The targets build the
    // portal changelogs from this, so CHANGELOG.md is the only place the notes are written.
    changelog = providers.provider { changelogSection(releaseVersion) }
    type = STABLE
    version = releaseVersion
    displayName = releaseVersion
    dryRun = isReleaseDryRun

    // The release itself, created empty. Each target then uploads its jar into it through parent().
    github {
        accessToken = providers.environmentVariable("GITHUB_TOKEN")
        repository = "aspctt/paxi-extra"
        // Only used when the tag does not exist yet, in which case GitHub creates it at the tip of main.
        // Push the tag first so it marks the commit the jars were built from.
        commitish = "main"
        tagName = releaseVersion
        allowEmptyFiles = true
    }
}

// On each platform the targets upload one at a time, in the order settings.gradle.kts declares them:
// oldest Minecraft version first, NeoForge before Fabric within a version. The GitHub release lists its
// jars in that order and the newest version ends up on top of each portal's file list. Left alone,
// parallel execution uploads them in whatever order the workers finish. The platforms still run alongside
// each other. Wired once every target has been evaluated, since each one creates its own tasks.
gradle.projectsEvaluated {
    for (taskName in listOf("publishGithub", "publishModrinth", "publishCurseforge")) {
        val uploads = stonecutter.versions.map { project(":${it.project}").tasks.named(taskName) }
        uploads.zipWithNext { earlier, later ->
            later.configure { mustRunAfter(earlier) }
        }
    }
}
