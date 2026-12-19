//? if neoforge {
/*package org.embeddedt.modernfix.common.mixin.feature.registry_event_progress;

import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoader;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.event.IModBusEvent;
import net.minecraftforge.fml.loading.progress.StartupNotificationManager;
import net.minecraftforge.registries.GameData;
import net.minecraftforge.registries.RegisterEvent;
import org.embeddedt.modernfix.annotation.ClientOnlyMixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = GameData.class, remap = false)
@ClientOnlyMixin
public class GameDataMixin_NeoForge {

    @Redirect(method = "postRegisterEvents", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/fml/ModLoader;postEventWrapContainerInModOrder(Lnet/minecraftforge/eventbus/api/Event;)V"))
    private static <T extends Event & IModBusEvent> void postWithProgressBar(T event) {
        if(ModLoader.hasErrors()) {
            return;
        }
        RegisterEvent registryEvent = (RegisterEvent)event;
        // We control phases ourselves so we can make a separate progress bar for each phase.
        //? if <26.1
        String registryName = registryEvent.getRegistryKey().location().toString();
        //? else
        //String registryName = registryEvent.getRegistryKey().identifier().toString();
        for(EventPriority phase : EventPriority.values()) {
            // FIXME need to use prepend rather than append for it to be visible for now
            var pb = StartupNotificationManager.prependProgressBar(registryName, ModList.get().size());
            try {
                ModList.get().forEachModInOrder(mc -> {
                    ModLoadingContext.get().setActiveContainer(mc);
                    pb.label(pb.name() + " - " + mc.getModInfo().getDisplayName());
                    pb.increment();
                    mc.acceptEvent(phase, event);
                    ModLoadingContext.get().setActiveContainer(null);
                });
            } finally {
                pb.complete();
            }
        }

    }
}
*///?}
