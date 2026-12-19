package org.embeddedt.modernfix.platform;

import com.google.common.collect.Multimap;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.objectweb.asm.tree.ClassNode;

import java.nio.file.Path;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
//? if neoforge
//import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//? if forge {
import net.minecraft.client.searchtree.SearchRegistry;
import org.embeddedt.modernfix.searchtree.SearchTreeProviderRegistry;
//?}

public interface ModernFixPlatformHooks {
    ModernFixPlatformHooks INSTANCE = PlatformHookLoader.findInstance();
    
    boolean isClient();
    
    boolean isDedicatedServer();
    
    String getVersionString();

    boolean modPresent(String modId);
    
    boolean isDevEnv();

    void injectPlatformSpecificHacks();

    void applyASMTransformers(String mixinClassName, ClassNode targetClass);

    MinecraftServer getCurrentServer();

    boolean isEarlyLoadingNormally();

    boolean isLoadingNormally();

    Path getGameDirectory();

    //? if forge
    void sendPacket(ServerPlayer player, Object packet);
    //? else
    //void sendPacket(ServerPlayer player, CustomPacketPayload packet);

    Multimap<String, String> getCustomModOptions();

    void onServerCommandRegister(Consumer<CommandDispatcher<CommandSourceStack>> handler);

    void onLaunchComplete();

    //? if forge
    void registerCreativeSearchTrees(SearchRegistry registry, SearchTreeProviderRegistry.Provider provider, BiConsumer<SearchRegistry.Key<ItemStack>, List<ItemStack>> populator);

    String getPlatformName();
}
