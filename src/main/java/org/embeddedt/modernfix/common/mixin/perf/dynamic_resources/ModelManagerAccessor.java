/*!stonecutter-disabled
package org.embeddedt.modernfix.common.mixin.perf.dynamic_resources;

import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.resources.ResourceLocation;
import org.embeddedt.modernfix.annotation.ClientOnlyMixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(ModelManager.class)
@ClientOnlyMixin
public interface ModelManagerAccessor {
    @Accessor("bakedItemStackModels")
    Map<ResourceLocation, ItemModel> mfix$getBakedItemModels();
}
*/