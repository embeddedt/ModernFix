package org.embeddedt.modernfix.common.mixin.core;

import net.minecraft.server.Bootstrap;
import org.slf4j.Logger;
import org.embeddedt.modernfix.util.TimeFormatter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.management.ManagementFactory;
//? if forge {
import net.minecraftforge.network.NetworkConstants;
import org.embeddedt.modernfix.forge.load.ModWorkManagerQueue;
//?}
//? if <26.1
import org.embeddedt.modernfix.forge.classloading.ManifestCompactor;
//? if >=26.1
//import org.embeddedt.modernfix.core.ModernFixMixinPlugin;

@Mixin(Bootstrap.class)
public class BootstrapMixin {
    @Shadow private static boolean isBootstrapped;

    @Shadow @Final private static Logger LOGGER;

    @Inject(method = "bootStrap", at = @At("HEAD"))
    private static void doModernFixBootstrap(CallbackInfo ci) {
        if(!isBootstrapped) {
            LOGGER.info("ModernFix reached bootstrap stage ({} after launch)", TimeFormatter.formatNanos(ManagementFactory.getRuntimeMXBean().getUptime() * 1000L * 1000L));
            //? if forge
            ModWorkManagerQueue.replace();
            //? if <26.1 {
            ManifestCompactor.compactManifests();
            //?} else {
            /*if (Boolean.getBoolean("modernfix.auditMixinsAtStart")) {
                ModernFixMixinPlugin.auditMixins();
            }
            *///?}
        }
    }

    //? if forge {
    /* for https://github.com/MinecraftForge/MinecraftForge/issues/9505 */
    @Inject(method = "bootStrap", at = @At("RETURN"))
    private static void doClassloadHack(CallbackInfo ci) {
        NetworkConstants.init();
    }
    //?}
}
