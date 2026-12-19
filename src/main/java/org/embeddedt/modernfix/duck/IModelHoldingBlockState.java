package org.embeddedt.modernfix.duck;

//? if <26.1 {
import net.minecraft.client.resources.model.BakedModel;

public interface IModelHoldingBlockState {
    BakedModel mfix$getModel();
    void mfix$setModel(BakedModel model);
}
//?} else {
/*import net.minecraft.client.renderer.block.dispatch.BlockStateModel;

public interface IModelHoldingBlockState {
    BlockStateModel mfix$getModel();
    void mfix$setModel(BlockStateModel model);
}
*///?}
