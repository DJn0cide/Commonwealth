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

### `core/src/main/java/com/commonwealth/core/package-info.java`
What core is for.

## `core/src/test/java/com/commonwealth/core/`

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

## `mod/src/gametest/resources/`

### `mod/src/gametest/resources/fabric.mod.json`
Test mod: entry points of the tests and pack runs.

## `mod/src/main/java/com/commonwealth/mod/`

### `mod/src/main/java/com/commonwealth/mod/Commonwealth.java`
Entry point, mod id, logger.
<!-- auto -->
- L9 class `Commonwealth` — Entry point.
- L13 `id(path)`
- L16 `onInitialize()`
<!-- /auto -->

## `mod/src/main/resources/`

### `mod/src/main/resources/fabric.mod.json`
Mod description and entry points.
