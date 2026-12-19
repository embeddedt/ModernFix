package org.embeddedt.modernfix.common.mixin.perf.dedicated_reload_executor;

//~ if neoforge 'reloadResourcePacks(Z)' -> 'reloadResourcePacks(ZLnet/minecraft/client/Minecraft$GameLoadCookie;)' as _
import net.minecraft.client.Minecraft;
import org.embeddedt.modernfix.ModernFix;
import org.embeddedt.modernfix.annotation.ClientOnlyMixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
//? if <26.1
import java.util.concurrent.ExecutorService;
//? if >=26.1
//import net.minecraft.TracingExecutor;

@Mixin(Minecraft.class)
@ClientOnlyMixin
public class MinecraftMixin {
    //? if <26.1 {
    @Redirect(method = { "<init>", "reloadResourcePacks(Z)Ljava/util/concurrent/CompletableFuture;" }, at = @At(value = "INVOKE", target = "Lnet/minecraft/Util;backgroundExecutor()Ljava/util/concurrent/ExecutorService;", ordinal = 0))
    private ExecutorService getResourceReloadExecutor() {
        return ModernFix.resourceReloadExecutor();
    }
    //?} else {
    /*@Redirect(method = { "<init>", "reloadResourcePacks(Z)Ljava/util/concurrent/CompletableFuture;" }, at = @At(value = "INVOKE", target = "Lnet/minecraft/Util;backgroundExecutor()Lnet/minecraft/TracingExecutor;", ordinal = 0))
    private TracingExecutor getResourceReloadExecutor() {
        return ModernFix.resourceReloadExecutor();
    }
    *///?}
}
