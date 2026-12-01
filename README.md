# Shield Visuals (Fabric, Minecraft 26.3, client-only)

First-person shield tweaks. Purely visual: nothing is sent to the server, safe for vanilla.

1. **Disabled shield** – while your shield is on cooldown (e.g. hit by an axe) it sinks out of view, and rises back when the cooldown ends (vanilla equip-animation speed).
2. **Blocking stages** (described for a right-hand shield, mirrored for the left hand):
   - **Wind-up** – block delay (5 ticks for a shield) not up yet: shield turned to the right and shifted further right.
   - **Pending** – client delay is up, server hasn't confirmed yet: vanilla blocking position, turned slightly right.
   - **Confirmed** – vanilla blocking pose.

   Stage changes snap instantly, like vanilla's raise/lower.

"Server confirmed" = the server's using-item flag for this use has arrived **and** the block delay has also passed since then,
i.e. the earliest moment the client can know the server's block is active. Set `waitForServerBlockDelay` to `false`
to treat the echo itself as confirmation.

## Install
Requires Fabric Loader ≥ 0.20.1 and Java 25. No Fabric API needed. Drop `build/libs/shield-visuals-1.0.0.jar` into `mods/`.

## Config
`config/shieldvisuals.json` (created on first launch, read at startup): angles in degrees, offsets in first-person arm units.

## Build
```
./gradlew build
```
