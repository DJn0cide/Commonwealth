package com.commonwealth.mod.test;

import com.commonwealth.mod.village.GeneratedVillages;
import com.commonwealth.mod.village.Village;
import com.commonwealth.mod.village.Villages;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;

/** Milestone 1.4. Each test is alone in its batch: they share one list of villages. */
public final class GeneratedVillageGameTest implements FabricGameTest {
    private static Villages fresh(GameTestHelper h) {
        Villages all = Villages.of(h.getLevel());
        all.all().forEach(all::forget);
        return all;
    }

    private static Structure plains(ServerLevel l) { return l.registryAccess().registryOrThrow(Registries.STRUCTURE).getOrThrow(BuiltinStructures.VILLAGE_PLAINS); }

    private static Villager sleeper(GameTestHelper h, BlockPos home) {
        Villager v = EntityType.VILLAGER.create(h.getLevel());
        v.moveTo(home.getX() + .5, home.getY(), home.getZ() + .5);
        v.getBrain().setMemory(MemoryModuleType.HOME, GlobalPos.of(h.getLevel().dimension(), home));
        return v;
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "generated_outline")
    public void aGeneratedVillageHasItsRealOutline(GameTestHelper h) {
        Villages all = fresh(h);
        ServerLevel l = h.getLevel();
        ChunkPos cp = new ChunkPos(h.absolutePos(BlockPos.ZERO).offset(3000, 0, 0));
        var source = l.getChunkSource();
        StructureStart start = plains(l).generate(l.registryAccess(), source.getGenerator(), source.getGenerator().getBiomeSource(), source.randomState(), l.getStructureManager(), 5L, cp, 0, l, b -> true);
        h.assertTrue(start.isValid(), "no layout");
        BoundingBox b = BoundingBox.encapsulatingBoxes(start.getPieces().stream().map(StructurePiece::getBoundingBox)::iterator).orElseThrow();
        BlockPos middle = start.getPieces().getFirst().getBoundingBox().getCenter();
        // a villager was quicker than we were and has started a village of its own there
        Villager early = sleeper(h, middle.offset(4, 0, 4));
        all.update(early);
        h.assertTrue(all.of(early.getUUID()).structure() == null, "that one is built, not generated");
        Village v = all.recognise(BuiltinStructures.VILLAGE_PLAINS.location(), start);
        h.assertTrue(all.recognise(BuiltinStructures.VILLAGE_PLAINS.location(), start) == v && all.all().equals(List.of(v)), "villages: " + all.all().size());
        all.update(early);
        h.assertTrue(all.of(early.getUUID()) == v, "the early villager was lost");
        h.assertTrue(all.at(new BlockPos(b.minX() - 16, 0, b.maxZ() + 16)) == v && all.at(new BlockPos(b.minX() - 17, 0, b.minZ())) == null, "area " + v.area() + " for " + b);
        h.assertTrue(v.centre().getX() == middle.getX() && v.centre().getZ() == middle.getZ(), "centre " + v.centre());
        // a bed just outside belongs to it
        Villager edge = sleeper(h, new BlockPos(b.maxX() + 30, 0, middle.getZ()));
        all.update(edge);
        h.assertTrue(all.of(edge.getUUID()) == v && all.all().size() == 1, "the bed at the edge");
        CompoundTag saved = all.save(new CompoundTag(), l.registryAccess());
        Villages back = Villages.load(saved, l.registryAccess());
        h.assertTrue(back.save(new CompoundTag(), l.registryAccess()).equals(saved) && back.all().getFirst().area().equals(v.area()), "not the same after loading");
        h.assertTrue(back.recognise(BuiltinStructures.VILLAGE_PLAINS.location(), start) == back.all().getFirst(), "after loading it is taken for a new one");
        // everybody left and there is no bed or job block: a built village would be forgotten
        for (Villager w : List.of(early, edge)) all.leave(w.getUUID());
        all.ticker().advance(l, v, 3);
        h.assertTrue(v.residents().isEmpty() && v.clock().day() == 4 && all.all().contains(v), "a generated village was forgotten");
        h.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "generated_chests")
    public void onlyChestsThatCameWithItAreOnTheList(GameTestHelper h) {
        Villages all = fresh(h);
        ServerLevel l = h.getLevel();
        // one house of a village, 7 x 7, around the test's corner; the chests stand where generation would have put them
        BlockPos corner = h.absolutePos(new BlockPos(0, 1, 0)), inside = corner.offset(2, 1, 2), beside = h.absolutePos(new BlockPos(7, 2, 7));
        var element = StructurePoolElement.single("minecraft:village/plains/houses/plains_small_house_1").apply(StructureTemplatePool.Projection.RIGID);
        BoundingBox box = new BoundingBox(corner.getX(), corner.getY(), corner.getZ(), corner.getX() + 5, corner.getY() + 5, corner.getZ() + 5);
        ChunkPos cp = new ChunkPos(corner);
        StructureStart start = new StructureStart(plains(l), cp, 0, new PiecesContainer(List.of(new PoolElementStructurePiece(l.getStructureManager(), element, corner, 1, Rotation.NONE, box, LiquidSettings.APPLY_WATERLOGGING))));
        l.getChunk(cp.x, cp.z).setStartForStructure(plains(l), start);
        for (BlockPos p : List.of(inside, beside)) {
            l.setBlockAndUpdate(p, Blocks.CHEST.defaultBlockState());
            l.getChunk(p).addReferenceForStructure(plains(l), cp.toLong());
        }
        BlockPos furnace = inside.above();
        l.setBlockAndUpdate(furnace, Blocks.BARREL.defaultBlockState());
        for (BlockPos p : List.of(inside, beside)) GeneratedVillages.generated(l, l.getChunkAt(p));
        Village v = all.at(inside);
        h.assertTrue(v != null && all.all().size() == 1, "not recognised");
        h.assertTrue(v.cameWithIt(inside) && v.cameWithIt(furnace), "the house's own containers are missing");
        h.assertFalse(v.cameWithIt(beside), "a chest beside the house, from something else");
        // the player's own chest in the very same place
        l.removeBlock(inside, false);
        ((BlockItem) Items.CHEST).place(new DirectionalPlaceContext(l, inside, Direction.DOWN, new ItemStack(Items.CHEST), Direction.UP));
        h.assertTrue(l.getBlockState(inside).is(Blocks.CHEST), "the chest was not placed");
        h.assertFalse(v.cameWithIt(inside), "the player's own chest counts as the village's");
        h.assertTrue(Villages.load(all.save(new CompoundTag(), l.registryAccess()), l.registryAccess()).all().getFirst().containers().equals(v.containers()), "containers are lost on saving");
        l.getChunk(cp.x, cp.z).setStartForStructure(plains(l), StructureStart.INVALID_START);
        h.succeed();
    }
}
