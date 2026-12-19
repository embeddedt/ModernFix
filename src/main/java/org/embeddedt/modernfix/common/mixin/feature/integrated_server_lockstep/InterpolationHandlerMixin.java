/*!stonecutter-disabled
package org.embeddedt.modernfix.common.mixin.feature.integrated_server_lockstep;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InterpolationHandler;
import org.embeddedt.modernfix.annotation.ClientOnlyMixin;
import org.embeddedt.modernfix.duck.ITickSyncedServer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/^*
 * Only the client's entity movement packet handlers start interpolations, so this is where they take their length.
 ^/
@Mixin(InterpolationHandler.class)
@ClientOnlyMixin
public class InterpolationHandlerMixin {
    @Shadow
    @Final
    private Entity entity;

    // Ordinal 1 is the length given to a new interpolation; ordinal 0 is the check for snapping, which is kept.
    @ModifyExpressionValue(method = "interpolateTo", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/InterpolationHandler;interpolationSteps:I", ordinal = 1))
    private int mfix$interpolateInOneStep(int steps) {
        ClientPacketListener listener = Minecraft.getInstance().getConnection();
        return listener != null && listener.getConnection().isMemoryConnection() && ITickSyncedServer.shouldTrackEveryTick(this.entity.getType()) ? 1 : steps;
    }
}
*/