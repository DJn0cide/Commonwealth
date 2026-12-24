# Testing

| When | Run | Opens a game |
|---|---|---|
| Every step | `./gradlew -q build` (includes `:core:test`) | no |
| Gameplay code | also `./gradlew -q :mod:runGameTest` (server, about 15 s) | yes |
| Pack changes, end of a milestone that touches the pack | `./gradlew -q :mod:runPackServer -PwithGeoforge`, then `:mod:runPackClient -PwithGeoforge` | yes |
| End of a step | the step's "done" test in the full pack, with costs, at most 10 minutes | yes |

- **Every task that opens a game refuses to start while another Minecraft is open.** Wait with `pwsh -File tools/wait_for_minecraft.ps1` in the background, then start.
- `runPackServer` makes a new world `run/pack` (Geoforge, seed 12345), lays out every village type, checks three real villages and one it builds, runs 85 seconds of game time, prints the costs and stops. `-Pcpus=4` runs it on 2 cores, like the final server. `runPackClient` enters a copy of that world, checks that the built village is the same after the restart, and stops. Grep the log for `PACK`.
  No `PACK ... ok` line, or `BAD`, means it failed.
- **Test games have a time limit** (`mod/build.gradle`: 10 or 15 minutes; the client gives up after 5). On 2026-12-24 a client waited for a click for almost 5 hours and held up another project. The game asks a question before opening a Geoforge world made by a server; `PackClient` answers it. The client logs every screen it shows: `PACK client screen`.
- The pack is `../ModCreation/mod/libs/compat` and `perf`, plus Geoforge's jar (build Geoforge first). Never change that folder while a game is open.
- Numbers go in `debug/<undertaking>/profile.md`.

## Known noise in development runs
- Every Compat logs `NoSuchMethodError ... CuttingBoardRecipe.method_8117` and skips its Farmer's Delight recipes. Only here, not in released jars (`ModCreation/MODS.txt`).
