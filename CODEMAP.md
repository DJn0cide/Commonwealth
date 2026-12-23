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
A village's circle of land: covers, reaches, grows (48 to 96), moves to a bell; which of several owns a place.
<!-- auto -->
- L7 record `Area` — The land of a village without a generated outline: a circle seen from above, at any height.
- L12 `around(x, z)`
- L14 `covers(px, pz)`
- L17 `reaches(px, pz)` — Close enough to grow over.
- L22 `grownTo(px, pz)`
- L29 `movedTo(nx, nz, places)` — The same area around another centre, still covering these places; unchanged if one of them would be too far...
- L37 `owner(all, Function<T, area, px, pz)` — Which of these a place belongs to: the one with the nearest centre among those covering it, the first on a ...
- L48 `distanceSq(px, pz)`
- L53 `distance(px, pz)`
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

### `mod/src/gametest/java/com/commonwealth/mod/test/PackClient.java`
Enters a copy of the pack world, logs PACK client ok, closes itself.
<!-- auto -->
- L9 class `PackClient` — Does a client with the full pack start and enter a world?
- L13 `onInitializeClient()`
<!-- /auto -->

### `mod/src/gametest/java/com/commonwealth/mod/test/PackServer.java`
Starts a new pack world, logs PACK server ok after 5 seconds, stops.
<!-- auto -->
- L9 class `PackServer` — Does a server with the full pack start?
- L11 `onInitialize()`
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
- L11 class `Commonwealth` — Entry point.
- L15 `id(path)`
- L18 `onInitialize()`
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

### `mod/src/main/java/com/commonwealth/mod/mixin/VillagerMixin.java`
Once a second each villager reports its bed and job block to `Villages`.
<!-- auto -->
- L14 class `VillagerMixin` — Once a second a villager tells the village where its bed and job are.
- L18 `commonwealth$update(ci)`
<!-- /auto -->

## `mod/src/main/java/com/commonwealth/mod/village/`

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
- L19 class `Village` — One village: where it is and who lives there.
- L26 `Village(id, area, y)`
- L28 `id()`
- L30 `area()`
- L32 `centre()`
- L35 `bell()` — The bell that is its centre, or null.
- L37 `residents()`
- L39 `growTo(p)`
- L42 `centreOn(newBell)` — The bell becomes the centre, unless somebody's bed or job block would then be out of reach.
- L54 `put(r)` — True if this is news.
- L56 `remove(villager)`
- L58 `save()`
- L73 `load(t)` — Empty if the entry makes no sense; residents that make none are left out.
<!-- /auto -->

### `mod/src/main/java/com/commonwealth/mod/village/Villages.java`
All villages of a dimension, saved with it: find by place or villager, start, grow, leave, count beds.
<!-- auto -->
- L26 class `Villages` — All villages of one dimension, saved with the world.
- L31 record `Beds`
- L37 `of(level)`
- L39 `register()`
- L47 `all()`
- L50 `at(p)` — The village this place belongs to, or null.
- L53 `of(villager)` — The village this villager lives in, or null.
- L56 `update(v)` — Brings the lists in line with what this villager remembers; about once a second for each.
- L71 `leave(villager)`
- L78 `forget(v)`
- L85 `beds(level, v)` — Counts the beds on its land.
- L94 `stillThere(level, bell)`
- L96 `remembered(v, what)`
- L101 `claim(p)` — The village of a claimed bed or job block: the one covering it, else the nearest that can grow over it, els...
- L116 `save(t, registries)`
- L125 `load(t, registries)`
<!-- /auto -->

## `mod/src/main/resources/`

### `mod/src/main/resources/commonwealth.mixins.json`
List of mixins.

### `mod/src/main/resources/fabric.mod.json`
Mod description and entry points.
