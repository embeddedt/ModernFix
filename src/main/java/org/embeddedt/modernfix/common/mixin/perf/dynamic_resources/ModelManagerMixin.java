package org.embeddedt.modernfix.common.mixin.perf.dynamic_resources;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.resources.model.AtlasSet;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.embeddedt.modernfix.ModernFix;
import org.embeddedt.modernfix.annotation.ClientOnlyMixin;
import org.embeddedt.modernfix.duck.IExtendedModelBakery;
import org.embeddedt.modernfix.util.CacheUtil;
import org.embeddedt.modernfix.util.LambdaMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.BufferedReader;
import java.io.EOFException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.stream.Collectors;
//? if neoforge {
/*import net.minecraft.client.resources.model.BlockStateModelLoader;
import org.embeddedt.modernfix.duck.IExtendedModelManager;
*///?}

@Mixin(ModelManager.class)
@ClientOnlyMixin
//? if forge {
public class ModelManagerMixin {
    @Shadow private Map<ResourceLocation, BakedModel> bakedRegistry;
//?} else {
/*public class ModelManagerMixin implements IExtendedModelManager {
    @Shadow private Map<ResourceLocation, BakedModel> bakedRegistry;

    @Unique
    private Runnable tickHandler = () -> {};
*///?}

    @Inject(method = "<init>", at = @At("RETURN"))
    private void injectDummyBakedRegistry(CallbackInfo ci) {
        if(this.bakedRegistry == null) {
            this.bakedRegistry = new HashMap<>();
        }
    }

    @ModifyArg(method = "loadBlockModels", at = @At(value = "INVOKE", target = "Ljava/util/concurrent/CompletableFuture;thenCompose(Ljava/util/function/Function;)Ljava/util/concurrent/CompletableFuture;", ordinal = 0), index = 0)
    private static Function<Map<ResourceLocation, Resource>, ? extends CompletionStage<Map<ResourceLocation, BlockModel>>> deferBlockModelLoad(Function<Map<ResourceLocation, Resource>, ? extends CompletionStage<Map<ResourceLocation, BlockModel>>> fn, @Local(ordinal = 0, argsOnly = true) ResourceManager manager) {
        return resourceMap -> {
            var resourceMapSnapshot = Map.copyOf(resourceMap);
            var fallbackModel = BlockModel.fromString(ModelBakery.MISSING_MODEL_MESH);
            var cache = CacheUtil.<ResourceLocation, BlockModel>simpleCacheForLambda(location -> loadSingleBlockModel(manager, resourceMapSnapshot, location, fallbackModel), 100L);
            return CompletableFuture.completedFuture(Maps.asMap(resourceMapSnapshot.keySet(), location -> cache.getUnchecked(location)));
        };
    }

    @Redirect(method = "reload", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/ModelManager;loadBlockStates(Lnet/minecraft/server/packs/resources/ResourceManager;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;"))
    //? if forge {
    private CompletableFuture<Map<ResourceLocation, List<ModelBakery.LoadedJson>>> deferBlockStateLoad(ResourceManager manager, Executor executor) {
        var cache = CacheUtil.<ResourceLocation, List<ModelBakery.LoadedJson>>simpleCacheForLambda(location -> loadSingleBlockState(manager, location), 100L);
        return CompletableFuture.completedFuture(new LambdaMap<>(location -> cache.getUnchecked(location)));
    //?} else {
    /*private CompletableFuture<Map<ResourceLocation, List<BlockStateModelLoader.LoadedJson>>> deferBlockStateLoad(ResourceManager manager, Executor executor) {
        var cache = CacheUtil.<ResourceLocation, List<BlockStateModelLoader.LoadedJson>>simpleCacheForLambda(location -> loadSingleBlockState(manager, location), 100L);
        var blockStateKeys = Set.copyOf(BlockStateModelLoader.BLOCKSTATE_LISTER.listMatchingResourceStacks(manager).keySet());
        return CompletableFuture.completedFuture(Maps.asMap(blockStateKeys, location -> cache.getUnchecked(location)));
    *///?}
    }

    @Redirect(method = "loadModels", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/StateDefinition;getPossibleStates()Lcom/google/common/collect/ImmutableList;"))
    private ImmutableList<BlockState> skipCollection(StateDefinition<Block, BlockState> definition) {
        return ImmutableList.of();
    }

    private static BlockModel parseResource(Resource resource, ResourceLocation location, BlockModel fallbackModel) {
        try {
            try (var stream = resource.open()) {
                if (stream.available() == 0) {
                    return null; // nothing to read
                }
                BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
                return BlockModel.fromStream(reader);
            }
        } catch (Exception e) {
            ModernFix.LOGGER.error("Couldn't load model {}, substituting missing", location, e);
            return fallbackModel;
        }
    }

    private static BlockModel loadSingleBlockModel(ResourceManager manager, Map<ResourceLocation, Resource> resourceMap, ResourceLocation location, BlockModel fallbackModel) {
        Resource resource = resourceMap.get(location);
        if(resource == null) {
            return null;
        }
        BlockModel model = parseResource(resource, location, fallbackModel);
        if (model == null) {
            // Fall back to using the resource manager itself if reading from the stream fails, as sometimes mods hand
            // out single-use streams:
            // https://github.com/team-abnormals/blueprint/blob/73ef82e4922a50f5a14bcc920b3e7e5a8f915304/src/main/java/com/teamabnormals/blueprint/common/remolder/data/MoldingTypes.java#L99-L101
            var fallbackResource = manager.getResource(location);
            if (fallbackResource.isPresent()) {
                model = parseResource(fallbackResource.get(), location, fallbackModel);
            }
        }
        return model != null ? model : fallbackModel;
    }

    //? if forge {
    private List<ModelBakery.LoadedJson> loadSingleBlockState(ResourceManager manager, ResourceLocation location) {
        return manager.getResourceStack(location).stream().map(resource -> {
            try (BufferedReader reader = resource.openAsReader()) {
                return new ModelBakery.LoadedJson(resource.sourcePackId(), GsonHelper.parse(reader));
    //?} else {
    /*private List<BlockStateModelLoader.LoadedJson> loadSingleBlockState(ResourceManager manager, ResourceLocation location) {
        return manager.getResourceStack(location).stream().map(resource -> {
            try (BufferedReader reader = resource.openAsReader()) {
                return new BlockStateModelLoader.LoadedJson(resource.sourcePackId(), GsonHelper.parse(reader));
    *///?}
            } catch(Exception e) {
                ModernFix.LOGGER.error("Couldn't load blockstate {} from pack {}", location, resource.sourcePackId(), e);
                return null;
            }
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }
    //? if forge {
}
    //?} else {
    /*@Inject(method = "loadModels", at = @At("RETURN"))
    private void storeTicker(ProfilerFiller profilerFiller, Map<ResourceLocation, AtlasSet.StitchResult> map, ModelBakery modelBakery, CallbackInfoReturnable<?> cir) {
        tickHandler = ((IExtendedModelBakery)modelBakery)::mfix$tick;
    }

    @Inject(method = "apply", at = @At("RETURN"))
    private void freezeBakery(@Coerce Object reloadState, ProfilerFiller profilerFiller, CallbackInfo ci, @Local(ordinal = 0) ModelBakery bakery) {
        ((IExtendedModelBakery)bakery).mfix$finishLoading();
    }

    @Override
    public void mfix$tick() {
        tickHandler.run();
    }
}
    *///?}
