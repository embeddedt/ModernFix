package org.embeddedt.modernfix.common.mixin.feature.integrated_server_lockstep;

import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import org.embeddedt.modernfix.annotation.ClientOnlyMixin;
import org.embeddedt.modernfix.duck.ITickSyncedServer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
@ClientOnlyMixin
public class MinecraftMixin {
    @Shadow
    @Nullable
    private IntegratedServer singleplayerServer;

    @Inject(method = "tick", at = @At("TAIL"))
    private void mfix$releaseServerTick(CallbackInfo ci) {
        if (this.singleplayerServer instanceof ITickSyncedServer server) {
            server.mfix$onClientTick();
        }
    }
}
