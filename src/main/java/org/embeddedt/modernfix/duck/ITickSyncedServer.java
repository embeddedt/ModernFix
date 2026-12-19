package org.embeddedt.modernfix.duck;

import net.minecraft.world.entity.EntityType;

/**
 * An integrated server that starts a tick only after the client has finished a matching tick, so that both
 * sides advance in step instead of drifting against two independent 50ms clocks.
 */
public interface ITickSyncedServer {
    void mfix$onClientTick();

    boolean mfix$tryConsumeClientTick();

    boolean mfix$isClientStalled(long now);

    void mfix$onUnsyncedServerTick();

    /**
     * Whether entities of this type are sent every tick by a tick-synced server, so that a client on the memory
     * connection can snap to each update in one step instead of interpolating over three. Both sides must agree
     * on this, or the host's view of these entities becomes choppy.
     */
    static boolean shouldTrackEveryTick(EntityType<?> type) {
        // Types with longer intervals (items, projectiles) are simulated by the client rather than interpolated.
        return type.updateInterval() <= 3;
    }
}
