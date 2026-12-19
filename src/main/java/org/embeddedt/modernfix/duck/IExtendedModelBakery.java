package org.embeddedt.modernfix.duck;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import java.util.concurrent.locks.ReentrantLock;

public interface IExtendedModelBakery {
    //? if forge {
    ImmutableList<BlockState> getBlockStatesForMRL(StateDefinition<Block, BlockState> stateDefinition, ModelResourceLocation location);
    BakedModel bakeDefault(ResourceLocation modelLocation, ModelState state);
    UnbakedModel mfix$getUnbakedMissingModel();
    void mfix$clearModels();
    //?} else {
    /*void mfix$tick();
    void mfix$finishLoading();
    UnbakedModel mfix$loadUnbakedModelDynamic(ModelResourceLocation location);
    UnbakedModel mfix$getMissingModel();
    ReentrantLock mfix$getLock();
    *///?}
}
