# Decisions

One line each: date, choice, reason. Not reopened without new facts. Decisions about how the mod plays are in the spec.

| Date | Decision | Why |
|---|---|---|
| 2026-12-23 | Named Commonwealth, id `commonwealth` (user) | free on Modrinth; two small NeoForge mods have similar names, neither runs on Fabric |
| 2026-12-23 | Spec approved, with its four server options (user) | |
| 2026-12-23 | Big steps to V1; only the current step is broken into milestones (user) | later steps profit from what earlier ones teach |
| 2026-12-23 | The village keeps the accounts, villagers act them out | cost, and ServerCore can slow villagers' own thinking (settings `lobotomize-villagers` and `activation-range`, both off by default) |
| 2026-12-23 | Hunger pauses when no player is within 128 blocks | crops only grow within that distance; read in Minecraft's own code |
| 2026-12-23 | Fields are added when a village's layout is decided: wrap `Structure.generate`, add a piece to the finished start | trial 1.2: 3 villages (2 plains, 1 cypress), 27 farmland each, no column hanging or buried, 55 of 63 columns in distant terrain. The other village types are checked in step 5 |
| 2026-12-23 | A villager is sent to buy by a behaviour added to vanilla's core package | trial 1.2: two farmers walked 22 blocks, bought after about 155 ticks and went back to work; 210 and 292 ticks with both ServerCore slowdowns on |
| 2026-12-23 | Trades are refused in `Villager.startTrading` and repriced at the end of `updateSpecialPrices`; an empty offer is set out of stock | trial 1.2: all 23 professions with trades obey. Not villagers, so not covered: the wandering trader, wandering gardener and wandering winemaker |
| 2026-12-23 | A village's containers are noted when their chunk is generated (`ServerChunkEvents.CHUNK_GENERATE`) | trial 1.2: 71 of 71, 33 of 33 and 44 of 44 noted; a chest placed later is not. Loot tables alone miss some (41, 25, 33). Villages generated before the mod was installed have no such note |
| 2026-12-23 | Which goods are food is a data list, not only Minecraft's food property | trial 1.2: the cheesemaker sells nothing with that property |
| 2026-12-23 | A villager's bed and job are read from its own memory once a second, not caught where vanilla hands them out | vanilla does that in four places and other mods can add more; two lookups a second per villager |
| 2026-12-23 | Village structures are listed in a structure tag, `#commonwealth:village`, not in files of our own | the game reads it, data packs can add to it, entries of missing mods are skipped |
| 2026-12-23 | A generated village grows with claimed beds too, by up to 48 blocks | otherwise a bed just outside would start a second village at its edge |
| 2026-12-23 | One block of water between plots does not split a field | nearly every farm has a channel through it |
| 2026-12-23 | A sign keeps land private within 2 blocks; signs generated with the village don't count | it then works on the outside of a fence, and a village's own decoration doesn't lock its land |
| 2026-12-23 | At least half of a pen's floor is earth | in a real pack village 27 of 30 closed spaces with a gate were rooms, balconies and attics |
| 2026-12-24 | Village time also needs the centre to be where creatures move, not only a player within 128 blocks | with a short simulation distance villagers would get hungry while unable to walk |
| 2026-12-24 | Only villages somebody built are forgotten: a day without residents, bed or job block | a generated village's land and containers are still its own |
| 2026-12-24 | The first land scan after a server start may go over 1 ms (worst 4.6 ms on 2 cores) | once per start; the same scan later stays under 0.5 ms |
