package org.embeddedt.modernfix.common.mixin.perf.compact_mojang_registries;

import com.mojang.serialization.Lifecycle;
import net.minecraft.core.MappedRegistry;
import net.minecraft.resources.ResourceKey;
import org.embeddedt.modernfix.annotation.IgnoreOutsideDev;
import org.embeddedt.modernfix.registry.LifecycleMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
//? if neoforge
//import net.minecraft.core.RegistrationInfo;

@Mixin(MappedRegistry.class)
@IgnoreOutsideDev
public abstract class MappedRegistryMixin<T> {
    @Shadow
    @Final
    @Mutable
    //? if forge
    private Map<T, Lifecycle> lifecycles;
    //? else
    //private Map<ResourceKey<T>, RegistrationInfo> registrationInfos;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void replaceStorage(CallbackInfo ci) {
        //? if forge
        this.lifecycles = new LifecycleMap<>();
        //? else
        //this.registrationInfos = new LifecycleMap<>();
    }
}
