//? if neoforge && <26.1 {
/*package org.embeddedt.modernfix.common.mixin.perf.dynamic_resources;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.BlockStateModelLoader;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.profiling.ProfilerFiller;
import org.embeddedt.modernfix.ModernFix;
import org.embeddedt.modernfix.ModernFixClient;
import org.embeddedt.modernfix.annotation.ClientOnlyMixin;
import org.embeddedt.modernfix.api.entrypoint.ModernFixClientIntegration;
import org.embeddedt.modernfix.duck.IBlockStateModelLoader;
import org.embeddedt.modernfix.duck.IExtendedModelBakery;
import org.embeddedt.modernfix.util.DynamicOverridableMap;
import org.embeddedt.modernfix.util.ForwardingInclDefaultsMap;
import org.embeddedt.modernfix.util.LRUMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;

@Mixin(ModelBakery.class)
@ClientOnlyMixin
public abstract class ModelBakeryMixin_NeoForge implements IExtendedModelBakery {
    @Unique
    private BlockStateModelLoader dynamicLoader;

    @Unique
    private final ReentrantLock modelBakeryLock = new ReentrantLock();

    @Unique
    private ModelBakery.TextureGetter textureGetter;

    @Unique
    private BakedModel bakedMissingModel;

    /^*
     * The actual storage behind {@link ModelBakeryMixin_NeoForge#topLevelModels}. That field is replaced with a forwarding
     * map which lazily loads models on {@code get}, so all internal code must use this field instead, to avoid
     * triggering (or recursing into) the lazy load.
     ^/
    @Unique
    private LRUMap<ModelResourceLocation, UnbakedModel> mfix$rawTopLevelModels;

    /^*
     * Locations currently being loaded on this thread. Mods (such as Additional Placements) may query
     * {@link ModelBakeryMixin_NeoForge#topLevelModels} from inside a blockstate definition load; if they ask for a location
     * that is already in flight, we have to report it as absent rather than recursing.
     ^/
    @Unique
    private final Set<ModelResourceLocation> mfix$inFlightModels = new HashSet<>();

    @Shadow abstract UnbakedModel getModel(ResourceLocation resourceLocation);

    @Shadow @Final private UnbakedModel missingModel;

    @Unique
    private static final boolean DEBUG_MODEL_LOADS = Boolean.getBoolean("modernfix.debugDynamicModelLoading");

    /^*
     * Bake a model using the provided texture getter and location. The model is stored in {@link ModelBakeryMixin_NeoForge#bakedTopLevelModels}.
     ^/
    @Shadow(aliases = "lambda$bakeModels$6") protected abstract void method_61072(ModelBakery.TextureGetter getter, ModelResourceLocation location, UnbakedModel model);

    @Shadow @Mutable @Final private Map<ModelResourceLocation, BakedModel> bakedTopLevelModels;
    @Shadow @Mutable @Final public Map<ModelResourceLocation, UnbakedModel> topLevelModels;
    @Shadow @Mutable @Final private Map<ResourceLocation, UnbakedModel> unbakedCache;
    @Shadow @Mutable @Final public Map<ModelBakery.BakedCacheKey, BakedModel> bakedCache;

    @Shadow protected abstract void loadItemModelAndDependencies(ResourceLocation resourceLocation);


    @Shadow @Final public static ModelResourceLocation MISSING_MODEL_VARIANT;

    @Shadow protected abstract void registerModelAndLoadDependencies(ModelResourceLocation modelLocation, UnbakedModel model);

    @Shadow
    @Final
    private Map<ResourceLocation, BlockModel> modelResources;
    @Shadow
    @Final
    public static FileToIdConverter MODEL_LISTER;
    private final Map<ModelResourceLocation, BakedModel> mfix$emulatedBakedRegistry = new DynamicOverridableMap<>(ModelResourceLocation.class, this::loadBakedModelDynamic);

    @Override
    public UnbakedModel mfix$loadUnbakedModelDynamic(ModelResourceLocation location) {
        if(location.equals(MISSING_MODEL_VARIANT)) {
            return missingModel;
        }
        modelBakeryLock.lock();
        try {
            UnbakedModel existing = this.mfix$rawTopLevelModels.get(location);
            if (existing != null) {
                return existing;
            }
            if(!this.mfix$inFlightModels.add(location)) {
                // Re-entrant request for a model we are already loading; we have nothing to hand out yet.
                return null;
            }
            try {
                if(DEBUG_MODEL_LOADS) {
                    ModernFix.LOGGER.info("Loading model {}", location);
                }
                if(location.variant().equals("inventory")) {
                    this.loadItemModelAndDependencies(location.id());
                } else if (location.variant().equals("fabric_resource") || location.variant().equals("standalone")) {
                    // Check that the model file will actually exist. Quark's tiny potato (and possibly other mods)
                    // rely on this to decide when to fall back to a default model.
                    if (!this.modelResources.containsKey(MODEL_LISTER.idToFile(location.id()))) {
                        return null;
                    }
                    UnbakedModel unbakedModel = this.getModel(location.id());
                    this.registerModelAndLoadDependencies(location, unbakedModel);
                } else {
                    ((IBlockStateModelLoader)dynamicLoader).loadSpecificBlock(location);
                }
                return this.mfix$rawTopLevelModels.getOrDefault(location, this.missingModel);
            } finally {
                this.mfix$inFlightModels.remove(location);
            }
        } finally {
            modelBakeryLock.unlock();
        }
    }

    @WrapMethod(method = "getModel")
    private UnbakedModel mfix$lockWhenGettingModel(ResourceLocation modelLocation, Operation<UnbakedModel> original) {
        modelBakeryLock.lock();
        try {
            return original.call(modelLocation);
        } finally {
            modelBakeryLock.unlock();
        }
    }

    @Override
    public UnbakedModel mfix$getMissingModel() {
        return missingModel;
    }

    @Unique
    private BakedModel loadBakedModelDynamic(ModelResourceLocation location) {
        if(location.equals(MISSING_MODEL_VARIANT)) {
            return bakedMissingModel;
        }
        BakedModel model;
        modelBakeryLock.lock();
        try {
            model = bakedTopLevelModels.get(location);
            if(model == null) {
                UnbakedModel prototype = mfix$loadUnbakedModelDynamic(location);
                if (prototype == null) {
                    // model legitimately should not exist
                    return null;
                }
                if(prototype == missingModel) {
                    model = bakedMissingModel;
                } else {
                    prototype.resolveParents(this::getModel);
                    if(DEBUG_MODEL_LOADS) {
                        ModernFix.LOGGER.info("Baking model {}", location);
                    }
                    this.method_61072(this.textureGetter, location, prototype);
                    model = bakedTopLevelModels.remove(location);
                    if(model == null) {
                        ModernFix.LOGGER.error("Failed to load model " + location);
                        model = bakedMissingModel;
                    }
                    for(ModernFixClientIntegration integration : ModernFixClient.CLIENT_INTEGRATIONS) {
                        try {
                            model = integration.onBakedModelLoad(location, prototype, model, BlockModelRotation.X0_Y0, (ModelBakery)(Object)this, this.textureGetter);
                        } catch (RuntimeException e) {
                            ModernFix.LOGGER.error("Exception encountered running dynamic resources integration", e);
                        }
                    }
                }
            }
        } finally {
            modelBakeryLock.unlock();
        }
        return model;
    }

    @ModifyExpressionValue(method = "<init>", at = @At(value = "CONSTANT", args = "stringValue=missing_model"))
    private String replaceBackingMaps(String original) {
        this.unbakedCache = new LRUMap<>(this.unbakedCache);
        this.bakedCache = new LRUMap<>(this.bakedCache);
        LRUMap<ModelResourceLocation, UnbakedModel> rawTopLevelModels = new LRUMap<>(this.topLevelModels);
        this.mfix$rawTopLevelModels = rawTopLevelModels;
        IExtendedModelBakery self = this;
        // Third-party code commonly reads this map directly to look up the model of some other blockstate, so give
        // it a view which loads on demand instead of one that only returns whatever happens to be cached.
        this.topLevelModels = new ForwardingInclDefaultsMap<ModelResourceLocation, UnbakedModel>() {
            @Override
            protected Map<ModelResourceLocation, UnbakedModel> delegate() {
                return rawTopLevelModels;
            }

            @Override
            public UnbakedModel get(Object key) {
                UnbakedModel model = rawTopLevelModels.get(key);
                if(model == null && key instanceof ModelResourceLocation mrl) {
                    self.mfix$loadUnbakedModelDynamic(mrl);
                    model = rawTopLevelModels.get(mrl);
                }
                return model;
            }

            @Override
            public UnbakedModel getOrDefault(Object key, UnbakedModel defaultValue) {
                UnbakedModel model = get(key);
                return model != null ? model : defaultValue;
            }
        };
        this.bakedTopLevelModels = new LRUMap<>(this.bakedTopLevelModels);
        return original;
    }

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/BlockStateModelLoader;loadAllBlockStates()V"))
    private void noInitialBlockStateLoad(BlockStateModelLoader instance, Operation<Void> original) {
        dynamicLoader = instance;
        original.call(instance);
    }

    @Redirect(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/DefaultedRegistry;keySet()Ljava/util/Set;"))
    private Set<?> skipLoadingItems(DefaultedRegistry instance) {
        return Collections.emptySet();
    }


    @Inject(method = "bakeModels", at = @At("HEAD"))
    private void storeTextureGetterAndBakeMissing(ModelBakery.TextureGetter textureGetter, CallbackInfo ci) {
        this.textureGetter = textureGetter;
        this.method_61072(textureGetter, MISSING_MODEL_VARIANT, Objects.requireNonNull(this.mfix$rawTopLevelModels.get(MISSING_MODEL_VARIANT)));
        this.bakedMissingModel = this.bakedTopLevelModels.get(MISSING_MODEL_VARIANT);
    }

    private boolean inInitialLoad = true;

    @Inject(method = "bakeModels", at = @At("RETURN"))
    private void onInitialBakeFinish(ModelBakery.TextureGetter textureGetter, CallbackInfo ci) {
        var permanentMRLs = new ObjectOpenHashSet<>(this.bakedTopLevelModels.keySet());
        ((LRUMap<ModelResourceLocation, BakedModel>)this.bakedTopLevelModels).setPermanentEntries(permanentMRLs);
        ModernFix.LOGGER.info("Dynamic model bakery initial baking finished, with {} permanent top level baked models", this.bakedTopLevelModels.size());
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void onInitialLoadFinish(BlockColors blockColors, ProfilerFiller profilerFiller, Map map, Map map2, CallbackInfo ci) {
        var permanentMRLs = new ObjectOpenHashSet<>(this.mfix$rawTopLevelModels.keySet());
        this.mfix$rawTopLevelModels.setPermanentEntries(permanentMRLs);
        ModernFix.LOGGER.info("Dynamic model bakery loading finished, with {} permanent top level models", this.mfix$rawTopLevelModels.size());
    }

    @Unique
    private int tickCount;

    @Unique
    private static final int MAXIMUM_CACHE_SIZE = 1000;

    private void runCleanup() {
        try {
            ((LRUMap<?, ?>)this.unbakedCache).dropEntriesToMeetSize(MAXIMUM_CACHE_SIZE);
        } catch(RuntimeException e) {
            throw new IllegalStateException("Exception dropping entries in unbaked cache", e);
        }
        try {
            ((LRUMap<?, ?>)this.bakedCache).dropEntriesToMeetSize(MAXIMUM_CACHE_SIZE);
        } catch(RuntimeException e) {
            throw new IllegalStateException("Exception dropping entries in baked cache", e);
        }
        try {
            this.mfix$rawTopLevelModels.dropEntriesToMeetSize(MAXIMUM_CACHE_SIZE);
        } catch(RuntimeException e) {
            throw new IllegalStateException("Exception dropping entries in top level models", e);
        }
        try {
            ((LRUMap<?, ?>)this.bakedTopLevelModels).dropEntriesToMeetSize(MAXIMUM_CACHE_SIZE);
        } catch(RuntimeException e) {
            throw new IllegalStateException("Exception dropping entries in baked top level models", e);
        }
    }

    @Override
    public void mfix$finishLoading() {
        inInitialLoad = false;
    }

    @Override
    public void mfix$tick() {
        if(inInitialLoad) {
            return;
        }
        tickCount++;
        if((tickCount % 200) == 0) {
            if(modelBakeryLock.tryLock()) {
                try {
                    runCleanup();
                } finally {
                    modelBakeryLock.unlock();
                }
            }
        }
    }

    /^*
     * @author embeddedt
     * @reason We provide a fake baked registry to the rest of Minecraft, that dynamically loads models.
     ^/
    @Overwrite
    public Map<ModelResourceLocation, BakedModel> getBakedTopLevelModels() {
        return this.mfix$emulatedBakedRegistry;
    }

    @Override
    public ReentrantLock mfix$getLock() {
        return this.modelBakeryLock;
    }
}
*///?}
