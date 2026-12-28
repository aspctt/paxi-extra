# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.2.2] - 2026-12-28

### Fixed

- Packs listed above `--user--` no longer end up underneath every mod's own assets, which overrode them ([#1](https://github.com/aspctt/paxi-extra/issues/1))
- Listing `fabric` now moves every mod's assets along with it, the way `mod_resources` already did on NeoForge. Only the empty `fabric` entry moved before, and the assets stayed behind

## [1.2.1] - 2026-09-10

### Changed

- Packs Paxi loads no longer show the reorder arrows on the pack screen. They never did anything there: the load order decides where a Paxi pack sits, so a pack dragged either way just snapped back

## [1.2.0] - 2026-09-10

First release as Paxi Extra, continuing [Paxi Plus](https://modrinth.com/mod/paxiplus) 1.1.2 by Lancet_.

### Added

- NeoForge support
- Minecraft 1.21.1 and 26.1 through 26.1.2 support, on both NeoForge and Fabric

### Changed

- Renamed to Paxi Extra, with the mod ID `paxiextra`
- A mod's built-in pack is moved as it is rather than read again, so no mod needs its own compatibility patch the way Moonlight and Fragmentum did

### Removed

- Minecraft 1.20.1 support
- The backport for loading packs from any folder, which Paxi has done on its own since 1.21
- Hiding the reorder arrows on Paxi packs, back in 1.2.1

[Unreleased]: https://github.com/aspctt/paxi-extra/compare/1.2.2...HEAD
[1.2.2]: https://github.com/aspctt/paxi-extra/compare/1.2.1...1.2.2
[1.2.1]: https://github.com/aspctt/paxi-extra/compare/1.2.0...1.2.1
[1.2.0]: https://github.com/aspctt/paxi-extra/releases/tag/1.2.0
