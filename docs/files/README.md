# Per-file docs

What each major file does. **Update the matching entry whenever you change the code.** Files over ~200 lines, or with behaviour that isn't obvious, get their own doc
here; the rest get one line. `CODEMAP.md` is the generated outline with line numbers.

| File | Job |
|---|---|
| `core/` | rules and numbers, plain Java. `PlainJavaTest` fails if a game class is used there |
| `mod/Commonwealth` | entry point, mod id, log |
| `mod/build.gradle` | runs and pack; the guard that refuses to start a game while another is open; keeps the game tests out of `build` |
| `gametest/StartGameTest` | the mod loads without the pack |
| `gametest/PackServer`, `PackClient` | does the pack start with the mod: `docs/testing.md` |
| `tools/wait_for_minecraft.ps1` | waits until no Minecraft has been open for a minute |
| `tools/codemap.py` | refreshes `CODEMAP.md` |

## Gotchas
- Fabric's test setup hangs the game tests on `test`, so `build` started a game. `mod/build.gradle` takes that link out again; check with `./gradlew build --dry-run` after
  updating Loom.
