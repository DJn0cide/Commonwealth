# Decisions

One line each: date, choice, reason. Not reopened without new facts. Decisions about how the mod plays are in the spec.

| Date | Decision | Why |
|---|---|---|
| 2026-12-23 | Named Commonwealth, id `commonwealth` (user) | free on Modrinth; two small NeoForge mods have similar names, neither runs on Fabric |
| 2026-12-23 | Spec approved, with its four server options (user) | |
| 2026-12-23 | Big steps to V1; only the current step is broken into milestones (user) | later steps profit from what earlier ones teach |
| 2026-12-23 | The village keeps the accounts, villagers act them out | cost, and ServerCore can slow villagers' own thinking (settings `lobotomize-villagers` and `activation-range`, both off by default) |
| 2026-12-23 | Hunger pauses when no player is within 128 blocks | crops only grow within that distance; read in Minecraft's own code |
