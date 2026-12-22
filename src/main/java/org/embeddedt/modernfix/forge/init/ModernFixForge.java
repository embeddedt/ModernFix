//~ if >=26.1 'FMLEnvironment.dist ' -> 'FMLEnvironment.getDist() ', 'FMLLoader.isProduction()' -> 'FMLLoader.getCurrent().isProduction()', 'new ModernFixClientForge(' -> 'new ModernFixClientForge_26_1(' as _
//? if forge {
package org.embeddedt.modernfix.forge.init;

import com.google.common.collect.ImmutableList;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.network.NetworkConstants;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.embeddedt.modernfix.ModernFix;
import org.embeddedt.modernfix.benchmark.WorldgenBenchmark;
import org.embeddedt.modernfix.core.ModernFixMixinPlugin;
import org.embeddedt.modernfix.forge.ModernFixConfig;
import org.embeddedt.modernfix.forge.config.ConfigFixer;
import org.embeddedt.modernfix.forge.config.NightConfigFixer;
import org.embeddedt.modernfix.forge.load.ModFileScanDataCompactor;
import org.embeddedt.modernfix.forge.packet.PacketHandler;
import org.embeddedt.modernfix.forge.registry.ObjectHolderClearer;

import java.util.List;

@Mod(ModernFix.MODID)
public class ModernFixForge {
    private static ModernFix commonMod;
    public static boolean launchDone = false;
    public static boolean registryEventsFired = false;

    public ModernFixForge() {
        commonMod = new ModernFix();
        // Register ourselves for server and other game events we are interested in
        MinecraftForge.EVENT_BUS.register(this);
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::commonSetup);
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::registerItems);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> MinecraftForge.EVENT_BUS.register(new ModernFixClientForge()));
        ModLoadingContext.get().registerExtensionPoint(IExtensionPoint.DisplayTest.class, () -> new IExtensionPoint.DisplayTest(() -> NetworkConstants.IGNORESERVERONLY, (a, b) -> true));
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ModernFixConfig.COMMON_CONFIG);
        PacketHandler.register();
        ConfigFixer.replaceConfigHandlers();
        if(ModernFixMixinPlugin.instance.isOptionEnabled("perf.compact_mod_scan_data.ModFileScanDataCompactor")) {
            ModFileScanDataCompactor.compact();
        }
    }

    @SubscribeEvent
    public void onCommandRegister(RegisterCommandsEvent event) {
        for(String name : new String[] { "mfsrc"}) {
            event.getDispatcher().register(LiteralArgumentBuilder.<CommandSourceStack>literal(name)
                    .requires(source -> source.hasPermission(3))
                    .executes(context -> {
                        NightConfigFixer.runReloads();
                        return 1;
                    }));
        }
    }

    private void registerItems(RegisterEvent event) {
        if(Boolean.getBoolean("modernfix.largeRegistryTest")) {
            event.register(ForgeRegistries.Keys.ITEMS, helper -> {
                Item.Properties props = new Item.Properties();
                for(int i = 0; i < 1000000; i++) {
                    helper.register(new ResourceLocation("modernfix", "item_" + i), new Item(props));
                }
            });
        }
    }

    private static final List<Pair<List<String>, String>> MOD_WARNINGS = ImmutableList.of(
            Pair.of(ImmutableList.of("ferritecore"), "modernfix.no_ferritecore")
    );

    /**
     * Redirector 5.0 redirects ALL Enum.values() calls to use a cached array, which breaks any code that mutates
     * the given array, and causes all sorts of impossible to debug issues in mods. We complain loudly when it is
     * installed now.
     */
    private static boolean hasDangerousRedirectorInstalled() {
        try {
            var clz = Class.forName("com.teampotato.redirector.RedirectorLaunchPluginService");
            var pkg = clz.getPackage();
            if (pkg != null) {
                String implVer = pkg.getImplementationVersion();
                var artifactVer = new DefaultArtifactVersion(implVer);
                return artifactVer.getMajorVersion() == 5;
            }
        } catch(Exception e) {
            if (!(e instanceof ClassNotFoundException)) {
                ModernFix.LOGGER.error("Error detecting Redirector", e);
            }
        }
        return false;
    }

    @SubscribeEvent
    public void commonSetup(FMLCommonSetupEvent event) {
        if(ModernFixMixinPlugin.instance.isOptionEnabled("feature.warn_missing_perf_mods.Warnings")) {
            event.enqueueWork(() -> {
                boolean atLeastOneWarning = false;
                for(Pair<List<String>, String> warning : MOD_WARNINGS) {
                    boolean isPresent = !FMLLoader.isProduction() || warning.getLeft().stream().anyMatch(name -> ModList.get().isLoaded(name));
                    if(!isPresent) {
                        atLeastOneWarning = true;
                        ModLoader.get().addWarning(new ModLoadingWarning(ModLoadingContext.get().getActiveContainer().getModInfo(), ModLoadingStage.COMMON_SETUP, warning.getRight()));
                    }
                }
                if (hasDangerousRedirectorInstalled()) {
                    ModernFix.LOGGER.fatal("Redirector 5.x is detected, it is known to cause extremely hard-to-debug issues in other mods");
                    ModLoader.get().addWarning(new ModLoadingWarning(ModLoadingContext.get().getActiveContainer().getModInfo(), ModLoadingStage.COMMON_SETUP, "modernfix.redirector_installed"));
                    atLeastOneWarning = true;
                }
                if(atLeastOneWarning)
                    ModLoader.get().addWarning(new ModLoadingWarning(ModLoadingContext.get().getActiveContainer().getModInfo(), ModLoadingStage.COMMON_SETUP, "modernfix.perf_mod_warning"));
            });
        }
        if(ModernFixMixinPlugin.instance.isOptionEnabled("perf.object_holder_cleanup.ObjectHolderClearer")) {
            ObjectHolderClearer.clearThrowables();
            event.enqueueWork(ObjectHolderClearer::removeRedundantHolders);
        }
        event.enqueueWork(ModernFix::runAuditIfRequested);
    }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onServerDead(ServerStoppedEvent event) {
        commonMod.onServerDead(event.getServer());
    }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onServerStarted(ServerStartedEvent event) {
        commonMod.onServerStarted();
        if (Boolean.getBoolean("modernfix.runWorldgenBenchmark")) {
            int iterations = Integer.getInteger("modernfix.worldgenIterations", 15);
            int testRadius = Integer.getInteger("modernfix.worldgenTestRadius", 10);
            var level = event.getServer().overworld();
            ModernFix.LOGGER.info("Worldgen results: {}", WorldgenBenchmark.run(level, new ChunkPos(0, 0), testRadius, iterations,
                    ChunkStatus.SURFACE, ChunkStatus.SURFACE));
        }
    }
}
//?} else {
/*package org.embeddedt.modernfix.forge.init;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.*;
import net.minecraftforge.fml.common.Mod;
//? if <26.1
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.network.event.RegisterPayloadHandlersEvent;
import net.minecraftforge.network.registration.HandlerThread;
import net.minecraftforge.network.registration.PayloadRegistrar;
import net.minecraftforge.registries.RegisterEvent;
import org.apache.commons.lang3.tuple.Pair;
import org.embeddedt.modernfix.ModernFix;
import org.embeddedt.modernfix.core.ModernFixMixinPlugin;
import org.embeddedt.modernfix.duck.suspend_integrated_server_during_load.IDeferrableIntegratedServer;
//? if <26.1
import org.embeddedt.modernfix.forge.ModernFixConfig;
import org.embeddedt.modernfix.forge.packet.ClientLoadFinishedPayload;
//? if <26.1
import org.embeddedt.modernfix.forge.packet.SmartIngredientSyncPayload;

import java.util.List;

@Mod(ModernFix.MODID)
public class ModernFixForge {
    private static ModernFix commonMod;
    public static boolean launchDone = false;
    public static boolean registryEventsFired = false;

    public ModernFixForge(ModContainer modContainer, IEventBus modBus) {
        commonMod = new ModernFix();
        // Register ourselves for server and other game events we are interested in
        MinecraftForge.EVENT_BUS.register(this);
        modBus.addListener(this::commonSetup);
        modBus.addListener(this::registerItems);
        modBus.addListener(this::registerNetworkChannel);
        if(FMLEnvironment.dist == Dist.CLIENT) {
            MinecraftForge.EVENT_BUS.register(new ModernFixClientForge(modContainer, modBus));
        }
        //? if <26.1
        modContainer.registerConfig(ModConfig.Type.COMMON, ModernFixConfig.COMMON_CONFIG);
    }

    private void registerItems(RegisterEvent event) {
        if(Boolean.getBoolean("modernfix.largeRegistryTest")) {
            event.register(Registries.ITEM, helper -> {
                Item.Properties props = new Item.Properties();
                for(int i = 0; i < 1000000; i++) {
                    helper.register(ResourceLocation.fromNamespaceAndPath("modernfix", "item_" + i), new Item(props));
                }
            });
        }
    }

    private static final List<Pair<List<String>, String>> MOD_WARNINGS = ImmutableList.of(
            Pair.of(ImmutableList.of("ferritecore"), "modernfix.no_ferritecore")
    );

    public void commonSetup(FMLCommonSetupEvent event) {
        if(ModernFixMixinPlugin.instance.isOptionEnabled("feature.warn_missing_perf_mods.Warnings")) {
            event.enqueueWork(() -> {
                boolean atLeastOneWarning = false;
                for(Pair<List<String>, String> warning : MOD_WARNINGS) {
                    boolean isPresent = !FMLLoader.isProduction() || warning.getLeft().stream().anyMatch(name -> ModList.get().isLoaded(name));
                    if(!isPresent) {
                        atLeastOneWarning = true;
                        ModLoader.addLoadingIssue(ModLoadingIssue.warning(warning.getRight()));
                    }
                }
                if(atLeastOneWarning)
                    ModLoader.addLoadingIssue(ModLoadingIssue.warning("modernfix.perf_mod_warning"));
            });
        }
        event.enqueueWork(ModernFix::runAuditIfRequested);
    }

    private void registerNetworkChannel(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1").executesOn(HandlerThread.MAIN).optional();
        //? if <26.1 {
        if (ModernFixMixinPlugin.instance.isOptionEnabled("perf.smart_ingredient_sync.Channel")) {
            registrar.playToClient(
                    SmartIngredientSyncPayload.TYPE,
                    SmartIngredientSyncPayload.STREAM_CODEC,
                    (payload, ctx) -> {}
            );
        }
        //?}
        registrar.playToClient(
                ClientLoadFinishedPayload.TYPE,
                ClientLoadFinishedPayload.STREAM_CODEC,
                (payload, ctx) -> {
                    ctx.enqueueWork(() -> {
                        Minecraft mc = Minecraft.getInstance();
                        if (mc.hasSingleplayerServer()) {
                            ((IDeferrableIntegratedServer)mc.getSingleplayerServer()).mfix$markClientLoadFinished();
                        }
                    });
                });
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onServerDead(ServerStoppedEvent event) {
        commonMod.onServerDead(event.getServer());
    }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onServerStarted(ServerStartedEvent event) {
        commonMod.onServerStarted();
    }
}
*///?}
