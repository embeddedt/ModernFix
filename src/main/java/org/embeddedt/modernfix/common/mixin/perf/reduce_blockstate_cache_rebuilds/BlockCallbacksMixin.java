package org.embeddedt.modernfix.common.mixin.perf.reduce_blockstate_cache_rebuilds;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.embeddedt.modernfix.blockstate.BlockStateCacheHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if forge {
import net.minecraftforge.registries.IForgeRegistryInternal;
import net.minecraftforge.registries.RegistryManager;
//?}
//? if neoforge {
/*import com.google.common.collect.ImmutableList;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.state.StateDefinition;
*///?}

//? if forge
@Mixin(targets = { "net/minecraftforge/registries/GameData$BlockCallbacks" })
//? else
//@Mixin(targets = { "net/minecraftforge/registries/NeoForgeRegistryCallbacks$BlockCallbacks" })
public class BlockCallbacksMixin {
    //? if forge {
    @Redirect(method = "onBake", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;initCache()V"))
    private void skipCache(BlockState instance) {
    }
    //?} else {
    /*@Redirect(method = "onBake", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/StateDefinition;getPossibleStates()Lcom/google/common/collect/ImmutableList;", ordinal = 0))
    private ImmutableList<BlockState> skipCache(StateDefinition<Block, BlockState> definition) {
        // prevent initCache from being called on these blockstates
        return ImmutableList.of();
    }
    *///?}

    @Inject(method = "onBake", at = @At(value = "TAIL"), remap = false)
    //? if forge
    private void computeCaches(IForgeRegistryInternal<Block> owner, RegistryManager stage, CallbackInfo ci) {
    //? else
    //private void computeCaches(Registry<Block> registry, CallbackInfo ci) {
        BlockStateCacheHandler.invalidateCache();
    }
}
