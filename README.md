# Way2Way (UNOFFICIAL)

An unofficial Fabric port of [Way2WayFabric](https://github.com/lack/way2wayfabric) for Minecraft 1.21.1.

Way2Way syncs discovered waystones into Xaero's Minimap waypoint sets. It supports both [Waystones](https://modrinth.com/mod/waystones) and [Fabric Waystones](https://modrinth.com/mod/fwaystones), including loading both providers together. It also supports [Xaero's Minimap](https://modrinth.com/mod/xaeros-minimap) and its Fair-Play edition.

## Features

- Add discovered waystones to the active Xaero waypoint set.
- Update names and remove waypoints when their waystone is renamed or removed.
- Keep waypoints separated by provider when both waystone mods are installed.
- Sync only waystones in the current dimension and prune stale waypoints from refreshed lists.
- Wait for Xaero's waypoint manager to become ready before applying incoming updates.

## Requirements

- Minecraft 1.21.1, Fabric Loader, Fabric API, Fabric Language Kotlin, and Java 21.
- Xaero's Minimap or Xaero's Minimap (Fair-Play), with their required dependencies.
- Waystones, Fabric Waystones, or both, with their required dependencies.

## Port notes

This port updates the Minecraft/Fabric toolchain, switches to Waystones' 1.21.1 event and waystone APIs, and uses Xaero's current waypoint color API. Waystones list events are aggregated by waystone type so refreshing one type does not remove waypoints from another type.

The mod id is `way2wayfabric_unofficial`, so it can coexist in an instance with the original mod. The original project and its author are not affiliated with this port.

## Verification

An isolated Fabric 1.21.1 single-player client test loaded Xaero's Minimap,
Waystones and Fabric Waystones together. Synthetic waypoint events verified
creation, renaming, full synchronization, stale removal and deletion in the
active waypoint set. Actual discovery events, multiplayer and Fair-Play remain
untested. Fabric Waystones logged missing optional village template warnings
during world generation in this test.

Waypoint changes are queued and applied on the client tick once Xaero's
waypoint manager is ready. Events waiting more than 250 client ticks are discarded
with a warning.

## Build

```powershell
./gradlew.bat assemble
```

## Attribution and license

Ported from [lack/way2wayfabric](https://github.com/lack/way2wayfabric), originally written by Jim Ramsay. Original source and icon attribution are retained under the upstream MIT license in [LICENSE](LICENSE).

Source for this port: [JustHari01/Way2Way-1.21.1-Fabric-Port](https://github.com/JustHari01/Way2Way-1.21.1-Fabric-Port).

AI tools assisted with the compatibility port and documentation. The icon is retained from the MIT-licensed upstream project.
