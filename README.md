# <p align=center style="text-align: center;"> <img alt="Banner" src="https://cdn.jsdelivr.net/gh/aspctt/paxi-extra@main/assets/title.png"> </p>

<p align="center" style="text-align: center;">
	<img alt="Available for" src="https://img.shields.io/badge/Available_for-1.21.1_|_26.1-blue">
	<img alt="Requires" src="https://img.shields.io/badge/Requires-Paxi-blueviolet">
	<img alt="License" src="https://img.shields.io/badge/License-LGPL--3.0--only-red">
</p>

<p align="center" style="text-align: center;">
	<img alt="Available for Fabric" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/fabric_vector.svg">
	<img alt="Available for NeoForge" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/neoforge_vector.svg">
	<img alt="Won't support Forge" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/unsupported/forge_vector.svg">
</p>

<p align="center" style="text-align: center;">
	<a alt="Buy Me a Coffee" href="https://buymeacoffee.com/aspctt"><img alt="Buy Me a Coffee" height="40" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/compact/donate/buymeacoffee-singular_vector.svg"></a>
</p>

<p align="center" style="text-align: center;">
	<a alt="Available on GitHub" href="https://github.com/aspctt/paxi-extra"><img alt="Available on GitHub" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/compact-minimal/available/github_vector.svg"></a>
	<a alt="Available on Modrinth" href="https://modrinth.com/mod/paxi-extra"><img alt="Available on Modrinth" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/compact-minimal/available/modrinth_vector.svg"></a>
	<a alt="Available on CurseForge" href="https://www.curseforge.com/minecraft/mc-mods/paxi-extra"><img alt="Available on CurseForge" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/compact-minimal/available/curseforge_vector.svg"></a>
</p>

## Description

Paxi Extra is an addon for [Paxi](https://modrinth.com/mod/paxi) that puts the load order files fully in charge of which packs load and where they sit. It does five things:

- Lets Paxi load and order the built-in resource packs and data packs that mods add, which [Paxi #27](https://github.com/YUNG-GANG/Paxi/issues/27) asks for
- Stops Paxi from loading packs in `config/paxi/resourcepacks` and `config/paxi/datapacks` unless `resourcepack_load_order.json` or `datapack_load_order.json` lists them
- Creates the datapack folder and `datapack_load_order.json` at startup rather than when the first world loads, so a fresh instance has both ready to edit
- Adds a `--user--` entry that marks where the packs you picked yourself go, whether that is above the Paxi ones, under them or somewhere in between
- Removes the reorder arrows from packs Paxi loads, since the load order decides where those sit and a dragged pack just snaps back

Paxi Extra is a port of [Paxi Plus](https://modrinth.com/mod/paxiplus) by Lancet_, renamed to keep the two projects apart.

## How to use

List the packs you want in the order you want them, and nothing else gets force-loaded. A `resourcepack_load_order.json` in `config/paxi/` could look like this:

```json
{
  "loadOrder": [
    "resourcepacks/my_base_pack.zip",
    "mod/somemod",
    "--user--",
    "resourcepacks/my_overrides.zip"
  ]
}
```

Later in the list wins. Anything above `--user--` sits under the packs you picked yourself, while anything below it sits on top of them. Leave `--user--` out and everything stays on top, the way Paxi normally does it.

A built-in pack is listed by its ID, like `mod/somemod` above. You can find it in the mod's source, guess it or install [Resource Pack Overrides](https://modrinth.com/mod/resource-pack-overrides) and hold **D** on the resource pack screen to see the ID of every pack. To put every mod's assets at one spot in the stack, list `mod_resources` on NeoForge or `fabric` on Fabric 1.21.1. Fabric has no such pack on 26.1 and always keeps the mods' assets right above the vanilla ones.

**Listing `fabric` and other built-in packs is optional.** One you leave out of the load order loads the way it always has.

Paxi has loaded packs from anywhere in your instance on its own since 1.21, so Paxi Extra adds nothing there. Your packs can stay in the normal `resourcepacks` folder, where Modrinth recognises them and a modpack that includes them gets credited properly.

## Installation

Put the jar in your `mods` folder along with the dependencies below. The load order files live in `config/paxi/`.

## Dependencies

* Minecraft 1.21.1, or 26.1 through 26.1.2
* NeoForge 21.1.0 or newer on 1.21.1, or 26.1.2.75 or newer on 26.1
* Fabric Loader 0.16.0 or newer, if you play on Fabric instead
* [Paxi](https://modrinth.com/mod/paxi)
* [YUNG's API](https://modrinth.com/mod/yungs-api), which Paxi already requires

Each jar is named `PaxiExtra-<version>+<minecraft version>-<loader>.jar`, so the name tells you which Minecraft version and loader it is for.

## Releasing

`./gradlew publishMods` uploads every target with its sources jar to Modrinth and CurseForge, and creates one GitHub release for the version with the main jars attached, using [mod-publish-plugin](https://modmuss50.github.io/mod-publish-plugin/). Each platform gets the targets one at a time, oldest Minecraft version first and NeoForge before Fabric within a version. The notes come from the version's section of `CHANGELOG.md`, and each jar is listed on the portals for the Minecraft versions in its target's `release_minecraft_versions`.

Releases normally go out through the Release workflow in the Actions tab. To release 1.2.2, set `mod_version=1.2.2` in `gradle.properties`, add a `## [1.2.2]` section to `CHANGELOG.md` and commit, then tag that commit `1.2.2` and push the tag. The workflow refuses to run unless the tag exists and marks the commit it is building. Start it with Run workflow, and tick the dry run box first if you want to see what would be uploaded without sending anything.

The workflow reads `MODRINTH_TOKEN` and `CURSEFORGE_TOKEN` from the repository's Actions secrets and uses its own token for GitHub. The Modrinth one is a personal access token that can create, read and write versions, and the CurseForge one is an API token.

To publish from your own machine instead, set those two tokens and a `GITHUB_TOKEN` that can write the repository's contents as environment variables, then run `./gradlew publishMods`. With any of the three missing, the run is a dry run that uploads nothing and writes what it would have sent under each project's `build/publishMods`.

## Licensing

Paxi Extra is licensed under the **GNU Lesser General Public License v3.0**, like the mod it is ported from. The full terms are in [LICENSE](./LICENSE).

## Credits

### Core

* Lancet_, who made the original mod
* Fyoncle, who contributed to the original
* aspctt, who made this port

### Built on

* [Paxi](https://github.com/YUNG-GANG/Paxi) by YUNGNICKYOUNG, under LGPL-3.0
* [NeoForge](https://neoforged.net/) and [Fabric](https://fabricmc.net/), the two mod loaders
* [Stonecutter](https://github.com/kikugie/stonecutter), which builds every loader and Minecraft version from one source
