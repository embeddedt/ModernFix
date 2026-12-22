package org.embeddedt.modernfix.platform.forge;
//~ if >=26.1 'FMLLoader.' -> 'FMLLoader.getCurrent().' as _

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.ModLoader;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.fml.loading.LoadingModList;
import net.minecraftforge.fml.loading.TracingPrintStream;
import net.minecraftforge.fml.loading.moddiscovery.ModInfo;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.embeddedt.modernfix.api.constants.IntegrationConstants;
import org.embeddedt.modernfix.core.ModernFixMixinPlugin;
import org.embeddedt.modernfix.forge.init.ModernFixForge;
import org.embeddedt.modernfix.platform.ModernFixPlatformHooks;
import org.embeddedt.modernfix.spark.SparkLaunchProfiler;
import org.embeddedt.modernfix.util.CommonModUtil;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
//? if forge {
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.client.searchtree.SearchRegistry;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.CreativeModeTabSearchRegistry;
import net.minecraftforge.common.CreativeModeTabRegistry;
import org.embeddedt.modernfix.forge.classloading.ATInjector;
import org.embeddedt.modernfix.forge.classloading.FastAccessTransformerList;
import org.embeddedt.modernfix.forge.config.NightConfigFixer;
import org.embeddedt.modernfix.forge.config.NightConfigWatchThrottler;
import org.embeddedt.modernfix.forge.packet.PacketHandler;
import org.embeddedt.modernfix.searchtree.SearchTreeProviderRegistry;
import org.embeddedt.modernfix.util.DummyList;
import org.spongepowered.asm.mixin.injection.struct.InjectorGroupInfo;
//?}
//? if neoforge {
/*import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraftforge.fml.ModLoadingIssue;
*///?}

public class ModernFixPlatformHooksImpl implements ModernFixPlatformHooks {
    public boolean isClient() {
        return FMLLoader.getDist() == Dist.CLIENT;
    }

    public boolean isDedicatedServer() {
        return FMLLoader.getDist().isDedicatedServer();
    }

    private static final String verString = Optional.ofNullable(
    ModernFixMixinPlugin.class.getPackage().getImplementationVersion())
    .orElse("[unknown]");

    public String getVersionString() {
        return verString;
    }

    public boolean modPresent(String modId) {
        return FMLLoader.getLoadingModList().getModFileById(modId) != null;
    }

    public boolean isDevEnv() {
        return !FMLLoader.isProduction();
    }

    public MinecraftServer getCurrentServer() {
        return ServerLifecycleHooks.getCurrentServer();
    }

    public boolean isEarlyLoadingNormally() {
        //? if forge {
        return LoadingModList.get().getErrors().isEmpty();
        //?} else {
        /*var issues = LoadingModList.get().getModLoadingIssues();
        if (issues.isEmpty()) {
            return true;
        }
        return issues.stream().noneMatch(issue -> issue.severity() == ModLoadingIssue.Severity.ERROR);
        *///?}
    }

    public boolean isLoadingNormally() {
        //? if forge
        return isEarlyLoadingNormally() && ModLoader.isLoadingStateValid();
        //? else
        //return isEarlyLoadingNormally() && !ModLoader.hasErrors();
    }

    public Path getGameDirectory() {
        return FMLPaths.GAMEDIR.get();
    }

    //? if forge {
    public void sendPacket(ServerPlayer player, Object packet) {
        PacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }
    //?} else {
    /*public void sendPacket(ServerPlayer player, CustomPacketPayload packet) {
        PacketDistributor.sendToPlayer(player, packet);
    }
    *///?}

    public void injectPlatformSpecificHacks() {
        //? if forge {
        if(!isEarlyLoadingNormally() && ModernFixMixinPlugin.instance.isOptionEnabled("bugfix.forge_at_inject_error.ATInjector")) {
            ATInjector.injectModATs();
        }
        if(ModernFixMixinPlugin.instance.isOptionEnabled("perf.fast_access_transformers.FastAccessTransformerList")) {
            FastAccessTransformerList.attemptReplace();
        }

        /* https://github.com/FabricMC/Mixin/pull/99 */
        if(ModernFixMixinPlugin.instance.isOptionEnabled("bugfix.mixin_injector_group_leak.InjectorGroupInfo")) {
            try {
                Field groupMembersField = InjectorGroupInfo.class.getDeclaredField("members");
                groupMembersField.setAccessible(true);
                Field noGroupField = InjectorGroupInfo.Map.class.getDeclaredField("NO_GROUP");
                noGroupField.setAccessible(true);
                InjectorGroupInfo noGroup = (InjectorGroupInfo)noGroupField.get(null);
                groupMembersField.set(noGroup, new DummyList<>());
            } catch(NoSuchFieldException ignored) {
                // Connector will replace FML's mixin with one which already has the fix, don't bother logging
            } catch(RuntimeException | ReflectiveOperationException e) {
                ModernFixMixinPlugin.instance.logger.error("Failed to patch mixin memory leak", e);
            }
        }
        //?}

        if(ModernFixMixinPlugin.instance.isOptionEnabled("feature.spark_profile_launch.OnForge")) {
            CommonModUtil.runWithoutCrash(() -> SparkLaunchProfiler.start("launch"), "Failed to start profiler");
        }

        if(ModernFixMixinPlugin.instance.isOptionEnabled("feature.log_stdout_in_log_files.PrintStreamReplacement")) {
            System.setOut(new TracingPrintStream(LoggerFactory.getLogger("STDOUT"), System.out));
            System.setErr(new TracingPrintStream(LoggerFactory.getLogger("STDERR"), System.err));
        }

        //? if forge {
        NightConfigFixer.monitorFileWatcher();
        if(ModernFixMixinPlugin.instance.isOptionEnabled("perf.throttle_config_watcher.NightConfigWatchThrottler")) {
            NightConfigWatchThrottler.throttle();
        }
        //?}
    }

    public void applyASMTransformers(String mixinClassName, ClassNode targetClass) {

    }

    public void onServerCommandRegister(Consumer<CommandDispatcher<CommandSourceStack>> handler) {
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> {
            handler.accept(event.getDispatcher());
        });
    }

    private static Multimap<String, String> modOptions;
    public Multimap<String, String> getCustomModOptions() {
        if(modOptions == null) {
            modOptions = ArrayListMultimap.create();
            for (ModInfo meta : LoadingModList.get().getMods()) {
                meta.getConfigElement(IntegrationConstants.INTEGRATIONS_KEY).ifPresent(optionsObj -> {
                    if(optionsObj instanceof Map) {
                        Map<Object, Object> options = (Map<Object, Object>)optionsObj;
                        options.forEach((key, value) -> {
                            if(key instanceof String && value instanceof String) {
                                modOptions.put((String)key, (String)value);
                            }
                        });
                    }
                });
            }
        }
        return modOptions;
    }

    //? if forge {
    public void registerCreativeSearchTrees(SearchRegistry registry, SearchTreeProviderRegistry.Provider provider, BiConsumer<SearchRegistry.Key<ItemStack>, List<ItemStack>> populator) {
        List<CreativeModeTab> tabs = new ArrayList<>();
        tabs.add(CreativeModeTabs.searchTab());
        tabs.addAll(CreativeModeTabRegistry.getSortedCreativeModeTabs());
        for (var tab : tabs) {
            var nameKey = CreativeModeTabSearchRegistry.getNameSearchKey(tab);
            if (nameKey != null) {
                registry.register(nameKey, c -> provider.getSearchTree(false, tab));
            }
            var tagKey = CreativeModeTabSearchRegistry.getTagSearchKey(tab);
            if (tagKey != null) {
                registry.register(tagKey, c -> provider.getSearchTree(true, tab));
            }
        }
        Map<CreativeModeTab, SearchRegistry.Key<ItemStack>> tagSearchKeys = CreativeModeTabSearchRegistry.getTagSearchKeys();
        CreativeModeTabSearchRegistry.getNameSearchKeys().forEach((tab, nameSearchKey) -> {
            SearchRegistry.Key<ItemStack> tagSearchKey = tagSearchKeys.get(tab);
            tab.setSearchTreeBuilder((contents) -> {
                populator.accept(nameSearchKey, contents);
                populator.accept(tagSearchKey, contents);
            });
        });
    }
    //?}

    public void onLaunchComplete() {
        if(ModernFixMixinPlugin.instance.isOptionEnabled("feature.spark_profile_launch.OnForge")) {
            CommonModUtil.runWithoutCrash(() -> SparkLaunchProfiler.stop("launch"), "Failed to stop profiler");
        }
        ModernFixForge.launchDone = true;
    }

    public String getPlatformName() {
        return "Forge";
    }
}
