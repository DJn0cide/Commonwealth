# Commonwealth

A mod that will turn villages into small economies. **It is at an early stage: version 0.1.0 is the groundwork, and players will not notice a difference in the game yet.**

## What 0.1.0 does
- Recognises villages, both generated ones and those built by players, and remembers their area, residents, beds and jobs with the world
- Finds each village's fields, animal pens and vineyards, and which of them a sign marks as private
- Gives every village its own clock
- For operators: `/commonwealth` shows what the mod knows, `/commonwealth advance <days>` and `/commonwealth speed <times>` let village time pass faster

## Planned, not in this version
Hunger, food trade and reputation. See the [roadmap](docs/ROADMAP.md).

## Needs
- Minecraft 1.21.1, Fabric Loader 0.16 or newer, Java 21, Fabric API

## Build
`./gradlew build` with Java 21. The jar lands in `mod/build/libs`.

## Licence
[MIT](LICENSE). You may use, read, change and share it, also in modpacks, as long as you keep the credit to DJn0cide.
