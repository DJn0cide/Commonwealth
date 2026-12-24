# Code map

## `/`

### `build.gradle`
Shared by both modules: group, version, Java 21.

### `settings.gradle`
Modules core and mod.

### `gradle.properties`
Versions, the same as the pack's.

## `core/`

### `core/build.gradle`
Plain Java library with JUnit; no game dependency.

## `core/src/main/java/com/commonwealth/core/`

### `core/src/main/java/com/commonwealth/core/Area.java`
The land of a village (Circle or Outline): covers, reaches, grows, moves to a bell; which of several owns a place.
<!-- auto -->
- L7 interface `Area` — The land of a village, seen from above and at any height.
- L11 `around(x, z)`
- L14 `x()` — The centre.
- L16 `z()`
- L18 `covers(px, pz)`
- L21 `reaches(px, pz)` — Close enough to grow over.
- L23 `grownTo(px, pz)`
- L26 `movedTo(nx, nz, places)` — The same land around another centre, still covering these places; unchanged if that can't be.
- L29 `span()` — No land is further than this from the centre, along x or z.
- L32 `owner(all, Function<T, area, px, pz)` — Which of these a place belongs to: the one with the nearest centre among those covering it, the first on a ...
- L43 `distanceSq(px, pz)`
<!-- /auto -->

### `core/src/main/java/com/commonwealth/core/Cell.java`
A block's place, for the plain rules.
<!-- auto -->
- L4 record `Cell` — A block's place.
- L5 `plus(dx, dy, dz)`
- L7 `compareTo(o)`
<!-- /auto -->

### `core/src/main/java/com/commonwealth/core/Circle.java`
Land of a built village: a circle, 48 to 96 blocks.
<!-- auto -->
- L4 record `Circle` — The land of a village somebody built: a circle seen from above.
- L7 `covers(px, pz)`
- L9 `reaches(px, pz)`
- L14 `grownTo(px, pz)`
- L20 `movedTo(nx, nz, places)`
- L27 `span()`
- L29 `distance(px, pz)`
<!-- /auto -->

### `core/src/main/java/com/commonwealth/core/FieldShape.java`
Groups plots into fields and vines into vineyards; matches old and new pieces.
<!-- auto -->
- L17 class `FieldShape` — Which plots make one field, which vines one vineyard, and which of them is still the same one after a change.
- L23 interface `Gap` — Whether two plots with one block between them belong together: water does that.
- L25 `FieldShape()`
- L28 `fields(farmland, gap)` — Plots touching along a side, up to one step higher or lower, or with one block of water between them.
- L31 `fieldsOf(farmland, gap)` — The same, to be worked out in slices.
- L42 `vineyards(vines)` — Vines at most one block apart, in any direction.
- L44 `vineyardsOf(vines)`
- L50 `all(g)`
- L56 class `Grouping` — Puts cells together a few at a time.
- L64 `Grouping(cells, BiConsumer<Cell, near)`
- L73 `step(cells)` — Looks around this many cells; true when everything is put together.
- L88 `pieces()`
- L92 `match(old, now)` — For each new piece, which old one it continues, or -1: the pair sharing most blocks first, each old one once.
- L93 record `Pair`
<!-- /auto -->

### `core/src/main/java/com/commonwealth/core/Outline.java`
Land of a generated village: the box around its buildings plus 16, growing by up to 48.
<!-- auto -->
- L4 record `Outline` — The land of a generated village: the box around its buildings plus 16 blocks, and what it has grown since.
- L8 `of(x, z, minX, minZ, maxX, maxZ)` — From the box around the buildings.
- L10 `covers(px, pz)`
- L12 `reaches(px, pz)`
- L14 `grownTo(px, pz)`
- L20 `movedTo(nx, nz, places)`
- L22 `span()`
- L25 `outside(px, pz)` — Blocks between a place and the box, along the worse axis; 0 inside.
<!-- /auto -->

### `core/src/main/java/com/commonwealth/core/PenShape.java`
Follows the floor from beside a gate: closed pen, no pen, or not fully loaded.
<!-- auto -->
- L9 class `PenShape` — A pen: the floor an animal can reach from beside a gate without passing one.
- L15 enum `Block` — What is at a place, for an animal.
- L17 interface `Ground`
- L20 enum `State` — NONE: open, too big or too small.
- L22 record `Result`
- L24 `PenShape()`
- L27 `fill(start, g)` — From a place where feet can stand.
- L34 `earthy(earth, floor)` — Rooms and balconies have gates as well; what sets a pen apart is that at least half its floor is earth.
- L37 class `Fill` — Follows the floor a few blocks at a time.
- L44 `Fill(start, g)`
- L52 `result()` — Null until #step said it is done.
- L55 `step(cells)` — Looks around this many blocks of floor; true when done.
- L63 `around(c)`
- L84 `stands(c, g)`
- L86 `unknown(c, g)`
<!-- /auto -->

### `core/src/main/java/com/commonwealth/core/VillageClock.java`
A village's own time: ticks, day, and whether a player is near enough.
<!-- auto -->
- L4 class `VillageClock` — A village's own time in ticks.
- L11 `VillageClock(time)`
- L14 `near(x, z, playerX, playerZ)` — Height doesn't count, as for crops.
- L19 `pass(ticks)`
- L21 `time()`
- L24 `day()` — The first day is 1.
<!-- /auto -->

### `core/src/main/java/com/commonwealth/core/package-info.java`
What core is for.

## `core/src/test/java/com/commonwealth/core/`

### `core/src/test/java/com/commonwealth/core/AreaTest.java`
Edge at 48, growth stops at 96, nearest centre wins, the bell rule, no overflow.
<!-- auto -->
- L8 class `AreaTest`
- L9 `aNewAreaEndsAt48()`
- L16 `aClaimJustOutsideGrowsIt()`
- L25 `aClaimInsideChangesNothing()`
- L27 `growthStopsAt96()`
- L34 `sharedLandBelongsToTheNearestCentre()`
- L42 `owner(all, x, z)`
- L44 `theCentreMovesOnlyIfEveryPlaceStaysInReach()`
- L53 `hugeCoordinatesDoNotOverflow()`
<!-- /auto -->

### `core/src/test/java/com/commonwealth/core/FieldShapeTest.java`
Drawn maps: joining, water, terraces, the 128 limit, keeping numbers.
<!-- auto -->
- L11 class `FieldShapeTest` — Maps seen from above: F farmland, ~ water, .
- L12 `fields(map)`
- L21 `sizes(l)`
- L23 `onePlotJoinsTwoFields()`
- L28 `aWaterChannelDoesNotSplitAField()`
- L34 `cornersDoNotTouch()`
- L36 `terracesOneStepApartAreOneField()`
- L42 `aHugeFieldIsCutIntoFieldsOf128()`
- L50 `theOrderPlotsAreFoundInDoesNotMatter()`
- L57 `workingInSlicesGivesTheSameFields()`
- L67 `vinesInRowsAreOneVineyard()`
- L72 `piecesKeepTheirNumbers()`
- L80 `row(from, n)`
<!-- /auto -->

### `core/src/test/java/com/commonwealth/core/OutlineTest.java`
The 16-block margin, growth and its limit, the bell as centre, against a built neighbour.
<!-- auto -->
- L9 class `OutlineTest` — The land of a generated village: its real outline plus 16.
- L12 `itCoversTheBuildingsPlus16()`
- L19 `itGrowsOverABedJustOutside()`
- L28 `growthStopsAt48()`
- L35 `theBellBecomesTheCentreAndTheLandStays()`
- L42 `theReachFromTheCentreHoldsAllLand()`
- L47 `theNearestCentreWinsOverABuiltVillageToo()`
<!-- /auto -->

### `core/src/test/java/com/commonwealth/core/PenShapeTest.java`
Drawn maps: holes, corners, size limits, climbing, half loaded.
<!-- auto -->
- L8 class `PenShapeTest` — Maps seen from above on flat ground: # fence, G gate, .
- L9 `fill(map)`
- L25 `aClosedPen()`
- L31 `aHoleInTheFenceMakesItNoPen()`
- L33 `theCornersNeedNoFence()`
- L35 `over256BlocksIsNoPen()`
- L41 `aSpaceTooSmallForAnimalsIsNoPen()`
- L43 `animalsClimbOneBlockButNotTwo()`
- L49 `aHalfLoadedPenIsUnknown()`
- L51 `aHoleInTheGroundIsNotFloor()`
- L53 `workingInSlicesGivesTheSamePen()`
- L63 `halfTheFloorMustBeEarth()`
- L68 `startingInsideAWallGivesNothing()`
- L72 `box(w, h)`
<!-- /auto -->

### `core/src/test/java/com/commonwealth/core/PlainJavaTest.java`
Fails if a source in core uses a Minecraft, Fabric or Mojang class.
<!-- auto -->
- L14 class `PlainJavaTest` — core/ stays free of the game, so its rules can be tested in milliseconds.
- L18 `coreUsesNoGameClass()`
<!-- /auto -->

### `core/src/test/java/com/commonwealth/core/VillageClockTest.java`
Range edge at 128, days, no time below zero.
<!-- auto -->
- L7 class `VillageClockTest`
- L8 `aPlayerWithin128BlocksWakesAVillage()`
- L15 `timeAwayIsNotCaughtUp()`
- L24 `daysAreCountedFromOne()`
- L30 `brokenSavesStartAgain()`
<!-- /auto -->

## `mod/`

### `mod/build.gradle`
Fabric mod: runs, the pack (-PwithGeoforge), pack start runs, the guard against a second Minecraft, game tests kept out of build.

## `mod/src/gametest/java/com/commonwealth/mod/test/`

### `mod/src/gametest/java/com/commonwealth/mod/test/ClockGameTest.java`
The clock runs only near players and where creatures move; when a village is forgotten.
<!-- auto -->
- L25 class `ClockGameTest` — Milestone 1.6.
- L26 `villager(h, home)`
- L33 `fresh(h)`
- L40 `left(h, v)`
- L44 `stand(p, h, v, blocksAway)`
- L50 `theClockRunsOnlyWithAPlayerNear(h)`
- L91 `aVillageWhereNobodyCanMoveSleeps(h)` — Far from the test's own chunks, which are always active.
- L116 `aVillageWithNothingLeftIsForgottenAfterADay(h)`
<!-- /auto -->

### `mod/src/gametest/java/com/commonwealth/mod/test/GeneratedVillageGameTest.java`
Outline, taking over an early built village, saving; only containers that came with it are listed.
<!-- auto -->
- L38 class `GeneratedVillageGameTest` — Milestone 1.4.
- L39 `fresh(h)`
- L45 `plains(l)`
- L47 `sleeper(h, home)`
- L55 `aGeneratedVillageHasItsRealOutline(h)`
- L90 `onlyChestsThatCameWithItAreOnTheList(h)`
<!-- /auto -->

### `mod/src/gametest/java/com/commonwealth/mod/test/LandGameTest.java`
Fields and pens built, changed and removed, signs, land older than the village, land in unloaded chunks.
<!-- auto -->
- L26 class `LandGameTest` — Milestone 1.5.
- L30 `village(h)` — A platform and a village on it, started by a villager that isn't in the world.
- L32 `village(h, home)`
- L43 `plots(h, x0, x1, z0, z1, s)`
- L46 `mine(h, pieces)` — Only the land of this test: what earlier tests built still stands nearby, and the village sees that too.
- L52 `openTheTestsWalls(h)` — The game walls each test in, which would make the ground around a pen a closed space as well.
- L54 `sizes(h, pieces, want)`
- L60 `aFieldIsBuiltEnlargedSplitAndRemoved(h)`
- L80 `pen(h)`
- L82 `plots(h, 2, 5, 2, 3, Blocks.GRASS_BLOCK.def...)`
- L88 `aPenIsClosedOpenedAndMended(h)`
- L104 `aRoomWithAGateIsNoPenUntilHalfItsFloorIsEarth(h)`
- L113 `aSignKeepsFieldAndPenPrivate(h)`
- L127 `aSignThatCameWithTheVillageKeepsNothingPrivate(h)`
- L138 `theDailyCheckFindsWhatWasMissed(h)`
- L155 `landThatWasThereBeforeTheVillageIsFound(h)`
- L176 `landInUnloadedChunksStaysKnown(h)`
<!-- /auto -->

### `mod/src/gametest/java/com/commonwealth/mod/test/PackClient.java`
Enters a copy of the pack world, logs PACK client ok, closes itself.
<!-- auto -->
- L15 class `PackClient` — Does a client with the full pack start and enter a world?
- L23 `onInitializeClient()`
<!-- /auto -->

### `mod/src/gametest/java/com/commonwealth/mod/test/PackServer.java`
Starts a new pack world, runs PackVillages, logs PACK server ok or BAD, stops.
<!-- auto -->
- L12 class `PackServer` — Does a server with the full pack start?
- L16 `onInitialize()`
<!-- /auto -->

### `mod/src/gametest/java/com/commonwealth/mod/test/PackStep1.java`
Pack test: a hand-built village is counted exactly, costs, the same after a restart.
<!-- auto -->
- L22 class `PackStep1` — Step 1's "done": a village built by hand is counted right in the full pack, and everything is the same afte...
- L26 `PackStep1()`
- L29 `build(l)` — Three beds, a composter, 20 plots around water with a sign, a pen of 16 blocks with two cows, three villagers.
- L49 `put(l, x, y, z, b)`
- L52 `counted(l)` — The number of things wrong.
- L64 `command(server, v)` — What a player with cheats sees when typing it there.
- L74 `facts(l)` — Everything a restart must not change; the clock may run on.
- L79 `file(s)`
- L81 `write(l)`
- L83 `afterRestart(s)`
- L96 `blockChanges(l)` — What our hook adds to each block change on the server: a block that doesn't matter, inside a village.
<!-- /auto -->

### `mod/src/gametest/java/com/commonwealth/mod/test/PackVillages.java`
Part of PackServer: lays out every listed village type, checks two real villages' containers and one living village.
<!-- auto -->
- L28 class `PackVillages` — Part of PackServer: every village type of the pack is known and gets a sensible area, and real ones are fou...
- L29 `PackVillages()`
- L35 `check(l)` — The number of things wrong.
- L99 `alive(l)` — Some time later: villagers have found their beds and the village knows them.
- L123 `layout(l, s, at)`
<!-- /auto -->

### `mod/src/gametest/java/com/commonwealth/mod/test/StartGameTest.java`
The mod loads without the pack.
<!-- auto -->
- L10 class `StartGameTest` — The mod loads on a server without any other mod of the pack.
- L12 `startsAlone(h)`
<!-- /auto -->

### `mod/src/gametest/java/com/commonwealth/mod/test/TestPlayers.java`
Real server players on a fake connection, for tests.
<!-- auto -->
- L20 class `TestPlayers` — Real server players on a fake connection (the game's own mock player is always in creative).
- L21 `TestPlayers()`
- L23 `join(h, mode)`
- L25 `join(level, pos, mode)`
- L39 `leaveAll(level)` — Sends home the players other tests left behind.
- L41 `leave(p)`
- L44 class `DeafConnection` — Swallows everything: mods of the pack disconnect clients that don't answer (Cardinal Components).
- L45 `DeafConnection()`
- L47 `send(packet, listener, flush)`
- L49 `disconnect(details)`
- L51 `handleDisconnection()`
<!-- /auto -->

### `mod/src/gametest/java/com/commonwealth/mod/test/VillageGameTest.java`
Two real villagers claim beds and make a village; two groups; growth and bell; saving through a file, broken entries.
<!-- auto -->
- L26 class `VillageGameTest` — Milestone 1.3.
- L27 `fresh(h)`
- L34 `with(h, home, job, bell)` — A villager that exists only for the village: never added to the world.
- L44 `remember(h, v, what, p)`
- L49 `twoBedsAndTwoVillagersMakeOneVillage(h)`
- L78 `aGroupFarAwayMakesAnother(h)`
- L97 `itGrowsAndTheBellIsItsCentre(h)`
- L112 `aTradingHallIsOneVillageAndSurvivesItsBell(h)`
- L129 `everythingIsTheSameAfterSavingAndLoading(h)`
<!-- /auto -->

## `mod/src/gametest/resources/`

### `mod/src/gametest/resources/fabric.mod.json`
Test mod: entry points of the tests and pack runs.

## `mod/src/main/java/com/commonwealth/mod/`

### `mod/src/main/java/com/commonwealth/mod/Commonwealth.java`
Entry point, mod id, logger.
<!-- auto -->
- L14 class `Commonwealth` — Entry point.
- L18 `id(path)`
- L21 `onInitialize()`
<!-- /auto -->

### `mod/src/main/java/com/commonwealth/mod/Cost.java`
What the mod costs per server tick.
<!-- auto -->
- L6 class `Cost` — What the mod's regular work costs per server tick.
- L12 record `Report` — @param worst nanoseconds of the most expensive tick  @param slow ticks over 1 ms
- L13 `toString()`
- L16 `Cost()`
- L18 `register()`
- L29 `add(start)` — The time since start, from System#nanoTime, was ours.
- L32 `take()` — Since the last call.
<!-- /auto -->

## `mod/src/main/java/com/commonwealth/mod/command/`

### `mod/src/main/java/com/commonwealth/mod/command/CommonwealthCommand.java`
`/commonwealth`: report on the village you stand in (operators).
<!-- auto -->
- L25 class `CommonwealthCommand` — Debug commands: /commonwealth tells about the village you stand in, advance <days> lets it live through tha...
- L26 `CommonwealthCommand()`
- L28 `register()`
- L50 `land(name, pieces, unit)`
- L56 `animals(level, pen)` — Animals standing in a pen, as far as it is loaded.
- L62 `report(level, at)`
<!-- /auto -->

## `mod/src/main/java/com/commonwealth/mod/land/`

### `mod/src/main/java/com/commonwealth/mod/land/Land.java`
What a village knows of its land; pieces, signs, saving.
<!-- auto -->
- L18 class `Land` — The land of one village: the blocks it knows about and the fields, pens and vineyards they make.
- L33 `pieces()`
- L35 `fields()`
- L37 `pens()`
- L39 `vineyards()`
- L41 `of(kind)`
- L43 `known(s)`
- L53 `stale(s)`
- L55 `addOwnSign(p)`
- L57 `removeOwnSign(p)`
- L64 `replace(chunk, Map<LandBlocks.Sort, found)` — What one chunk really holds takes the place of what was known of it.
- L80 `set(kind, now)` — The pieces of one kind as they are now; each keeps the number of the old one it shares most with.
- L88 `readSigns()`
- L107 `swap(all)`
- L114 `save()`
- L130 `sorted(s)`
- L132 `load(t)`
<!-- /auto -->

### `mod/src/main/java/com/commonwealth/mod/land/LandBlocks.java`
Which blocks matter, and what each is to an animal.
<!-- auto -->
- L24 class `LandBlocks` — Which blocks matter for the land, and what they are to an animal.
- L25 enum `Sort`
- L31 `LandBlocks()`
- L33 `register()`
- L35 `sort(s)`
- L46 `planted(s)` — Vinery's lattices carry the kind of grape growing on them; "none" is a bare one.
- L51 `name(s, p)`
- L53 `forAnimals(chunk, p)`
- L64 `isWater(chunk, p)`
<!-- /auto -->

### `mod/src/main/java/com/commonwealth/mod/land/LandWork.java`
Keeps all land up to date within a time limit per tick: look, group, sweep; block changes.
<!-- auto -->
- L39 class `LandWork` — Keeps the land of all villages of a dimension up to date.
- L54 interface `Job` — Work on one village that takes several slices.
- L56 `LandWork(villages)`
- L58 `register()`
- L68 `groupings()` — How often plots were put together, for tests.
- L71 `cost()` — Since the last call: the longest tick and all time spent, in nanoseconds, and the ticks over 1 ms.
- L77 `idle()`
- L79 `chunkOf(pos)`
- L82 `areaChanged(v)` — A new village, or one whose area changed: look at what it hasn't seen yet.
- L88 `checkAgain(level, v)` — The daily repair: look through every loaded chunk of the village again.
- L89 `forChunks(v, {)`
- L98 `changed(p, old, now)` — Every block change in the dimension comes by here, so it must cost next to nothing.
- L117 `tick(level, time)`
- L143 `look(level, at)`
- L164 `own(blocks, v, rivals)`
- L174 `rivals(v)` — The village and those whose land may overlap its own, oldest first.
- L176 `touch(a, b)`
- L181 `near(v, x, z)`
- L186 `forChunks(v, each)`
- L192 class `Group` — Puts the plots and vines of one village together, then reads its signs.
- L199 `Group(v)`
- L206 `step(level)`
- L228 class `Sweep` — Follows the gates of one village, one at a time.
- L238 `Sweep(v)`
- L246 `step(level)`
- L266 `ground(level)`
- L274 `follow(level, at)`
- L285 `otherSide(done)` — This side of the gate is settled: leave out the other heights to try there.
- L287 `filled(level, r)`
- L301 `keep(gate)` — Not all of it is loaded: what was known beside this gate still holds.
<!-- /auto -->

### `mod/src/main/java/com/commonwealth/mod/land/Piece.java`
One field, pen or vineyard with its number; saving.
<!-- auto -->
- L16 record `Piece` — A field, pen or vineyard.
- L17 enum `Kind`
- L19 `cell(packed)`
- L21 `packed(c)`
- L23 `save()`
- L32 `load(t)`
<!-- /auto -->

## `mod/src/main/java/com/commonwealth/mod/mixin/`

### `mod/src/main/java/com/commonwealth/mod/mixin/BlockItemMixin.java`
A container somebody places leaves the village's list.
<!-- auto -->
- L15 class `BlockItemMixin` — A container somebody places is theirs, even where one of the village's stood.
- L17 `commonwealth$placed(c, state, cir)`
<!-- /auto -->

### `mod/src/main/java/com/commonwealth/mod/mixin/ChunkMapInvoker.java`
Look at a chunk that is there without loading it.
<!-- auto -->
- L10 interface `ChunkMapInvoker` — Looks at a chunk that is already there, without asking for it to be loaded.
- L11 `commonwealth$visible(pos)`
<!-- /auto -->

### `mod/src/main/java/com/commonwealth/mod/mixin/ServerLevelMixin.java`
Passes block changes on the server thread to LandWork.
<!-- auto -->
- L14 class `ServerLevelMixin` — Where the game tells its own list of beds and job blocks about a change.
- L16 `commonwealth$changed(p, old, now, ci)`
<!-- /auto -->

### `mod/src/main/java/com/commonwealth/mod/mixin/VillagerMixin.java`
Once a second each villager reports its bed and job block to `Villages`.
<!-- auto -->
- L15 class `VillagerMixin` — Once a second a villager tells the village where its bed and job are.
- L19 `commonwealth$update(ci)`
<!-- /auto -->

## `mod/src/main/java/com/commonwealth/mod/village/`

### `mod/src/main/java/com/commonwealth/mod/village/GeneratedVillages.java`
Recognises generated villages from the structure records in chunks and notes their containers.
<!-- auto -->
- L27 class `GeneratedVillages` — Finds the villages the world generated, from the game's own records in each chunk.
- L33 `GeneratedVillages()`
- L35 `register()`
- L40 `onServer(level, r)`
- L43 `loaded(level, chunk)` — The chunk a village starts in: also finds villages older than this mod.
- L48 `generated(level, chunk)` — A brand-new chunk: whatever containers and signs stand in a village's buildings came with it.
- L68 `recognise(level, structure, start)`
- L70 `start(level, chunk, structure, at)`
- L77 `isVillage(level, structure)`
- L79 `registry(level)`
<!-- /auto -->

### `mod/src/main/java/com/commonwealth/mod/village/Resident.java`
What a village knows about one villager; saving.
<!-- auto -->
- L12 record `Resident` — What a village knows about one villager.
- L13 `of(v, home, job)`
- L17 `save()`
- L27 `load(t)`
<!-- /auto -->

### `mod/src/main/java/com/commonwealth/mod/village/Village.java`
One village: number, area, bell, residents; saving.
<!-- auto -->
- L27 class `Village` — One village: where it is and who lives there.
- L41 `Village(id, area, y)`
- L43 `generated(id, area, y, structure, startChunk)`
- L50 `id()`
- L53 `structure()` — What it was generated as, or null if somebody built it.
- L56 `land()` — Its fields, pens and vineyards.
- L58 `clock()`
- L61 `lonely()` — Built by somebody, and without a resident for a day of its own time.
- L69 `isFrom(s, chunk)`
- L72 `containers()` — Containers that came with the village, as packed positions.
- L74 `cameWithIt(container)`
- L76 `addContainer(p)`
- L78 `removeContainer(p)`
- L80 `area()`
- L82 `centre()`
- L85 `bell()` — The bell that is its centre, or null.
- L87 `residents()`
- L89 `growTo(p)`
- L92 `centreOn(newBell)` — The bell becomes the centre, unless somebody's bed or job block would then be out of reach.
- L104 `put(r)` — True if this is news.
- L106 `remove(villager)`
- L108 `save()`
- L134 `load(t)` — Empty if the entry makes no sense; residents that make none are left out.
- L151 `area(t)`
<!-- /auto -->

### `mod/src/main/java/com/commonwealth/mod/village/VillageTicker.java`
Each awake village's turn once a second; advance and speed for tests.
<!-- auto -->
- L10 class `VillageTicker` — Lets time pass for the villages of a dimension: each has its turn once a second, not all in the same tick.
- L17 `VillageTicker(villages)`
- L19 `register()`
- L22 `speed(times)` — For tests and debugging, not saved: village time passes this many times faster.
- L24 `speed()`
- L26 `tick(level, time)`
- L38 `awake(level, v)` — Its centre is loaded so that villagers there can move, and a player is near.
- L45 `advance(level, v, days)` — The village lives through this many days now, wherever the players are.
- L50 `turn(level, v)` — One second of a village's life.
<!-- /auto -->

### `mod/src/main/java/com/commonwealth/mod/village/Villages.java`
All villages of a dimension, saved with it: find by place or villager, start, grow, leave, count beds.
<!-- auto -->
- L34 class `Villages` — All villages of one dimension, saved with the world.
- L39 record `Beds`
- L47 `of(level)`
- L49 `register()`
- L57 `all()`
- L60 `list()` — The same without copying, for loops that change nothing.
- L62 `landWork()`
- L64 `ticker()`
- L67 `at(p)` — The village this place belongs to, or null.
- L70 `of(villager)` — The village this villager lives in, or null.
- L73 `update(v)` — Brings the lists in line with what this villager remembers; about once a second for each.
- L89 `recognise(structure, start)` — The village of a generated structure, new or known already.
- L104 `cameWith(v, containers)`
- L106 `signsCameWith(v, signs)`
- L109 `placed(p)` — Somebody placed a container or sign here: whatever stood there before, this one isn't the village's.
- L111 `leave(villager)`
- L118 `forget(v)`
- L125 `beds(level, v)` — Counts the beds on its land.
- L135 `nothingToClaim(level, v)` — No bed and no job block on its land.
- L139 `stillThere(level, bell)`
- L141 `remembered(v, what)`
- L146 `claim(p)` — The village of a claimed bed or job block: the one covering it, else the nearest that can grow over it, els...
- L162 `save(t, registries)`
- L171 `load(t, registries)`
<!-- /auto -->

## `mod/src/main/resources/`

### `mod/src/main/resources/commonwealth.mixins.json`
List of mixins.

### `mod/src/main/resources/fabric.mod.json`
Mod description and entry points.
