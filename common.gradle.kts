// Everything both loaders' build scripts need. Applied from each of them rather than being a plugin of its
// own, so the properties it reads resolve against the target being built.

fun prop(name: String): String = project.property(name) as String

fun extraBuildMetadata(): String {
    val buildNumber = System.getenv("GITHUB_RUN_NUMBER") ?: return ""
    return ".build.$buildNumber"
}

// Everything after the "+" is semver build metadata, so it is ignored when versions are compared while
// still naming the jar and showing up in the mods list. That is what makes one build tellable from
// another on sight: PaxiExtra-1.2.0+1.21.1-neoforge.jar.
version = "${prop("mod_version")}+${prop("minecraft_version")}-${prop("mod_loader")}" + extraBuildMetadata()
group = prop("mod_group_id")

// An applied script gets no typed accessors from the applying script's plugins block, so the extensions
// are reached by type rather than by name.
configure<BasePluginExtension> {
    archivesName = prop("mod_archives_name")
}

repositories {
    mavenCentral()
    // Paxi and YUNG's API, which are published per loader and per Minecraft version.
    maven("https://api.modrinth.com/maven") {
        content { includeGroup("maven.modrinth") }
    }
}

// Listed here rather than in the template because a nested mixin is named with a "$", which the template
// engine would read as the start of a placeholder.
val mixins = listOfNotNull(
    "PackMixin",
    "PackMixin\$PackPositionMixin",
    "PackRepositoryMixin",
    "PaxiRepositorySourceMixin",
    "accessor.FolderRepositorySourceAccessor",
    "accessor.PackAccessor",
    // Fixes up Fabric API's own pack sorting, so the NeoForge build leaves its package out
    "fabric.FabricPackRepositoryMixin".takeIf { prop("mod_loader") == "fabric" },
).joinToString(",\n    ") { "\"" + it + "\"" }

// PackSelectionModel is the pack screen, so this one is client only and belongs in its own
// section of the config, where a dedicated server will not try to load it.
val clientMixins = listOf(
    "PackSelectionModelEntryBaseMixin",
).joinToString(",\n    ") { "\"" + it + "\"" }

// Expand the declared properties into the mod metadata templates. Each loader's script contributes the
// keys only its own metadata file uses.
val commonMetadataProperties: Map<String, String> = mapOf(
    "minecraft_version" to prop("minecraft_version"),
    "minecraft_version_range" to prop("minecraft_version_range"),
    "loader_version_range" to prop("loader_version_range"),
    "paxi_version_range" to prop("paxi_version_range"),
    "yungsapi_version_range" to prop("yungsapi_version_range"),
    "mod_id" to prop("mod_id"),
    "mod_name" to prop("mod_name"),
    "mod_license" to prop("mod_license"),
    "mod_version" to project.version.toString(),
    "mod_authors" to prop("mod_authors"),
    // fabric.mod.json wants a JSON array rather than the one comma-separated string the toml takes.
    "mod_authors_json" to prop("mod_authors").split(",").joinToString(", ") { "\"" + it.trim() + "\"" },
    "mod_description" to prop("mod_description"),
    "mixins" to mixins,
    "client_mixins" to clientMixins,
)
extra["commonMetadataProperties"] = commonMetadataProperties

tasks.named<Jar>("jar") {
    // Read up front, so the rename lambda captures a string rather than this script, which the
    // configuration cache cannot serialise.
    val licenseSuffix = "_" + prop("mod_archives_name")
    from(rootProject.file("LICENSE")) {
        rename { it + licenseSuffix }
    }
}

configure<JavaPluginExtension> {
    withSourcesJar()
}

configure<PublishingExtension> {
    publications {
        register<MavenPublication>("mavenJava") {
            artifactId = prop("mod_archives_name")
            from(components["java"])
        }
    }
    repositories {
        maven {
            url = rootProject.file("repo").toURI()
        }
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

configure<org.gradle.plugins.ide.idea.model.IdeaModel> {
    module {
        isDownloadSources = true
        isDownloadJavadoc = true
    }
}

// Releasing: this target's uploads. The root project holds the shared settings, the changelog and the
// GitHub release these jars are attached to, all in stonecutter.gradle.kts.

// The Minecraft versions this jar is listed for on Modrinth and CurseForge. Spelled out rather than taken
// from minecraft_version_range, which is written for the loader's metadata and neither portal can read.
val releaseMinecraftVersions = prop("release_minecraft_versions").split(",").map { it.trim() }

// "26.1-26.1.2" for a jar covering several versions, which is how the earlier Modrinth versions were named
val releaseMinecraftLabel = if (releaseMinecraftVersions.size == 1) {
    releaseMinecraftVersions.single()
} else {
    "${releaseMinecraftVersions.first()}-${releaseMinecraftVersions.last()}"
}

// The loader as the release titles spell it, such as "Paxi Extra 1.2.1 for NeoForge 1.21.1"
val releaseLoaderName = when (val loader = prop("mod_loader")) {
    "neoforge" -> "NeoForge"
    "fabric" -> "Fabric"
    else -> error("There is no release title spelling for the $loader loader.")
}

// The jars players download. Loom's remapping plugin, which the 1.21.1 Fabric target builds with, makes
// those in remapJar and remapSourcesJar; its jar and sourcesJar keep the development names, which only
// load in a development run.
val isRemapped = plugins.hasPlugin("net.fabricmc.fabric-loom-remap")
val releaseJar = tasks.named<AbstractArchiveTask>(if (isRemapped) "remapJar" else "jar")
val releaseSourcesJar = tasks.named<AbstractArchiveTask>(if (isRemapped) "remapSourcesJar" else "sourcesJar")

val rootPublishMods = rootProject.the<me.modmuss50.mpp.ModPublishExtension>()

configure<me.modmuss50.mpp.ModPublishExtension> {
    // The portals show no release title above the notes, so they get the version as a heading
    val portalHeading = "## ${prop("mod_version")}"
    file = releaseJar.flatMap { it.archiveFile }
    changelog = rootPublishMods.changelog.map { "$portalHeading\n\n$it" }
    type = STABLE
    // Such as "1.2.1+1.21.1-neoforge", the same as the jar, which is how the earlier versions were numbered
    version = project.version.toString()
    modLoaders.add(prop("mod_loader"))
    dryRun = rootPublishMods.dryRun

    // One project for both loaders, so the dependencies are the same for every target
    modrinth {
        accessToken = providers.environmentVariable("MODRINTH_TOKEN")
        projectId = "r4xphMN8"
        displayName = "${prop("mod_name")} ${prop("mod_version")} for $releaseLoaderName $releaseMinecraftLabel"
        minecraftVersions.addAll(releaseMinecraftVersions)
        additionalFile(releaseSourcesJar) {
            type = SOURCES_JAR
        }
        requires("paxi", "yungs-api")
    }

    curseforge {
        accessToken = providers.environmentVariable("CURSEFORGE_TOKEN")
        projectId = "1688915"
        // Titled with the same version number as on Modrinth, such as "1.2.1+1.21.1-neoforge"
        displayName = project.version.toString()
        minecraftVersions.addAll(releaseMinecraftVersions)
        client = true
        server = true
        changelogType = "markdown"
        // CurseForge splits Paxi and YUNG's API into a project per loader, and per Minecraft line on
        // NeoForge, so each target names its own in release_curseforge_dependencies
        requires(*prop("release_curseforge_dependencies").split(",").map { it.trim() }.toTypedArray())
        // CurseForge files an additional file under the main one it was uploaded with
        additionalFile(releaseSourcesJar) {
            name = "${project.version}-sources"
        }
    }

    // Only the main jar goes on GitHub, as with the earlier releases. The root project orders these
    // uploads, and the portal ones, from the oldest Minecraft version to the newest.
    val githubPlatform = github {
        accessToken = providers.environmentVariable("GITHUB_TOKEN")
    }

    // parent() attaches this jar to the root project's release. It creates the root's GitHub task on the
    // spot, and that task fixes its dry run flag as it is created, which reads all three tokens. Called while
    // configuring, it made the tokens inputs of every build's configuration cache, so it waits until this
    // target's own GitHub task is created, which only a build that publishes does.
    tasks.named("publishGithub") {
        githubPlatform.get().parent(rootProject.tasks.named("publishGithub"))
    }
}
