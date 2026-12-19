package org.embeddedt.modernfix.common.mixin.perf.skip_enclosed_water_ticks;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.Shapes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
//? if >=26.1
//import net.minecraft.server.level.ServerLevel;

@Mixin(LevelChunk.class)
public class LevelChunkMixin {
    /**
     * @author embeddedt
     * @reason Cut expensive block lookups for the common cases of water sources that are enclosed on all sides and don't
     * change.
     */
    //? if <26.1 {
    @WrapWithCondition(method = "postProcessGeneration", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;tick(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"))
    private boolean mfix$skipEnclosedWater(FluidState state, Level level, BlockPos pos) {
        return !mfix$isEnclosedWaterSource(level, pos, state);
    }
    //?} else {
    /*@WrapWithCondition(method = "postProcessGeneration", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;tick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V"))
    private boolean mfix$skipEnclosedWater(FluidState state, ServerLevel level, BlockPos pos, BlockState blockState) {
        return !mfix$isEnclosedWaterSource(level, pos, state);
    }
    *///?}

    @Unique
    private static boolean mfix$isEnclosedWaterSource(Level level, BlockPos pos, FluidState state) {
        // Flowing water changes its own level when ticked, and other fluids may override how they spread.
        if (state.getType() != Fluids.WATER) {
            return false;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        cursor.setWithOffset(pos, Direction.DOWN);
        BlockState below = level.getBlockState(cursor);
        FluidState belowFluid = below.getFluidState();
        boolean belowRefuses = !belowFluid.canBeReplacedWith(level, cursor, Fluids.WATER, Direction.DOWN)
                && !belowFluid.canBeReplacedWith(level, cursor, Fluids.FLOWING_WATER, Direction.DOWN);
        // The source flows down unless the block below is full or its fluid refuses both things the water could
        // become there: a new source or falling water.
        if (!belowRefuses && !mfix$isFullBlock(level, cursor, below)) {
            return false;
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            cursor.setWithOffset(pos, direction);
            BlockState side = level.getBlockState(cursor);
            // The source spreads sideways into anything except another water source or a full block.
            if (side.getFluidState().getType() != Fluids.WATER && !mfix$isFullBlock(level, cursor, side)) {
                return false;
            }
        }
        return true;
    }

    @Unique
    private static boolean mfix$isFullBlock(Level level, BlockPos pos, BlockState state) {
        return state.getCollisionShape(level, pos) == Shapes.block();
    }
}
