//? if forge {
package org.embeddedt.modernfix.common.mixin.perf.dynamic_resources;

import com.google.common.base.Stopwatch;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoader;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import org.embeddedt.modernfix.ModernFix;
import org.embeddedt.modernfix.dynamicresources.DynamicBakedModelProvider;
import org.embeddedt.modernfix.forge.dynresources.ModelBakeEventHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.Comparator;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Mixin(ForgeHooksClient.class)
public class ForgeHooksClientMixin {
    /**
     * Generate a more realistic keySet that contains every item and block model location, to help with mod compat.
     */
    @Redirect(method = "onModifyBakingResult", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/fml/ModLoader;postEvent(Lnet/minecraftforge/eventbus/api/Event;)V"), remap = false)
    private static void postNamespacedKeySetEvent(ModLoader loader, Event event) {
        if(!ModLoader.isLoadingStateValid())
            return;
        ModelEvent.ModifyBakingResult bakeEvent = ((ModelEvent.ModifyBakingResult)event);
        Stopwatch globalTimer = Stopwatch.createStarted();
        Stopwatch selfTimer = Stopwatch.createStarted();
        ModelBakeEventHelper helper = new ModelBakeEventHelper(bakeEvent.getModels());
        selfTimer.stop();
        Method acceptEv = ObfuscationReflectionHelper.findMethod(ModContainer.class, "acceptEvent", Event.class);
        Map<String, Stopwatch> times = new Object2ObjectOpenHashMap<>();
        times.put("modernfix", selfTimer);
        // Must follow the dependency-sorted order ModLoader.postEvent uses; mods rely on ordering="AFTER" to see
        // (and wrap) models that other mods replaced in this event.
        ModList.get().forEachModInOrder(mc -> {
            String id = mc.getModId();
            Map<ResourceLocation, BakedModel> newRegistry = helper.wrapRegistry(id);
            ModelEvent.ModifyBakingResult postedEvent = new ModelEvent.ModifyBakingResult(newRegistry, bakeEvent.getModelBakery());
            Stopwatch timer = times.computeIfAbsent(id, $ -> Stopwatch.createUnstarted());
            timer.start();
            try {
                acceptEv.invoke(mc, postedEvent);
            } catch(ReflectiveOperationException e) {
                e.printStackTrace();
            }
            timer.stop();
        });
        globalTimer.stop();
        if (globalTimer.elapsed(TimeUnit.SECONDS) >= 1) {
            ModernFix.LOGGER.warn("Posting dynamic ModelEvent.ModifyBakingResult to mods took {}, breakdown below:", globalTimer);
            times.entrySet().stream()
                    .sorted(Comparator.<Map.Entry<String, Stopwatch>, Duration>comparing(e -> e.getValue().elapsed()).reversed())
                    .filter(e -> e.getValue().elapsed(TimeUnit.MILLISECONDS) > 50)
                    .forEach(entry -> {
                        ModernFix.LOGGER.warn("    {}: {}", entry.getKey(), entry.getValue().toString());
                    });
        }
        if (bakeEvent.getModels() instanceof DynamicBakedModelProvider dynamicProvider) {
            dynamicProvider.dumpStats();
        }
    }

    /**
     * Post a separate BakingCompleted event per mod so they (a) see the wrapped registry and (b) are not able to
     * break other mods by trying to modify the event object (see https://github.com/embeddedt/ModernFix/issues/610
     * for an example).
     */
    @Redirect(method = "onModelBake", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/fml/ModLoader;postEvent(Lnet/minecraftforge/eventbus/api/Event;)V"), remap = false)
    private static void postNamespacedKeySetBakingCompletedEvent(ModLoader loader, Event event) {
        if(!ModLoader.isLoadingStateValid())
            return;
        ModelEvent.BakingCompleted bakeEvent = ((ModelEvent.BakingCompleted)event);
        ModelManager modelManager = bakeEvent.getModelManager();
        ModelBakeEventHelper helper = new ModelBakeEventHelper(bakeEvent.getModels());
        Method acceptEv = ObfuscationReflectionHelper.findMethod(ModContainer.class, "acceptEvent", Event.class);
        ModList.get().forEachModInOrder(mc -> {
            Map<ResourceLocation, BakedModel> newRegistry = helper.wrapRegistry(mc.getModId());
            ModelEvent.BakingCompleted postedEvent = new ModelEvent.BakingCompleted(modelManager, newRegistry, bakeEvent.getModelBakery());
            try {
                acceptEv.invoke(mc, postedEvent);
            } catch(ReflectiveOperationException e) {
                e.printStackTrace();
            }
        });
    }
}
//?}
