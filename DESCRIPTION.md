# <p align="center" style="text-align: center;"><img alt="Banner" src="https://cdn.jsdelivr.net/gh/aspctt/paxi-extra@main/assets/title.png"></p>

<p align="center" style="text-align: center;"><img alt="Available for" src="https://img.shields.io/badge/Available_for-1.21.1_|_26.1-blue"> <img alt="Requires" src="https://img.shields.io/badge/Requires-Paxi-blueviolet"> <img alt="License" src="https://img.shields.io/badge/License-LGPL--3.0--only-red"></p>

<p align="center" style="text-align: center;"><img alt="Available for Fabric" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/fabric_vector.svg"> <img alt="Available for NeoForge" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/neoforge_vector.svg"> <img alt="Won't support Forge" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/unsupported/forge_vector.svg"></p>

<p align="center" style="text-align: center;"><a href="https://buymeacoffee.com/aspctt"><img alt="Buy Me a Coffee" height="40" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/compact/donate/buymeacoffee-singular_vector.svg"></a></p>

<p align="center" style="text-align: center;"><a href="https://github.com/aspctt/paxi-extra"><img alt="Available on GitHub" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/compact-minimal/available/github_vector.svg"></a> <a href="https://modrinth.com/mod/paxi-extra"><img alt="Available on Modrinth" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/compact-minimal/available/modrinth_vector.svg"></a> <a href="https://www.curseforge.com/minecraft/mc-mods/paxi-extra"><img alt="Available on CurseForge" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/compact-minimal/available/curseforge_vector.svg"></a></p>

Paxi Extra is an addon for [Paxi](https://modrinth.com/mod/paxi) that puts the load order files fully in charge of which packs load and where they sit. It does five things:

- Lets Paxi load and order the built-in resource packs and data packs that mods add, which [Paxi #27](https://github.com/YUNG-GANG/Paxi/issues/27) asks for
- Stops Paxi from loading packs in `config/paxi/resourcepacks` and `config/paxi/datapacks` unless `resourcepack_load_order.json` or `datapack_load_order.json` lists them
- Creates the datapack folder and `datapack_load_order.json` at startup rather than when the first world loads, so a fresh instance has both ready to edit
- Adds a `--user--` entry that marks where the packs you picked yourself go, whether that is above the Paxi ones, under them or somewhere in between
- Removes the reorder arrows from packs Paxi loads, since the load order decides where those sit and a dragged pack just snaps back

#

### <p align="center" style="text-align: center;">How to use</p>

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

### Requirements

Paxi Extra runs on Minecraft 1.21.1 and 26.1 through 26.1.2, with NeoForge or Fabric. It needs [Paxi](https://modrinth.com/mod/paxi) and [YUNG's API](https://modrinth.com/mod/yungs-api), which Paxi needs anyway. Each jar name ends in `-neoforge` or `-fabric`, so pick the one for your loader.

### License

Paxi Extra is licensed under the GNU Lesser General Public License v3.0, like the mod it is ported from. The full terms are in [LICENSE](https://github.com/aspctt/paxi-extra/blob/main/LICENSE).

### Credits

Paxi Extra is a port of [Paxi Plus](https://modrinth.com/mod/paxiplus) by Lancet_, which Fyoncle also contributed to. It was renamed to keep the two projects apart. Paxi itself is by YUNGNICKYOUNG.
