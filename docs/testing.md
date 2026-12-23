# Testing

| When | Run | Opens a game |
|---|---|---|
| Every step | `./gradlew -q build` (includes `:core:test`) | no |
| Gameplay code | also `./gradlew -q :mod:runGameTest` (server, about 15 s) | yes |
| Pack changes, end of a milestone that touches the pack | `./gradlew -q :mod:runPackServer -PwithGeoforge`, then `:mod:runPackClient -PwithGeoforge` | yes |
| End of a step | the step's "done" test in the full pack, with costs, at most 10 minutes | yes |

- **Every task that opens a game refuses to start while another Minecraft is open.** Wait with `pwsh -File tools/wait_for_minecraft.ps1` in the background, then start.
- `runPackServer` makes a new world `run/pack` (Geoforge, seed 12345), lays out every village type, checks two real villages and lets one live for 20 seconds of game time, then stops. `runPackClient` enters a copy of it and stops. Grep the log for `PACK`.
  No `PACK ... ok` line, or `BAD`, means it failed.
- The pack is `../ModCreation/mod/libs/compat` and `perf`, plus Geoforge's jar (build Geoforge first). Never change that folder while a game is open.
- Numbers go in `debug/<undertaking>/profile.md`.

## Known noise in development runs
- Every Compat logs `NoSuchMethodError ... CuttingBoardRecipe.method_8117` and skips its Farmer's Delight recipes. Only here, not in released jars (`ModCreation/MODS.txt`).
