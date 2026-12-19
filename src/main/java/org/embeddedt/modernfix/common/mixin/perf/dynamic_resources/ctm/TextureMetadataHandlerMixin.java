package org.embeddedt.modernfix.common.mixin.perf.dynamic_resources.ctm;

import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Pair;
import net.minecraft.client.resources.model.*;
import net.minecraft.resources.ResourceLocation;
import org.embeddedt.modernfix.ModernFixClient;
import org.embeddedt.modernfix.annotation.ClientOnlyMixin;
import org.embeddedt.modernfix.annotation.RequiresMod;
import org.embeddedt.modernfix.api.entrypoint.ModernFixClientIntegration;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import team.chisel.ctm.CTM;
import team.chisel.ctm.api.model.IModelCTM;
import team.chisel.ctm.client.model.AbstractCTMBakedModel;
import team.chisel.ctm.client.model.ModelCTM;
import team.chisel.ctm.client.texture.IMetadataSectionCTM;
import team.chisel.ctm.client.util.ResourceUtil;
import team.chisel.ctm.client.util.TextureMetadataHandler;

import javax.annotation.Nonnull;
import java.io.IOException;
import java.util.*;
//? if forge {
import java.util.function.Function;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.embeddedt.modernfix.forge.dynresources.IModelBakerImpl;
//?}

@Mixin(TextureMetadataHandler.class)
@RequiresMod("ctm")
@ClientOnlyMixin
public abstract class TextureMetadataHandlerMixin implements ModernFixClientIntegration {

    @Shadow(remap = false) @Nonnull protected abstract BakedModel wrap(UnbakedModel model, BakedModel object) throws IOException;

    @Shadow(remap = false) @Final private Multimap<ResourceLocation, Material> scrapedTextures;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void subscribeDynamic(CallbackInfo ci) {
        ModernFixClient.CLIENT_INTEGRATIONS.add(this);
    }

    //? if forge
    @Inject(method = { "onModelBake(Lnet/minecraftforge/client/event/ModelEvent$ModifyBakingResult;)V", "onModelBake(Lnet/minecraftforge/client/event/ModelEvent$BakingCompleted;)V" }, at = @At("HEAD"), cancellable = true, remap = false)
    //? else
    //@Inject(method = { "onModelBake(Lnet/minecraftforge/client/event/ModelEvent$BakingCompleted;)V", "onModelBake(Lnet/minecraftforge/client/event/ModelEvent$ModifyBakingResult;)V" }, at = @At("HEAD"), cancellable = true, remap = false)
    private void noIteration(CallbackInfo ci) {
        ci.cancel();
    }

    @Override
    //? if forge {
    public BakedModel onBakedModelLoad(ResourceLocation rl, UnbakedModel rootModel, BakedModel baked, ModelState state, ModelBakery bakery, Function<Material, TextureAtlasSprite> textureGetter) {
        if (rl instanceof ModelResourceLocation && !(baked instanceof AbstractCTMBakedModel) && !baked.isCustomRenderer()) {
            Deque<ResourceLocation> dependencies = new ArrayDeque<>();
            Set<ResourceLocation> seenModels = new HashSet<>();
            dependencies.push(rl);
            seenModels.add(rl);
    //?} else {
    /*public BakedModel onBakedModelLoad(ModelResourceLocation mrl, UnbakedModel rootModel, BakedModel baked, ModelState state, ModelBakery bakery, ModelBakery.TextureGetter getter) {
        if (!(baked instanceof AbstractCTMBakedModel) && !baked.isCustomRenderer()) {
            Deque<ResourceLocation> dependencies = new ArrayDeque<>();
            Set<ResourceLocation> seenModels = new HashSet<>();
            dependencies.push(mrl.id());
            seenModels.add(mrl.id());
    *///?}
            boolean shouldWrap = false;
            Set<Pair<String, String>> errors = new HashSet<>();
            // Breadth-first loop through dependencies, exiting as soon as a CTM texture is found, and skipping duplicates/cycles
            while (!shouldWrap && !dependencies.isEmpty()) {
                ResourceLocation dep = dependencies.pop();
                UnbakedModel model;
                try {
                    //? if forge
                    model = dep == rl ? rootModel : bakery.getModel(dep);
                    //? else
                    //model = dep == mrl.id() ? rootModel : bakery.getModel(dep);
                } catch (Exception e) {
                    continue;
                }

                Collection<Material> textures = Sets.newHashSet(scrapedTextures.get(dep));
                Collection<ResourceLocation> newDependencies = model.getDependencies();
                for (Material tex : textures) {
                    IMetadataSectionCTM meta = null;
                    // Cache all dependent texture metadata
                    try {
                        meta = ResourceUtil.getMetadata(ResourceUtil.spriteToAbsolute(tex.texture())).orElse(null); // TODO, lazy
                    } catch (IOException e) {} // Fallthrough
                    if (meta != null) {
                        // At least one texture has CTM metadata, so we should wrap this model
                        shouldWrap = true;
                    }
                }

                for (ResourceLocation newDep : newDependencies) {
                    if (seenModels.add(newDep)) {
                        dependencies.push(newDep);
                    }
                }
            }
            if (shouldWrap) {
                try {
                    baked = wrap(rootModel, baked);
                    //? if forge {
                    handleInit(rl, baked, bakery, textureGetter);
                    dependencies.clear();
                } catch (IOException e) {
                    CTM.logger.error("Could not wrap model " + rl + ". Aborting...", e);
                    //?} else {
                    /*handleInit(mrl, baked, bakery, getter);
                    dependencies.clear();
                } catch (IOException e) {
                    CTM.logger.error("Could not wrap model " + mrl + ". Aborting...", e);
                    *///?}
                }
            }
        }
        return baked;
    }

    //? if forge
    private void handleInit(ResourceLocation key, BakedModel wrappedModel, ModelBakery bakery, Function<Material, TextureAtlasSprite> spriteGetter) {
    //? else
    //private void handleInit(ModelResourceLocation key, BakedModel wrappedModel, ModelBakery bakery, ModelBakery.TextureGetter spriteGetter) {
        if(wrappedModel instanceof AbstractCTMBakedModel baked) {
            IModelCTM var10 = baked.getModel();
            if (var10 instanceof ModelCTM ctmModel) {
                if (!ctmModel.isInitialized()) {
                    // Clear the baked cache as upstream CTM does
                    ((CTMModelBakeryAccessor)bakery).mfix$getBakedCache().clear();
                    //? if forge {
                    ModelBakery.ModelBakerImpl baker = bakery.new ModelBakerImpl(($, m) -> {
                        return spriteGetter.apply(m);
                    }, key);
                    // bypass bakedCache so that dependent models get re-baked and thus retrieve their sprites again
                    ((IModelBakerImpl)baker).mfix$ignoreCache();
                    ctmModel.bake(baker, spriteGetter, BlockModelRotation.X0_Y0, key);
                    //?} else {
                    /*ModelBakery.ModelBakerImpl baker = bakery.new ModelBakerImpl(spriteGetter, key);
                    ctmModel.bake(baker, m -> spriteGetter.get(key, m), BlockModelRotation.X0_Y0);
                    *///?}
                }
            }
        }
    }
}
