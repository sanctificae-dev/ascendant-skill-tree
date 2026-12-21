# Ascendant Skill Tree (Minecraft 1.21.1, NeoForge)

## Build
Install JDK 21, then run `./gradlew build` (Windows: `gradlew.bat build`).
The jar appears in `build/libs/`. Put it in the `mods` folder of both client and server.
`./gradlew runClient` starts a test game.

## Play
- Press **K** to open the tree. Any vanilla XP you gain also counts as skill XP.
- 1 point per level. 10 skills x 25 ranks = 250 levels fills the tree.
- A branch opens when the skill above it reaches rank 10. Shift-click buys as many ranks as possible.
- **Ascend** resets level and upgrades. You gain +2 hearts, +25% skill potency,
  evolved skills and a perk. Hover the tier name to see all eight perks.

## Testing (needs cheats/op)
`/ascendtree addlevels 250`, `/ascendtree setascension 8`, `/ascendtree reset`

Config: `ascendtree-server.toml` (`xpMultiplier`).
