package com.commonwealth.mod.test;

import com.commonwealth.mod.Commonwealth;
import com.commonwealth.mod.village.Village;
import com.commonwealth.mod.village.Villages;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.storage.LevelResource;

/** Step 1's "done": a village built by hand is counted right in the full pack, and everything is the same after a restart. Log lines: PACK. */
final class PackStep1 {
    /** High up, so the ground doesn't matter. */
    static final BlockPos AT = new BlockPos(408, 200, 408);

    private PackStep1() {}

    /** Three beds, a composter, 20 plots around water with a sign, a pen of 16 blocks with two cows, three villagers. */
    static void build(ServerLevel l) {
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) l.setChunkForced((AT.getX() >> 4) + x, (AT.getZ() >> 4) + z, true);
        for (int x = 0; x < 24; x++) for (int z = 0; z < 24; z++) {
            put(l, x, 0, z, Blocks.GRASS_BLOCK);
            if (x == 0 || z == 0 || x == 23 || z == 23) for (int y = 1; y < 4; y++) put(l, x, y, z, Blocks.GLASS);
        }
        for (int i = 0; i < 3; i++) {
            var bed = Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
            l.setBlockAndUpdate(AT.offset(3 + 2 * i, 1, 2), bed.setValue(BedBlock.PART, BedPart.HEAD));
            l.setBlockAndUpdate(AT.offset(3 + 2 * i, 1, 3), bed.setValue(BedBlock.PART, BedPart.FOOT));
        }
        put(l, 12, 1, 3, Blocks.COMPOSTER);
        for (int x = 3; x < 10; x++) for (int z = 10; z < 13; z++) put(l, x, 0, z, z == 11 && x == 6 ? Blocks.WATER : Blocks.FARMLAND);
        put(l, 2, 1, 11, Blocks.OAK_SIGN);
        for (int x = 14; x < 20; x++) for (int z = 14; z < 20; z++) if (x == 14 || z == 14 || x == 19 || z == 19) put(l, x, 1, z, x == 16 && z == 14 ? Blocks.OAK_FENCE_GATE : Blocks.OAK_FENCE);
        for (int i = 0; i < 2; i++) EntityType.COW.spawn(l, AT.offset(16 + i, 1, 16), net.minecraft.world.entity.MobSpawnType.COMMAND);
        for (int i = 0; i < 3; i++) EntityType.VILLAGER.spawn(l, AT.offset(4 + 2 * i, 1, 6), net.minecraft.world.entity.MobSpawnType.COMMAND);
        TestPlayers.join(l, AT.offset(20, 1, 4), net.minecraft.world.level.GameType.CREATIVE);
    }

    private static void put(ServerLevel l, int x, int y, int z, Block b) { l.setBlockAndUpdate(AT.offset(x, y, z), b.defaultBlockState()); }

    /** The number of things wrong. */
    static int counted(ServerLevel l) {
        Village v = Villages.of(l).at(AT.offset(5, 1, 5));
        if (v == null) { Commonwealth.LOG.error("PACK BAD built village: none"); return 1; }
        var beds = Villages.of(l).beds(l, v);
        boolean ok = v.structure() == null && v.residents().size() == 3 && beds.total() == 3 && beds.free() == 0 && v.land().fields().size() == 1 && v.land().fields().getFirst().cells().size() == 20
                && v.land().fields().getFirst().isPrivate() && v.land().pens().size() == 1 && v.land().pens().getFirst().cells().size() == 16 && !v.land().pens().getFirst().isPrivate() && v.clock().time() > 0;
        Commonwealth.LOG.info("PACK {} village", ok ? "built" : "BAD built");
        command(l.getServer(), v);
        return ok ? 0 : 1;
    }

    /** What a player with cheats sees when typing it there. */
    static void command(MinecraftServer server, Village v) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withLevel(server.overworld()).withPosition(v.centre().getCenter()).withSource(new net.minecraft.commands.CommandSource() {
            @Override public void sendSystemMessage(net.minecraft.network.chat.Component c) { Commonwealth.LOG.info("PACK   > {}", c.getString()); }
            @Override public boolean acceptsSuccess() { return true; }
            @Override public boolean acceptsFailure() { return true; }
            @Override public boolean shouldInformAdmins() { return false; }
        }), "commonwealth");
    }

    /** Everything a restart must not change; the clock may run on. */
    private static List<String> facts(ServerLevel l) {
        return Villages.of(l).all().stream().map(v -> v.id() + "|" + v.structure() + "|" + v.area() + "|" + v.bell() + "|" + v.containers().size() + "|" + v.residents().stream().map(r -> r.id().toString()).sorted().toList()
                + "|" + v.land().pieces().stream().map(p -> p.id() + " " + p.kind() + " " + p.cells().size() + " " + p.isPrivate()).toList() + "|" + (v.clock().time() > 0)).toList();
    }

    private static Path file(MinecraftServer s) { return s.getWorldPath(LevelResource.ROOT).resolve("commonwealth_facts.txt"); }

    static void write(ServerLevel l) throws IOException { Files.write(file(l.getServer()), facts(l)); }

    static void afterRestart(MinecraftServer s) {
        s.execute(() -> {
            try {
                List<String> was = Files.readAllLines(file(s)), is = facts(s.overworld());
                Commonwealth.LOG.info("PACK {} restart: {} villages before, {} now", was.equals(is) ? "same after" : "BAD", was.size(), is.size());
                for (int i = 0; i < was.size(); i++) if (i >= is.size() || !was.get(i).equals(is.get(i))) Commonwealth.LOG.error("PACK   was {}\n  now {}", was.get(i), i < is.size() ? is.get(i) : "gone");
                Village v = Villages.of(s.overworld()).at(AT.offset(5, 1, 5));
                if (v != null) command(s, v);
            } catch (IOException e) { Commonwealth.LOG.error("PACK BAD restart", e); }
        });
    }

    /** What our hook adds to each block change on the server: a block that doesn't matter, inside a village. */
    static void blockChanges(ServerLevel l) {
        Village v = Villages.of(l).at(AT.offset(5, 1, 5));
        if (v == null) return;
        var work = Villages.of(l).landWork();
        BlockPos p = AT.offset(8, 5, 8);
        var a = Blocks.STONE.defaultBlockState();
        var b = Blocks.ANDESITE.defaultBlockState();
        long best = Long.MAX_VALUE;
        for (int round = 0; round < 10; round++) {
            long t = System.nanoTime();
            for (int i = 0; i < 100_000; i++) work.changed(p, a, b);
            best = Math.min(best, System.nanoTime() - t);
        }
        Commonwealth.LOG.info("PACK block change that doesn't matter: {} ns, with {} villages known", best / 100_000, Villages.of(l).all().size());
    }
}
