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

### `core/src/test/java/com/commonwealth/core/PlainJavaTest.java`
Fails if a source in core uses a Minecraft, Fabric or Mojang class.
<!-- auto -->
- L14 class `PlainJavaTest` — core/ stays free of the game, so its rules can be tested in milliseconds.
- L18 `coreUsesNoGameClass()`
<!-- /auto -->

## `mod/`

### `mod/build.gradle`
Fabric mod: runs, the pack (-PwithGeoforge), pack start runs, the guard against a second Minecraft, game tests kept out of build.

## `mod/src/gametest/java/com/commonwealth/mod/test/`

### `mod/src/gametest/java/com/commonwealth/mod/test/GeneratedVillageGameTest.java`
Outline, taking over an early built village, saving; only containers that came with it are listed.
<!-- auto -->
- L38 class `GeneratedVillageGameTest` — Milestone 1.4.
- L39 `fresh(h)`
- L45 `plains(l)`
- L47 `sleeper(h, home)`
- L55 `aGeneratedVillageHasItsRealOutline(h)`
- L86 `onlyChestsThatCameWithItAreOnTheList(h)`
<!-- /auto -->

### `mod/src/gametest/java/com/commonwealth/mod/test/PackClient.java`
Enters a copy of the pack world, logs PACK client ok, closes itself.
<!-- auto -->
- L9 class `PackClient` — Does a client with the full pack start and enter a world?
- L13 `onInitializeClient()`
<!-- /auto -->

### `mod/src/gametest/java/com/commonwealth/mod/test/PackServer.java`
Starts a new pack world, runs PackVillages, logs PACK server ok or BAD, stops.
<!-- auto -->
- L9 class `PackServer` — Does a server with the full pack start?
- L13 `onInitialize()`
<!-- /auto -->

### `mod/src/gametest/java/com/commonwealth/mod/test/PackVillages.java`
Part of PackServer: lays out every listed village type, checks two real villages' containers and one living village.
<!-- auto -->
- L27 class `PackVillages` — Part of PackServer: every village type of the pack is known and gets a sensible area, and real ones are fou...
- L28 `PackVillages()`
- L34 `check(l)` — The number of things wrong.
- L96 `alive(l)` — Some time later: villagers have found their beds and the village knows them.
- L105 `layout(l, s, at)`
<!-- /auto -->

### `mod/src/gametest/java/com/commonwealth/mod/test/StartGameTest.java`
The mod loads without the pack.
<!-- auto -->
- L10 class `StartGameTest` — The mod loads on a server without any other mod of the pack.
- L12 `startsAlone(h)`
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
- L112 `everythingIsTheSameAfterSavingAndLoading(h)`
<!-- /auto -->

## `mod/src/gametest/resources/`

### `mod/src/gametest/resources/fabric.mod.json`
Test mod: entry points of the tests and pack runs.

## `mod/src/main/java/com/commonwealth/mod/`

### `mod/src/main/java/com/commonwealth/mod/Commonwealth.java`
Entry point, mod id, logger.
<!-- auto -->
- L12 class `Commonwealth` — Entry point.
- L16 `id(path)`
- L19 `onInitialize()`
<!-- /auto -->

## `mod/src/main/java/com/commonwealth/mod/command/`

### `mod/src/main/java/com/commonwealth/mod/command/CommonwealthCommand.java`
`/commonwealth`: report on the village you stand in (operators).
<!-- auto -->
- L18 class `CommonwealthCommand` — Debug command: /commonwealth tells about the village you stand in.
- L19 `CommonwealthCommand()`
- L21 `register()`
- L30 `report(level, at)`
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

### `mod/src/main/java/com/commonwealth/mod/mixin/VillagerMixin.java`
Once a second each villager reports its bed and job block to `Villages`.
<!-- auto -->
- L14 class `VillagerMixin` — Once a second a villager tells the village where its bed and job are.
- L18 `commonwealth$update(ci)`
<!-- /auto -->

## `mod/src/main/java/com/commonwealth/mod/village/`

### `mod/src/main/java/com/commonwealth/mod/village/GeneratedVillages.java`
Recognises generated villages from the structure records in chunks and notes their containers.
<!-- auto -->
- L26 class `GeneratedVillages` — Finds the villages the world generated, from the game's own records in each chunk.
- L32 `GeneratedVillages()`
- L34 `register()`
- L39 `onServer(level, r)`
- L42 `loaded(level, chunk)` — The chunk a village starts in: also finds villages older than this mod.
- L47 `generated(level, chunk)` — A brand-new chunk: whatever containers stand in a village's buildings came with it.
- L65 `recognise(level, structure, start)`
- L67 `start(level, chunk, structure, at)`
- L74 `isVillage(level, structure)`
- L76 `registry(level)`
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
- L25 class `Village` — One village: where it is and who lives there.
- L35 `Village(id, area, y)`
- L37 `generated(id, area, y, structure, startChunk)`
- L44 `id()`
- L47 `structure()` — What it was generated as, or null if somebody built it.
- L49 `isFrom(s, chunk)`
- L52 `containers()` — Containers that came with the village, as packed positions.
- L54 `cameWithIt(container)`
- L56 `addContainer(p)`
- L58 `removeContainer(p)`
- L60 `area()`
- L62 `centre()`
- L65 `bell()` — The bell that is its centre, or null.
- L67 `residents()`
- L69 `growTo(p)`
- L72 `centreOn(newBell)` — The bell becomes the centre, unless somebody's bed or job block would then be out of reach.
- L84 `put(r)` — True if this is news.
- L86 `remove(villager)`
- L88 `save()`
- L111 `load(t)` — Empty if the entry makes no sense; residents that make none are left out.
- L125 `area(t)`
<!-- /auto -->

### `mod/src/main/java/com/commonwealth/mod/village/Villages.java`
All villages of a dimension, saved with it: find by place or villager, start, grow, leave, count beds.
<!-- auto -->
- L31 class `Villages` — All villages of one dimension, saved with the world.
- L36 record `Beds`
- L42 `of(level)`
- L44 `register()`
- L52 `all()`
- L55 `at(p)` — The village this place belongs to, or null.
- L58 `of(villager)` — The village this villager lives in, or null.
- L61 `update(v)` — Brings the lists in line with what this villager remembers; about once a second for each.
- L77 `recognise(structure, start)` — The village of a generated structure, new or known already.
- L91 `cameWith(v, containers)`
- L94 `placed(p)` — Somebody placed a container here: whatever stood there before, this one isn't the village's.
- L96 `leave(villager)`
- L103 `forget(v)`
- L110 `beds(level, v)` — Counts the beds on its land.
- L119 `stillThere(level, bell)`
- L121 `remembered(v, what)`
- L126 `claim(p)` — The village of a claimed bed or job block: the one covering it, else the nearest that can grow over it, els...
- L141 `save(t, registries)`
- L150 `load(t, registries)`
<!-- /auto -->

## `mod/src/main/resources/`

### `mod/src/main/resources/commonwealth.mixins.json`
List of mixins.

### `mod/src/main/resources/fabric.mod.json`
Mod description and entry points.
