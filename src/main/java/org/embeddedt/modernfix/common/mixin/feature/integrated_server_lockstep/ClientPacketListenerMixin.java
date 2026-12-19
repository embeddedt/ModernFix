package org.embeddedt.modernfix.common.mixin.feature.integrated_server_lockstep;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.entity.Entity;
import org.embeddedt.modernfix.annotation.ClientOnlyMixin;
import org.embeddedt.modernfix.duck.ITickSyncedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
//? if forge {
import net.minecraft.network.Connection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
//?}

@Mixin(ClientPacketListener.class)
@ClientOnlyMixin
public class ClientPacketListenerMixin {
    //? if forge {
    @Shadow
    @Final
    private Connection connection;
    //?}

    @Unique
    private int mfix$getLerpSteps(Entity entity, int steps) {
        //? if forge
        return this.connection.isMemoryConnection() && ITickSyncedServer.shouldTrackEveryTick(entity.getType()) ? 1 : steps;
        //? else
        //return ((ClientPacketListener) (Object) this).getConnection().isMemoryConnection() && ITickSyncedServer.shouldTrackEveryTick(entity.getType()) ? 1 : steps;
    }

    //? if forge {
    @WrapOperation(method = { "handleTeleportEntity", "handleMoveEntity" }, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;lerpTo(DDDFFIZ)V"))
    private void mfix$lerpInOneStep(Entity entity, double x, double y, double z, float yRot, float xRot, int steps, boolean teleport, Operation<Void> original) {
        original.call(entity, x, y, z, yRot, xRot, this.mfix$getLerpSteps(entity, steps), teleport);
    }
    //?} elif <26.1 {
    /*@WrapOperation(method = { "handleTeleportEntity", "handleMoveEntity" }, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;lerpTo(DDDFFI)V"))
    private void mfix$lerpInOneStep(Entity entity, double x, double y, double z, float yRot, float xRot, int steps, Operation<Void> original) {
        original.call(entity, x, y, z, yRot, xRot, this.mfix$getLerpSteps(entity, steps));
    }
    *///?}

    @WrapOperation(method = "handleRotateMob", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;lerpHeadTo(FI)V"))
    private void mfix$lerpHeadInOneStep(Entity entity, float yHeadRot, int steps, Operation<Void> original) {
        original.call(entity, yHeadRot, this.mfix$getLerpSteps(entity, steps));
    }
}
