package com.commonwealth.mod.land;

import com.commonwealth.core.PenShape;
import com.commonwealth.mod.Commonwealth;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Which blocks matter for the land, and what they are to an animal. Server thread only. */
public final class LandBlocks {
    public enum Sort { NOTHING, FARMLAND, VINE, GATE, SIGN }

    public static final TagKey<Block> FARMLAND = TagKey.create(Registries.BLOCK, Commonwealth.id("farmland")), VINES = TagKey.create(Registries.BLOCK, Commonwealth.id("vines")),
            PEN_GROUND = TagKey.create(Registries.BLOCK, Commonwealth.id("pen_ground"));
    private static final Reference2ObjectOpenHashMap<BlockState, Sort> SORTS = new Reference2ObjectOpenHashMap<>();

    private LandBlocks() {}

    static void register() { CommonLifecycleEvents.TAGS_LOADED.register((registries, client) -> { if (!client) SORTS.clear(); }); }

    public static Sort sort(BlockState s) {
        if (s.isAir()) return Sort.NOTHING;
        Sort known = SORTS.get(s);
        if (known != null) return known;
        Sort sort = s.is(FARMLAND) ? Sort.FARMLAND : s.is(VINES) && planted(s) ? Sort.VINE : s.is(BlockTags.FENCE_GATES) || s.getBlock() instanceof FenceGateBlock ? Sort.GATE
                : s.is(BlockTags.ALL_SIGNS) ? Sort.SIGN : Sort.NOTHING;
        SORTS.put(s, sort);
        return sort;
    }

    /** Vinery's lattices carry the kind of grape growing on them; "none" is a bare one. */
    private static boolean planted(BlockState s) {
        for (Property<?> p : s.getProperties()) if (p.getName().equals("grape")) return !name(s, p).equals("none");
        return true;
    }

    private static <T extends Comparable<T>> String name(BlockState s, Property<T> p) { return p.getName(s.getValue(p)); }

    static PenShape.Block forAnimals(BlockGetter chunk, BlockPos p) {
        BlockState s = chunk.getBlockState(p);
        if (s.isAir()) return PenShape.Block.FREE;
        Block b = s.getBlock();
        if (b instanceof FenceBlock || b instanceof WallBlock || b instanceof FenceGateBlock || b instanceof DoorBlock || s.is(BlockTags.FENCES) || s.is(BlockTags.WALLS)) return PenShape.Block.BARRIER;
        if (!s.getFluidState().isEmpty()) return PenShape.Block.SOLID;      // they swim
        VoxelShape shape = s.getCollisionShape(chunk, p);
        double top = shape.isEmpty() ? 0 : shape.max(Direction.Axis.Y);
        return top <= .2 ? PenShape.Block.FREE : top > 1 ? PenShape.Block.BARRIER : PenShape.Block.SOLID;
    }

    static boolean isWater(BlockGetter chunk, BlockPos p) { return chunk.getFluidState(p).is(FluidTags.WATER); }
}
