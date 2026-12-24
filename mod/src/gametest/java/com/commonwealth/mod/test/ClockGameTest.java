package com.commonwealth.mod.test;

import com.commonwealth.core.VillageClock;
import com.commonwealth.mod.command.CommonwealthCommand;
import com.commonwealth.mod.village.Village;
import com.commonwealth.mod.village.Villages;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

/** Milestone 1.6. Each test is alone in its batch: they share one list of villages and one clock. */
public final class ClockGameTest implements FabricGameTest {
    private static Villager villager(GameTestHelper h, BlockPos home) {
        Villager v = EntityType.VILLAGER.create(h.getLevel());
        v.moveTo(home.getX() + .5, home.getY(), home.getZ() + .5);
        v.getBrain().setMemory(MemoryModuleType.HOME, GlobalPos.of(h.getLevel().dimension(), home));
        return v;
    }

    private static Villages fresh(GameTestHelper h) {
        TestPlayers.leaveAll(h.getLevel());
        Villages all = Villages.of(h.getLevel());
        all.all().forEach(all::forget);
        return all;
    }

    private static List<BlockPos> left(GameTestHelper h, Village v) {
        return h.getLevel().getPoiManager().getInSquare(t -> true, v.centre(), v.area().span(), PoiManager.Occupancy.ANY).map(PoiRecord::getPos).toList();
    }

    private static void stand(ServerPlayer p, GameTestHelper h, Village v, int blocksAway) {
        p.teleportTo(h.getLevel(), v.centre().getX() + blocksAway, 200, v.centre().getZ(), 0, 0);
        h.getLevel().getChunkSource().move(p);      // a real client's answer does this; without it no chunk loads around the player
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "clock_range", timeoutTicks = 600)
    public void theClockRunsOnlyWithAPlayerNear(GameTestHelper h) {
        Villages all = fresh(h);
        BlockPos home = h.absolutePos(new BlockPos(3, 2, 3));
        all.update(villager(h, home));
        Village v = all.at(home);
        long[] at = new long[1];
        ServerPlayer[] p = new ServerPlayer[1];
        h.startSequence().thenIdle(45).thenExecute(() -> {
                    h.assertTrue(v.clock().time() == 0, "it ran with nobody there: " + v.clock().time());
                    p[0] = TestPlayers.join(h, GameType.CREATIVE);
                    stand(p[0], h, v, 127);
                }).thenIdle(100).thenExecute(() -> {
                    at[0] = v.clock().time();
                    h.assertTrue(at[0] >= 80 && at[0] <= 120, "100 ticks at 127 blocks gave " + at[0]);
                    h.assertTrue(CommonwealthCommand.report(h.getLevel(), home).get(1).equals("Awake, day 1"), "report");
                    stand(p[0], h, v, 129);
                }).thenIdle(60).thenExecute(() -> {
                    h.assertTrue(v.clock().time() == at[0], "it ran at 129 blocks");
                    h.assertTrue(CommonwealthCommand.report(h.getLevel(), home).get(1).equals("Asleep, day 1"), "report");
                    stand(p[0], h, v, 127);
                }).thenIdle(40).thenExecute(() -> {
                    long now = v.clock().time() - at[0];
                    h.assertTrue(now >= 20 && now <= 60, "time away was caught up: " + now);
                    at[0] = v.clock().time();
                    all.ticker().speed(10);
                }).thenIdle(40).thenExecute(() -> {
                    long now = v.clock().time() - at[0];
                    all.ticker().speed(1);
                    h.assertTrue(now >= 200 && now <= 600, "ten times as fast gave " + now + " in 40 ticks");
                    at[0] = v.clock().time();
                    p[0].setGameMode(GameType.SPECTATOR);
                }).thenIdle(40).thenExecute(() -> {
                    h.assertTrue(v.clock().time() == at[0], "a spectator woke it");
                    TestPlayers.leave(p[0]);
                    Village again = Villages.load(all.save(new CompoundTag(), h.getLevel().registryAccess()), h.getLevel().registryAccess()).at(home);
                    h.assertTrue(again.clock().time() == at[0], "the clock was not saved");
                }).thenSucceed();
    }

    /** Far from the test's own chunks, which are always active. */
    @GameTest(template = EMPTY_STRUCTURE, batch = "clock_distance", timeoutTicks = 6000)
    public void aVillageWhereNobodyCanMoveSleeps(GameTestHelper h) {
        Villages all = fresh(h);
        BlockPos home = h.absolutePos(new BlockPos(3, 2, 3)).offset(5000, 0, 0);
        all.update(villager(h, home));
        Village v = all.at(home);
        var players = h.getLevel().getServer().getPlayerList();
        int before = players.getSimulationDistance(), seen = players.getViewDistance();
        long[] at = new long[1];
        ServerPlayer[] p = new ServerPlayer[1];
        h.startSequence().thenExecute(() -> {
                    players.setViewDistance(10);
                    players.setSimulationDistance(3);
                    p[0] = TestPlayers.join(h, GameType.CREATIVE);
                    stand(p[0], h, v, 100);
                }).thenWaitUntil(() -> h.assertTrue(h.getLevel().isLoaded(v.centre()), "its centre never loaded"))
                .thenIdle(60).thenExecute(() -> {
                    at[0] = v.clock().time();
                    h.assertTrue(h.getLevel().isLoaded(v.centre()), "its centre was unloaded");
                    players.setSimulationDistance(10);
                    h.assertTrue(at[0] == 0, "time passed where villagers stand still: " + at[0]);
                }).thenWaitUntil(() -> h.assertTrue(v.clock().time() > 0, "it never woke up"))
                .thenExecute(() -> { players.setSimulationDistance(before); players.setViewDistance(seen); TestPlayers.leave(p[0]); }).thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "clock_forget")
    public void aVillageWithNothingLeftIsForgottenAfterADay(GameTestHelper h) {
        Villages all = fresh(h);
        BlockPos home = h.absolutePos(new BlockPos(3, 2, 3)), bench = new BlockPos(5, 2, 5);
        Villager w = villager(h, home);
        all.update(w);
        Village v = all.at(home);
        // other tests left beds and job blocks on its land
        for (BlockPos p : left(h, v)) h.getLevel().setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
        h.setBlock(bench, Blocks.COMPOSTER);
        h.assertTrue(left(h, v).equals(List.of(h.absolutePos(bench))), "on its land: " + left(h, v));
        all.ticker().advance(h.getLevel(), v, 3);
        h.assertTrue(all.all().contains(v) && v.clock().day() == 4, "it has a resident; day " + v.clock().day());
        all.leave(w.getUUID());
        all.ticker().advance(h.getLevel(), v, 3);
        h.assertTrue(all.all().contains(v), "a job block still stands there");
        CompoundTag saved = all.save(new CompoundTag(), h.getLevel().registryAccess());
        h.assertTrue(Villages.load(saved, h.getLevel().registryAccess()).save(new CompoundTag(), h.getLevel().registryAccess()).equals(saved), "a restart forgets how long it has been empty");
        h.setBlock(bench, Blocks.AIR);
        all.ticker().advance(h.getLevel(), v, 2);
        h.assertTrue(!all.all().contains(v), "nothing is left of it");
        h.assertTrue(v.clock().time() <= 8L * VillageClock.DAY, "a forgotten village lived on");
        h.succeed();
    }
}
