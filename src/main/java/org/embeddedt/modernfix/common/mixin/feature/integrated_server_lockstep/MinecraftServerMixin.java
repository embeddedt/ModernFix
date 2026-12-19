package org.embeddedt.modernfix.common.mixin.feature.integrated_server_lockstep;
//~ if neoforge 'nextTickTime' -> 'nextTickTimeNanos' as _

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.Util;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import org.embeddedt.modernfix.annotation.ClientOnlyMixin;
import org.embeddedt.modernfix.duck.ITickSyncedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MinecraftServer.class)
@ClientOnlyMixin
public abstract class MinecraftServerMixin extends ReentrantBlockableEventLoop<TickTask> {
    @Shadow
    private long nextTickTime;

    @Shadow
    public abstract boolean isRunning();

    @Unique
    private boolean mfix$waitingForClientTick;

    //? if <26.1 {
    protected MinecraftServerMixin(String name) {
        super(name);
    }
    //?} else {
    /*protected MinecraftServerMixin(String name, boolean propagatesCrashes) {
        super(name, propagatesCrashes);
    }
    *///?}

    @WrapOperation(method = "runServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;waitUntilNextTick()V"))
    private void mfix$waitForClientTick(MinecraftServer instance, Operation<Void> original) {
        if (!(this instanceof ITickSyncedServer sync)) {
            original.call(instance);
            return;
        }
        this.runAllTasks();
        if (sync.mfix$tryConsumeClientTick()) {
            // The client is already ahead, so catch up immediately, as vanilla does when behind schedule.
            return;
        }
        long scheduledTickTime = this.nextTickTime;
        boolean[] clientTicked = new boolean[1];
        this.mfix$waitingForClientTick = true;
        try {
            this.managedBlock(() -> {
                if (!this.isRunning()) {
                    return true;
                }
                if (sync.mfix$tryConsumeClientTick()) {
                    clientTicked[0] = true;
                    return true;
                }
                long now = Util.getMillis();
                //? if forge
                return sync.mfix$isClientStalled(now) && now >= scheduledTickTime;
                //? else
                //return sync.mfix$isClientStalled(now) && Util.getNanos() >= scheduledTickTime;
            });
        } finally {
            this.mfix$waitingForClientTick = false;
        }
        if (clientTicked[0]) {
            // Re-anchor the server's schedule to the client's tick so the next tick gets a normal time budget.
            //? if forge
            this.nextTickTime = Util.getMillis();
            //? else
            //this.nextTickTime = Util.getNanos();
            // Pick up the input packets the client sent during the tick that released us.
            this.runAllTasks();
        } else if (this.isRunning()) {
            sync.mfix$onUnsyncedServerTick();
        }
    }

    /**
     * Keeps main-thread chunk tasks running while waiting on the client, as they would while waiting for the
     * vanilla tick deadline.
     */
    @ModifyReturnValue(method = "haveTime", at = @At("RETURN"))
    private boolean mfix$keepRunningTasksWhileWaiting(boolean haveTime) {
        return haveTime || this.mfix$waitingForClientTick;
    }
}
