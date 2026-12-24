# Per-file docs

What each major file does. **Update the matching entry whenever you change the code.** Files over ~200 lines, or with behaviour that isn't obvious, get their own doc
here; the rest get one line. `CODEMAP.md` is the generated outline with line numbers.

| File | Job |
|---|---|
| `core/` | rules and numbers, plain Java. `PlainJavaTest` fails if a game class is used there |
| `mod/Commonwealth` | entry point, mod id, log |
| `core/Area` | the land of a village, any height: `Circle` (built, 48 to 96 blocks) or `Outline` (generated, box + 16, grows up to 48) |
| `mod/village/Villages`, `Village`, `Resident` | the villages of a dimension, saved in `data/commonwealth_villages.dat`: `village.md` |
| `core/VillageClock`, `mod/village/VillageTicker` | a village's own time and its turn once a second: `village.md` |
| `mod/Cost` | what the mod costs per server tick; the pack test prints it |
| `core/FieldShape`, `core/PenShape`, `core/Cell` | which plots make a field, which vines a vineyard, what a pen is; how pieces keep their number |
| `mod/land/Land`, `LandWork`, `LandBlocks`, `Piece` | a village's fields, pens and vineyards: `land.md` |
| `data/.../tags/block/farmland.json`, `vines.json`, `pen_ground.json` | which blocks are plots, vines and a pen's floor |
| `mod/village/GeneratedVillages` | finds generated villages and the containers that came with them: `village.md` |
| `data/.../tags/worldgen/structure/village.json` | which structures are villages; entries of missing mods are skipped |
| `mod/mixin/ServerLevelMixin` | block changes go to `LandWork.changed` |
| `mod/mixin/BlockItemMixin`, `ChunkMapInvoker` | a container somebody places is theirs; look at a chunk without loading it |
| `mod/mixin/VillagerMixin` | once a second, each villager's bed and job go to `Villages.update` |
| `mod/command/CommonwealthCommand` | `/commonwealth`, `/commonwealth advance <days>`, `/commonwealth speed <times>`, for operators |
| `mod/build.gradle` | runs and pack; the guard that refuses to start a game while another is open; time limits for the test games; keeps the game tests out of `build` |
| `gametest/StartGameTest` | the mod loads without the pack |
| `gametest/PackServer`, `PackClient` | does the pack start with the mod: `docs/testing.md` |
| `gametest/PackStep1` | part of both: a village built by hand is counted exactly, costs, and the same again after a restart |
| `gametest/TestPlayers` | real server players on a fake connection |
| `gametest/PackVillages` | part of `PackServer`: every listed village type, two real villages, one living village |
| `tools/wait_for_minecraft.ps1` | waits until no Minecraft has been open for a minute |
| `tools/codemap.py` | refreshes `CODEMAP.md` |

## Gotchas
- Fabric's test setup hangs the game tests on `test`, so `build` started a game. `mod/build.gradle` takes that link out again; check with `./gradlew build --dry-run` after
  updating Loom.
