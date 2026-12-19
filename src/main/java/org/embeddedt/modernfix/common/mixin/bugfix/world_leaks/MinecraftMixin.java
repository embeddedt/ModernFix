package org.embeddedt.modernfix.common.mixin.bugfix.world_leaks;

//~ if neoforge 'clearLevel(Lnet/minecraft/client/gui/screens/Screen;)V' -> 'disconnect(Lnet/minecraft/client/gui/screens/Screen;Z)V' as _
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.lighting.LevelLightEngine;
import org.embeddedt.modernfix.ModernFix;
import org.embeddedt.modernfix.annotation.ClientOnlyMixin;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.atomic.AtomicReferenceArray;

@Mixin(Minecraft.class)
@ClientOnlyMixin
public class MinecraftMixin {
    @Shadow @Nullable public ClientLevel level;

    /**
     * To mitigate the effect of leaked client worlds, clear most of the data structures that waste memory.
     */
    //? if <26.1
    @Inject(method = "clearLevel(Lnet/minecraft/client/gui/screens/Screen;)V", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD, target = "Lnet/minecraft/client/Minecraft;level:Lnet/minecraft/client/multiplayer/ClientLevel;"))
    //? else
    //@Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;ZZ)V", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD, target = "Lnet/minecraft/client/Minecraft;level:Lnet/minecraft/client/multiplayer/ClientLevel;"))
    private void clearLevelDataForLeaks(CallbackInfo ci) {
        if(this.level != null) {
            try {
                AtomicReferenceArray<LevelChunk> chunks = this.level.getChunkSource().storage.chunks;
                for(int i = 0; i < chunks.length(); i++) {
                    chunks.set(i, null);
                }
                this.level.getChunkSource().lightEngine = new LevelLightEngine(this.level.getChunkSource(), false, false);
                // clear BE list otherwise they will hold chunks
                this.level.blockEntityTickers.clear();
            } catch(RuntimeException e) {
                ModernFix.LOGGER.error("Exception clearing level data", e);
            }
        }
    }
}
