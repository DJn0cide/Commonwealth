# Step 1: the village

Status: **approved by the user 2026-12-23**. **Finished 2026-12-24**, not merged yet. Roadmap: `../ROADMAP.md`. Spec: §2, §3, §11 (debug), §13.

**Goal:** the game knows what a village is. Stand anywhere, type `/commonwealth`, and it tells you which village you are in, who lives there, and what land and beds it has. The same for
a generated village and for one you built.

**Not in this step:** hunger, stock, claiming land, reputation, generating anything. No villager behaves differently at the end of it.

**Setup** *(call)*: same as Equilibrium (Minecraft 1.21.1, Fabric, Java 21, Mojang names, JUnit, Fabric GameTest). Package `com.commonwealth`. `core/` has no Minecraft class.

## Rules for every milestone
- Test first. Each milestone is one or more commits on branch `village`, with its docs. The user is asked before merging.
- No chunk is ever loaded for a village. Scans stay under 1 ms per tick. Saved data has a version, and broken entries are skipped.
- The spec's numbers used here: generated area = structure + 16 blocks; player-built = 48 blocks, up to 96; clock range 128 blocks; field up to 128 plots; pen up to 256 blocks of floor;
  daily repair check.

## Milestones

### 1.1 The project stands (done 2026-12-23)
- **Builds:** repo, `core/` and `mod/`, test setups, code map tool, docs index, licences file. An empty mod.
- **Proved by:** build and tests pass; server and client start with the full pack and the empty mod.
- **Result:** game test passes; pack server ok with 212 mods in a new Geoforge world (about 70 s), pack client ok with 231 mods inside a world (under 3 minutes). Added on the way: every
  task that opens a game refuses while another Minecraft is open.

### 1.2 Early checks (done 2026-12-23; throwaway code, answers in `DECISIONS.md`)
The four ideas V1 depends on most. Each gets a small trial and a yes, a no, or another way:

| Question | Matters for | If it fails |
|---|---|---|
| Can a piece be added to a village once its layout is decided, stand on Geoforge's ground, and show in distant terrain? | step 5 | place fields when the village's chunks first load; **the user decides**, since they asked for generation |
| Can a villager be sent to buy something, with Friends&Foes, Lithium and ServerCore installed, and still go back to its normal day? | step 2 | our own walk task outside vanilla's day plan |
| Can a trade be refused, repriced or marked empty for all pack professions through one place? | steps 2, 4, V2 | list the exceptions and handle them by data |
| Can we tell which containers came with the village when its chunks first appear? | step 4 | use the village pieces' own block lists |

- **Proved by:** an answer with evidence for each. A "no" that changes the spec goes to the user before 1.3.
- **Result:** four times yes, in the full pack; nothing in the spec changes. Evidence in `DECISIONS.md`, trial code on branch `early-checks` (never merged).

### 1.3 A village exists (done 2026-12-23)
- **Builds:** the village object: centre, area, beds, residents, jobs. It starts when a villager claims a bed or job block outside any village; a bell becomes the centre; land between two
  villages belongs to the nearest centre. Saved with the world. First version of `/commonwealth`.
- **Parts:** `core/Area` (inside or not, growth, which of two villages), `village/Village`, `village/Villages` (one per world: find by position, create, save), a hook where vanilla hands
  out and frees beds and job blocks.
- **Proved by:** unit tests for the area rules (edge at 48, growth stops at 96, nearest centre wins). Game tests: two beds and two villagers make one village; a second group 200 blocks away
  makes another; a villager that dies or moves leaves the list; everything is the same after saving and loading.
- **Result:** 7 unit tests and 4 game tests pass, and fail when the code is broken on purpose. The pack server still starts. Changed from the plan: beds and jobs are read from each villager's
  memory once a second instead of hooking vanilla's hand-outs. Added: when a village grows and when a bell takes over (`../files/village.md`). `/commonwealth` was not tried by hand in the game.

### 1.4 Generated villages (done 2026-12-23)
- **Builds:** generated villages are recognised from a data file of structures (the pack's 23 types and Katters' three others), with their real outline as area, and their containers noted.
- **Parts:** `data/commonwealth/village_structures/*.json`, `village/GeneratedVillages`, `village/VillageContainers`.
- **Proved by:** in the full pack, one village of each type is recognised with a sensible area; a chest placed by a player is never on the container list; the pack test
  finds no listed structure that doesn't exist.
- **Result:** 14 unit tests and 7 game tests pass. In the pack, 25 of 26 listed types are recognised with a sensible area; two real villages had 71 of 71 and 17 of 17 containers noted; after 20
  seconds of game time a plains village had 12 residents and 27 beds and was centred on its bell. **Not confirmed:** the witch village. Its mod only allows flat ground in its own biomes, and
  400 spots around the nearest such biome gave none. Changed from the plan: a structure tag instead of our own data files.

### 1.5 The land (done 2026-12-23)
- **Builds:** the village knows its fields, pens and vineyards, generated or built by you, and whether a sign keeps them private. It finds them once when it starts, spread over ticks. After that it
  follows block changes, with a repair check once a day.
- **Parts:** `core/FieldShape` and `core/PenShape` (pure: which cells belong together, limits), `land/LandScan`, `land/LandChanges`, `land/Field`, `land/Pen`, `land/Vineyard`.
- **Proved by:** unit tests on drawn maps (two fields joined by one plot; a pen with a hole in its fence is no pen; a pen with an open gate still is one; a pen over 256 blocks is
  refused). Game tests: build, enlarge, split and remove a field; close and break a pen; put up and remove a sign. Scan cost measured on a large village.
- **Result:** 34 unit tests and 16 game tests pass, now also a trading hall and a broken bell (promised for 1.3). In the pack, a plains village has 6 fields (182 plots) and 3 pens, the same after
  checking again; a whole check costs 15 ms over 45 ticks, at most 0.46 ms in one, more just after a server start (`../files/land.md`). Added: a pen's floor is at least half earth, because
  27 of the first 30 pens found were rooms. Parts became `land/Land`, `LandWork`, `LandBlocks`, `Piece`. **Not seen in the pack:** a vineyard; the one village looked at has none.

### 1.6 The clock, and closing the step (done 2026-12-24)
- **Builds:** the village clock that counts only while its centre is loaded and a player is within 128 blocks, villages taking turns, the full `/commonwealth` report, and a debug way to speed the
  clock up, which the 60-day tests of later steps need.
- **Also decides:** when a village without residents, beds and job blocks is forgotten.
- **Parts:** `core/VillageClock`, `village/VillageTicker`.
- **Proved by:** the clock stops at 129 blocks and runs at 127; time away is not caught up; the cost of 3 awake villages is measured pinned to 2 cores.
- **Then the closing round:** the step's "done" test from the roadmap in the full pack, numbers in `debug/village/profile.md`, docs, merge question, and the breakdown of step 2.
- **Result:** 38 unit tests and 19 game tests pass, and fail when the code is broken on purpose. **The step's "done" test passes in the full pack:** a village built by hand is counted exactly, a
  generated one is reported, and all 4 villages are the same after a restart in the client. 4 awake villages cost 0.008 ms a tick on 2 cores, at most 0.23 ms; only the first land scans after a
  server start go over 1 ms (`../../debug/village/profile.md`). Added: a village sleeps where creatures can't move; only villages somebody built are ever forgotten.
- **Still open from step 1:** the witch village, a vineyard in the pack, the FX-9370 itself, and a person typing `/commonwealth`.

```
/commonwealth                      (what 1.6 prints, roughly)
Village at 1204 71 -388 (generated: plains)       awake, day 12
Residents 11 (2 children)    beds 14, 3 free
Fields 3, 86 plots           1 kept private by a sign
Pens 1, 4 animals            Vineyards 0
Workers: farmer 2, butcher 1, cook 1, none 3
```

## What could go wrong here
1. **Trading halls:** many villagers with job blocks and no beds, packed close: one village, not ten (1.3).
2. **A player's house next to a village:** its bed is only counted once a villager could claim it, never the player's own (1.3).
3. **Village half loaded:** land in unloaded chunks stays as last known, never counted as gone (1.5).
4. **Large field edits** (TNT, a tilled plain): many changes in one tick cost one rescan, not hundreds (1.5).
5. **A bell moved or broken:** the village keeps its people, land and identity (1.3).

Each has a test in the milestone named after it.
