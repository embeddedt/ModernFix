package org.embeddedt.modernfix.common.mixin.feature.integrated_server_lockstep;

import com.mojang.datafixers.DataFixer;
import net.minecraft.Util;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.Services;
import net.minecraft.server.WorldStem;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.embeddedt.modernfix.annotation.ClientOnlyMixin;
import org.embeddedt.modernfix.duck.ITickSyncedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.net.Proxy;
import java.util.concurrent.atomic.AtomicInteger;
//? if <26.1
import net.minecraft.server.level.progress.ChunkProgressListenerFactory;
//? if >=26.1 {
/*import java.util.Optional;
import net.minecraft.server.level.progress.LevelLoadListener;
import net.minecraft.world.level.gamerules.GameRules;
*///?}

@Mixin(IntegratedServer.class)
@ClientOnlyMixin
public abstract class IntegratedServerMixin extends MinecraftServer implements ITickSyncedServer {
    /** About two seconds, the same point at which the vanilla server stops trying to catch up on missed ticks. */
    @Unique
    private static final int MFIX$MAX_PENDING_CLIENT_TICKS = 40;
    /** The most ticks the client will run in one frame to catch up after a stall. */
    @Unique
    private static final int MFIX$MAX_UNSYNCED_SERVER_TICKS = 10;
    /** If the client has not ticked for this long, the server falls back to ticking on its own clock. */
    @Unique
    private static final long MFIX$CLIENT_STALL_MS = 250;

    /**
     * Positive: client ticks the server has not matched yet. Negative: ticks the server ran on its own clock
     * while the client was stalled, which the client's catch-up ticks then pay back.
     */
    @Unique
    private final AtomicInteger mfix$tickBalance = new AtomicInteger();
    @Unique
    private volatile long mfix$lastClientTickTime = Util.getMillis() - MFIX$CLIENT_STALL_MS;

    //? if <26.1 {
    public IntegratedServerMixin(Thread serverThread, LevelStorageSource.LevelStorageAccess storageSource, PackRepository packRepository, WorldStem worldStem, Proxy proxy, DataFixer fixerUpper, Services services, ChunkProgressListenerFactory progressListenerFactory) {
        super(serverThread, storageSource, packRepository, worldStem, proxy, fixerUpper, services, progressListenerFactory);
    }
    //?} else {
    /*public IntegratedServerMixin(Thread serverThread, LevelStorageSource.LevelStorageAccess storageSource, PackRepository packRepository, WorldStem worldStem, Optional<GameRules> gameRules, Proxy proxy, DataFixer fixerUpper, Services services, LevelLoadListener levelLoadListener, boolean propagatesCrashes) {
        super(serverThread, storageSource, packRepository, worldStem, gameRules, proxy, fixerUpper, services, levelLoadListener, propagatesCrashes);
    }
    *///?}

    @Override
    public void mfix$onClientTick() {
        this.mfix$lastClientTickTime = Util.getMillis();
        this.mfix$tickBalance.updateAndGet(b -> Math.min(b + 1, MFIX$MAX_PENDING_CLIENT_TICKS));
    }

    @Override
    public boolean mfix$tryConsumeClientTick() {
        int b;
        do {
            b = this.mfix$tickBalance.get();
            if (b <= 0) {
                return false;
            }
        } while (!this.mfix$tickBalance.compareAndSet(b, b - 1));
        return true;
    }

    @Override
    public boolean mfix$isClientStalled(long now) {
        return now - this.mfix$lastClientTickTime >= MFIX$CLIENT_STALL_MS;
    }

    @Override
    public void mfix$onUnsyncedServerTick() {
        this.mfix$tickBalance.updateAndGet(b -> Math.max(b - 1, -MFIX$MAX_UNSYNCED_SERVER_TICKS));
    }
}
