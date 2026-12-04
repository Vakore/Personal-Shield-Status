# Shield Visuals (Fabric, Minecraft 26.3, client-only)

First-person shield tweaks. Purely visual: nothing is sent to the server, safe for vanilla/any server.

1. **Disabled shield** – while your shield is on cooldown (e.g. hit by an axe) it sinks out of view, and rises back when the cooldown ends (vanilla equip-animation speed).
2. **Blocking stages** (outward = to the right for a right-hand shield, mirrored for the left hand).
   **Status Visual: Mode A** (default; `simpleStages: true` in the config file):
   - **Wind-up** – block delay (5 ticks for a shield) not up yet: the normal *not-blocking* pose, turned ~20° outward.
   - **Pending** – client delay is up, server hasn't confirmed yet: the vanilla blocking pose, turned ~10° outward.
   - **Confirmed** – vanilla blocking pose.

   **Status Visual: Mode B** (`simpleStages: false`): wind-up = blocking pose turned 50° outward and shifted outward,
   pending = blocking pose turned 30° outward.

   In both modes, stages 1 and 2 each have turn, pitch, roll and out/up/back shift settings. Stage 3 is always vanilla.

   Stage changes snap instantly, like vanilla's raise/lower.

"Server confirmed" = the server's using-item flag for this use has arrived **and** the block delay has also passed since then,
i.e. the earliest moment the client can know the server's block is active. Set `waitForServerBlockDelay` to `false`
to treat the echo itself as confirmation.

## Install
Requires Fabric Loader ≥ 0.20.1 and Java 25. No Fabric API needed (Mod Menu is optional; it needs Fabric API itself). Drop `shield-visuals-1.0.0.jar` into `mods/`.

## Settings
With [Mod Menu](https://modrinth.com/mod/modmenu) installed: **Mods → Shield Visuals → config button** (title screen or pause menu).
Changes apply live and are saved when you close the screen; "Reset to Defaults" restores everything.

Without Mod Menu, edit `config/shieldvisuals.json` (created on first launch, read at startup):
angles in degrees, offsets in first-person arm units.

## Build
```
./gradlew build
```
