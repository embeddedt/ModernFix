import net.neoforged.moddevgradle.dsl.ModDevExtension
import net.neoforged.moddevgradle.dsl.NeoForgeExtension
import net.neoforged.moddevgradle.legacyforge.dsl.LegacyForgeExtension
import net.neoforged.moddevgradle.legacyforge.dsl.MixinExtension

plugins {
    `java-library`
    checkstyle
    id("net.neoforged.moddev") version("2.0.148") apply false
    id("net.neoforged.moddev.legacyforge") version("2.0.148") apply false
    id("me.modmuss50.mod-publish-plugin") version("2.1.1")
}

val minecraft_version = stonecutter.current.version
val loader = property("mod_loader").toString()
val isForge = loader == "forge"
val mixinCompatibilityLevel = property("mixin_compatibility_level").toString()
val isAtLeast26_1 = stonecutter.eval(minecraft_version, ">=26.1")

group = "org.embeddedt"

val gitVersion = providers.of(GitVersionSource::class) {
    parameters {
        minecraftVersion.set(minecraft_version)
        projectDir.set(rootProject.layout.projectDirectory)
    }
}

version = gitVersion.get()

base.archivesName = "modernfix-$loader"

stonecutter {
    constants.match(loader, "forge", "neoforge")

    // Sources are written against the active version; these rename Forge APIs to their NeoForge equivalents.
    replacements.string(loader == "neoforge") {
        include("**/*.java")
        // These match Forge class names at runtime, which must keep their spelling on every loader.
        exclude(
            "org/embeddedt/modernfix/common/mixin/feature/measure_time/ProfiledReloadInstanceMixin.java",
            "org/embeddedt/modernfix/core/launchplugin/",
        )
        replace("net.minecraftforge.fml.", "net.neoforged.fml.")
        replace("net.minecraftforge.eventbus.api.", "net.neoforged.bus.api.")
        replace("net.minecraftforge.forgespi.", "net.neoforged.neoforgespi.")
        replace("net.minecraftforge.api.distmarker.", "net.neoforged.api.distmarker.")
        replace("net.minecraftforge.", "net.neoforged.neoforge.")
        replace("net/minecraftforge/fml/", "net/neoforged/fml/")
        replace("net/minecraftforge/eventbus/api/", "net/neoforged/bus/api/")
        replace("net/minecraftforge/forgespi/", "net/neoforged/neoforgespi/")
        replace("net/minecraftforge/api/distmarker/", "net/neoforged/api/distmarker/")
        replace("net/minecraftforge/", "net/neoforged/neoforge/")
        replace("ForgeConfigSpec", "ModConfigSpec")
        replace("MinecraftForge.EVENT_BUS", "NeoForge.EVENT_BUS")
        replace("common.MinecraftForge", "common.NeoForge")
    }

    // Classes Minecraft 26.1 renamed or moved.
    replacements.string(isAtLeast26_1) {
        include("**/*.java")
        // Uses Forge's unrelated getIdentifier(), and is never compiled for 26.1.
        exclude("org/embeddedt/modernfix/common/mixin/perf/suspend_integrated_server_during_load/ClientPacketListenerMixin.java")
        replace("ResourceLocation", "Identifier")
        replace("GuiGraphics", "GuiGraphicsExtractor")
        replace("net.minecraft.Util;", "net.minecraft.util.Util;")
        replace("net/minecraft/Util;", "net/minecraft/util/Util;")
        replace("Minecraft.getInstance().tell(", "Minecraft.getInstance().schedule(")
    }

    files.disable(
        loader != "forge",
        "org/embeddedt/modernfix/benchmark/",
        "org/embeddedt/modernfix/common/mixin/bugfix/buffer_builder_leak/",
        "org/embeddedt/modernfix/common/mixin/bugfix/chunk_deadlock/ChunkMapLoadMixin.java",
        "org/embeddedt/modernfix/common/mixin/bugfix/chunk_deadlock/ServerChunkCache_CurrentLoadingMixin.java",
        "org/embeddedt/modernfix/common/mixin/bugfix/chunk_deadlock/ServerLevel_ExistingBlockEntityMixin.java",
        "org/embeddedt/modernfix/common/mixin/bugfix/concurrency/ForgeRegistryTagManagerMixin.java",
        "org/embeddedt/modernfix/common/mixin/bugfix/concurrency/MappedRegistryMixin.java",
        "org/embeddedt/modernfix/common/mixin/bugfix/concurrency/NamespacedWrapperMixin.java",
        "org/embeddedt/modernfix/common/mixin/bugfix/forge_at_inject_error/",
        "org/embeddedt/modernfix/common/mixin/bugfix/forge_path_node_offset/",
        "org/embeddedt/modernfix/common/mixin/bugfix/forge_vehicle_packets/",
        "org/embeddedt/modernfix/common/mixin/bugfix/model_data_manager_cme/",
        "org/embeddedt/modernfix/common/mixin/bugfix/paper_chunk_patches/ChunkMapMixin.java",
        "org/embeddedt/modernfix/common/mixin/bugfix/registry_ops_cme/",
        "org/embeddedt/modernfix/common/mixin/bugfix/removed_dimensions/",
        "org/embeddedt/modernfix/common/mixin/core/CrashReportAnalyserMixin.java",
        "org/embeddedt/modernfix/common/mixin/core/NetworkHooksMixin.java",
        "org/embeddedt/modernfix/common/mixin/devenv/GameDataMixin.java",
        "org/embeddedt/modernfix/common/mixin/feature/registry_event_progress/GameDataMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/blast_search_trees/",
        "org/embeddedt/modernfix/common/mixin/perf/cache_upgraded_structures/",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_dfu/BlockEntityTypeMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_dfu/EntityTypeBuilderMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/ForgeHooksClientMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/ItemOverridesForgeMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/ItemOverridesMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/ModelBakerImplMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/ModelBakeryMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/supermartijncore/",
        "org/embeddedt/modernfix/common/mixin/perf/fast_forge_dummies/",
        "org/embeddedt/modernfix/common/mixin/perf/fast_registry_validation/",
        "org/embeddedt/modernfix/common/mixin/perf/faster_capabilities/",
        "org/embeddedt/modernfix/common/mixin/perf/faster_ingredients/CofhIngredientWithCountMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/faster_ingredients/ForgeHooksMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/faster_loot_loading/",
        "org/embeddedt/modernfix/common/mixin/perf/faster_structure_location/",
        "org/embeddedt/modernfix/common/mixin/perf/fix_handshake_stall/",
        "org/embeddedt/modernfix/common/mixin/perf/forge_cap_retrieval/",
        "org/embeddedt/modernfix/common/mixin/perf/forge_registry_alloc/DelegateHolderMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/forge_registry_alloc/ForgeRegistryMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/forge_registry_lambda/",
        "org/embeddedt/modernfix/common/mixin/perf/kubejs/",
        "org/embeddedt/modernfix/common/mixin/perf/lazy_search_tree_registry/SearchRegistryMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/mojang_registry_size/MappedRegistryMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/mojang_registry_size/NamespacedWrapperMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/object_holder_cleanup/",
        "org/embeddedt/modernfix/common/mixin/perf/potential_spawns_alloc/",
        "org/embeddedt/modernfix/common/mixin/perf/release_protochunks/ChunkHolderMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/remove_spawn_chunks/",
        "org/embeddedt/modernfix/common/mixin/perf/resourcefullib_highlight_deduplication/",
        "org/embeddedt/modernfix/common/mixin/perf/resourcepacks/ForgePathPackResourcesMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/resourcepacks/MinecraftServerMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/smart_ingredient_sync/ClientPacketListenerMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/smart_ingredient_sync/IngredientMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/smart_ingredient_sync/PlayerListMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/suspend_integrated_server_during_load/ClientPacketListenerMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/ticking_chunk_alloc/ChunkHolderMixin.java",
        "org/embeddedt/modernfix/dfu/LazyDataFixer.java",
        "org/embeddedt/modernfix/duck/IBatchingCapEvent.java",
        "org/embeddedt/modernfix/duck/IExtendedModelBaker.java",
        "org/embeddedt/modernfix/dynamicresources/DynamicBakedModelProvider.java",
        "org/embeddedt/modernfix/forge/capability/",
        "org/embeddedt/modernfix/forge/classloading/ATInjector.java",
        "org/embeddedt/modernfix/forge/classloading/FastAccessTransformerList.java",
        "org/embeddedt/modernfix/forge/config/",
        "org/embeddedt/modernfix/forge/dynresources/ModelBakeEventHelper.java",
        "org/embeddedt/modernfix/forge/load/ModFileScanDataCompactor.java",
        "org/embeddedt/modernfix/forge/load/ModWorkManagerQueue.java",
        "org/embeddedt/modernfix/forge/packet/NetworkUtils.java",
        "org/embeddedt/modernfix/forge/packet/PacketHandler.java",
        "org/embeddedt/modernfix/forge/recipe/DeferredTagEventHolder.java",
        "org/embeddedt/modernfix/forge/registry/",
        "org/embeddedt/modernfix/render/UnsafeBufferHelper.java",
        "org/embeddedt/modernfix/searchtree/",
        "org/embeddedt/modernfix/structure/",
        "META-INF/mods.toml"
    )
    files.disable(
        loader != "neoforge",
        "org/embeddedt/modernfix/common/mixin/bugfix/chunk_deadlock/ChunkMapLoadMixin_NeoForge.java",
        "org/embeddedt/modernfix/common/mixin/bugfix/chunk_deadlock/ServerChunkCacheAccessor.java",
        "org/embeddedt/modernfix/common/mixin/bugfix/sprite_borders/",
        "org/embeddedt/modernfix/common/mixin/feature/registry_event_progress/GameDataMixin_NeoForge.java",
        "org/embeddedt/modernfix/common/mixin/perf/capability_list_compaction/",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/BlockStateModelLoaderMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/ForgeHooksClientMixin_NeoForge.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/MinecraftMixin_ModelTicking.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/ModelBakerImplMixin_NeoForge.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/ModelBakeryMixin_NeoForge.java",
        "org/embeddedt/modernfix/common/mixin/perf/encoder_cache_leak/",
        "org/embeddedt/modernfix/common/mixin/perf/ingredient_item_deduplication/PatchedDataComponentMapAccessor.java",
        "org/embeddedt/modernfix/common/mixin/perf/lazy_search_tree_registry/SessionSearchTreesMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/reduce_blockstate_cache_rebuilds/BlockBehaviourInvoker.java",
        "org/embeddedt/modernfix/common/mixin/perf/release_protochunks/ChunkHolderMixin_NeoForge.java",
        "org/embeddedt/modernfix/common/mixin/perf/resourcepacks/PathPackResourcesMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/resourcepacks/SharedZipFileAccessAccessor.java",
        "org/embeddedt/modernfix/common/mixin/perf/smart_ingredient_sync/IngredientMixin_NeoForge.java",
        "org/embeddedt/modernfix/duck/IBlockStateModelLoader.java",
        "org/embeddedt/modernfix/duck/IExtendedModelManager.java",
        "org/embeddedt/modernfix/forge/caps/",
        "org/embeddedt/modernfix/forge/dynresources/ModelBakeEventHelper_NeoForge.java",
        "org/embeddedt/modernfix/forge/packet/ClientLoadFinishedPayload.java",
        "org/embeddedt/modernfix/forge/packet/SmartIngredientSyncPayload.java",
        "org/embeddedt/modernfix/util/LRUMap.java",
        "META-INF/neoforge.mods.toml"
    )
    files.disable(
        isAtLeast26_1,
        "org/embeddedt/modernfix/api/helpers/",
        "org/embeddedt/modernfix/common/mixin/bugfix/chunk_deadlock/EntityMixin.java",
        "org/embeddedt/modernfix/common/mixin/bugfix/ender_dragon_leak/",
        "org/embeddedt/modernfix/common/mixin/bugfix/entity_pose_stack/PlayerRendererMixin.java",
        "org/embeddedt/modernfix/common/mixin/core/BootstrapClientMixin.java",
        "org/embeddedt/modernfix/common/mixin/feature/measure_time/AddReloadListenerEventWrapperMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/deduplicate_wall_shapes/WallBlockMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/BlockModelShaperMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/BlockStateBaseMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/BlockStateModelLoaderMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/ForgeHooksClientMixin_NeoForge.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/ItemModelMesherForgeMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/ItemModelShaperMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/ItemRendererMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/MinecraftMixin_ModelTicking.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/ModelBakerImplMixin_NeoForge.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/ModelBakeryMixin_NeoForge.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/ModelManagerMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/ctm/",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/ldlib/",
        "org/embeddedt/modernfix/common/mixin/perf/faster_ingredients/",
        "org/embeddedt/modernfix/common/mixin/perf/faster_item_rendering/",
        "org/embeddedt/modernfix/common/mixin/perf/faster_texture_stitching/",
        "org/embeddedt/modernfix/common/mixin/perf/fix_loop_spin_waiting/",
        "org/embeddedt/modernfix/common/mixin/perf/ingredient_item_deduplication/",
        "org/embeddedt/modernfix/common/mixin/perf/model_optimizations/BooleanPropertyMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/model_optimizations/MultiVariantMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/model_optimizations/SelectorMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/model_optimizations/TransformationMatrixMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/mojang_registry_size/",
        "org/embeddedt/modernfix/common/mixin/perf/patchouli_deduplicate_books/",
        "org/embeddedt/modernfix/common/mixin/perf/reduce_blockstate_cache_rebuilds/",
        "org/embeddedt/modernfix/common/mixin/perf/remove_biome_temperature_cache/",
        "org/embeddedt/modernfix/common/mixin/perf/smart_ingredient_sync/",
        "org/embeddedt/modernfix/common/mixin/perf/state_definition_construct/",
        "org/embeddedt/modernfix/common/mixin/perf/suspend_integrated_server_during_load/MinecraftMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/worldgen_allocation/MaterialRuleListMixin.java",
        "org/embeddedt/modernfix/common/mixin/safety/ItemColorsMixin.java",
        "org/embeddedt/modernfix/common/mixin/safety/ItemPropertiesMixin.java",
        "org/embeddedt/modernfix/core/launchplugin/",
        "org/embeddedt/modernfix/duck/IBlockStateModelLoader.java",
        "org/embeddedt/modernfix/duck/IExtendedModelBakery.java",
        "org/embeddedt/modernfix/dynamicresources/",
        "org/embeddedt/modernfix/forge/ModernFixConfig.java",
        "org/embeddedt/modernfix/forge/classloading/",
        "org/embeddedt/modernfix/forge/dynresources/",
        "org/embeddedt/modernfix/forge/init/ModernFixClientForge.java",
        "org/embeddedt/modernfix/forge/packet/SmartIngredientSyncPayload.java",
        "org/embeddedt/modernfix/forge/recipe/IngredientValueDeduplicator.java",
        "org/embeddedt/modernfix/render/SimpleItemModelView.java",
        "org/embeddedt/modernfix/util/ItemMesherMap.java"
    )
    files.disable(
        !isAtLeast26_1,
        "org/embeddedt/modernfix/common/mixin/bugfix/entity_pose_stack/AvatarRendererMixin.java",
        "org/embeddedt/modernfix/common/mixin/feature/integrated_server_lockstep/InterpolationHandlerMixin.java",
        "org/embeddedt/modernfix/common/mixin/feature/registry_event_progress/BlockCallbacksMixin.java",
        "org/embeddedt/modernfix/common/mixin/perf/deduplicate_wall_shapes/WallBlockMixin_26_1.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/BlockStateDefinitionsAccessor.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/IdMapperAccessor.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/MixinBlockState.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/MixinBlockStateModelLoader.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/MixinClientHooks.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/MixinClientItemInfoLoader.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/MixinClientNeoForgeMod.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/MixinModelBakery.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/MixinModelManager.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/ModelDiscoveryAccessor.java",
        "org/embeddedt/modernfix/common/mixin/perf/dynamic_resources/ModelManagerAccessor.java",
        "org/embeddedt/modernfix/dynresources/",
        "org/embeddedt/modernfix/forge/init/ModernFixClientForge_26_1.java"
    )
}

val modDev: ModDevExtension = if (isForge) {
    apply(plugin = "net.neoforged.moddev.legacyforge")
    extensions.getByType<LegacyForgeExtension>().apply {
        enable {
            forgeVersion = property("forge_version").toString()
            isDisableRecompilation = System.getenv("CI") == "true"
        }
    }
} else {
    apply(plugin = "net.neoforged.moddev")
    extensions.getByType<NeoForgeExtension>().apply {
        enable {
            version = property("forge_version").toString()
            isDisableRecompilation = System.getenv("CI") == "true"
        }
    }
}

modDev.apply {
    findProperty("parchment_version")?.let { parchmentVer ->
        parchment {
            minecraftVersion = findProperty("parchment_mc_version")?.toString() ?: minecraft_version
            mappingsVersion = parchmentVer.toString()
        }
    }

    runs {
        // Runs Checkstyle before launching, from Gradle or the IDE (but not during IDE sync).
        configureEach {
            taskBefore(tasks.named("checkstyleMain"))
            if (isAtLeast26_1) {
                systemProperty("modernfix.auditMixinsAtStart", "true")
            }
        }
        create("client") {
            client()
        }
        create("server") {
            server()
        }
        create("auditClient") {
            client()
            jvmArguments.addAll("-Dmodernfix.auditAndExit=true", "-Djava.awt.headless=true")
        }
    }

    mods {
        create("modernfix") {
            sourceSet(sourceSets.main.get())
        }
    }
}

// The access transformer is read from the version's processed resources.
tasks.named("createMinecraftArtifacts") {
    dependsOn("stonecutterGenerate")
}

// Forge 1.20.1 runs on SRG names, so its mixins need a refmap and must be declared in the manifest.
if (isForge) {
    extensions.getByType<MixinExtension>().apply {
        add(sourceSets.main.get(), "modernfix.refmap.json")
        config("modernfix-modernfix.mixins.json")
    }
}

tasks.named<Jar>("jar") {
    if (isForge) {
        manifest.attributes("MixinConfigs" to "modernfix-modernfix.mixins.json")
    }
    manifest.attributes(mapOf(
        "Specification-Version" to "1",
        "Implementation-Title" to rootProject.name,
        "Implementation-Version" to version
    ))
}

checkstyle {
    toolVersion = "14.5.0"
    configFile = rootProject.file("config/checkstyle/checkstyle.xml")
    maxWarnings = 0
}

tasks.named<Checkstyle>("checkstyleMain") {
    javaLauncher = javaToolchains.launcherFor {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

tasks.named("jar") {
    dependsOn("checkstyleMain")
}

java {
    val curSourceCompatLevel = JavaVersion.toVersion(property("java_version").toString())
    sourceCompatibility = curSourceCompatLevel
    targetCompatibility = curSourceCompatLevel
}

repositories {
    exclusiveContent {
        forRepository {
            maven {
                // location of the maven that hosts JEI files
                name = "Progwml6 maven"
                url = uri("https://dvs1.progwml6.com/files/maven/")
            }
        }
        forRepository {
            maven {
                name = "ModMaven"
                url = uri("https://modmaven.dev")
            }
        }
        filter {
            includeGroup("mezz.jei")
        }
    }
    exclusiveContent {
        forRepository {
            maven("https://cursemaven.com")
        }
        filter {
            includeGroup("curse.maven")
        }
    }
}

val embed by configurations.creating {
    isCanBeConsumed = false
    isCanBeResolved = true
    isTransitive = true
}

dependencies {
    implementation(project(":annotations"))
    embed(project(":annotations"))
    if (!isAtLeast26_1) {
        "additionalRuntimeClasspath"(project(":annotations"))
    }
    annotationProcessor(project(path = ":annotation-processor", configuration = "shadow"))

    if (isForge) {
        val mixinextrasVersion = property("mixinextras_version").toString()
        implementation("io.github.llamalad7:mixinextras-common:${mixinextrasVersion}")
        annotationProcessor("net.fabricmc:sponge-mixin:0.12.5+mixin.0.8.5")
        annotationProcessor("io.github.llamalad7:mixinextras-common:${mixinextrasVersion}")
        implementation("io.github.llamalad7:mixinextras-forge:${mixinextrasVersion}")
        "jarJar"("io.github.llamalad7:mixinextras-forge:${mixinextrasVersion}")
    }

    // Legacy Forge deobfuscates mod dependencies through its own configuration.
    val modCompileOnly = if (isForge) "modCompileOnly" else "compileOnly"
    val jei_version = property("jei_version").toString()
    val jei_minecraft_version = findProperty("jei_minecraft_version")?.toString() ?: minecraft_version
    modCompileOnly("mezz.jei:jei-${jei_minecraft_version}-${loader}:${jei_version}")
    modCompileOnly("curse.maven:spark-361579:${property("spark_version")}")
    modCompileOnly("curse.maven:ctm-267602:${property("ctm_version")}")
    modCompileOnly("curse.maven:ldlib-626676:${property("ldlib_version")}")
    modCompileOnly("curse.maven:supermartijncore-454372:4455391")
    if (!isAtLeast26_1) {
        modCompileOnly("curse.maven:patchouli-306770:6164575")
    }
    modCompileOnly("curse.maven:cofhcore-69162:5374122")
    modCompileOnly("curse.maven:resourcefullib-570073:5659871")
    modCompileOnly("curse.maven:kubejs-238086:5853326")
    modCompileOnly(property("terrablender_dependency").toString())
}

tasks.named<Jar>("jar") {
    from(embed.map { if (it.isDirectory) it else zipTree(it) })
}

val checkDanglingMixinPackageInfo by tasks.registering {
    val mixinDir = rootProject.file("src/main/java/org/embeddedt/modernfix/common/mixin")
    inputs.dir(mixinDir)
    doLast {
        val dangling = mutableListOf<File>()
        mixinDir.walkTopDown()
            .filter { it.name == "package-info.java" }
            .forEach { pkgInfo ->
                val dir = pkgInfo.parentFile
                val hasOtherJava = dir.listFiles { f -> f.name != "package-info.java" && f.extension == "java" }?.isNotEmpty() == true
                val hasSubpackage = dir.listFiles { f -> f.isDirectory }?.isNotEmpty() == true
                // A package holding only a package-info.java declares an option that has no mixins.
                val declaresOption = pkgInfo.readText().contains("@ModOption")
                if (!hasOtherJava && !hasSubpackage && !declaresOption) {
                    dangling += pkgInfo
                }
            }
        if (dangling.isNotEmpty()) {
            throw GradleException(
                "Dangling package-info.java files found (no sibling classes, subpackages or @ModOption):\n" +
                dangling.joinToString("\n") { "  ${it.relativeTo(rootDir)}" }
            )
        }
    }
}

// The AP names the mixin config "<rootProject.name>-<project.name>.mixins.json", which must stay
// "modernfix-modernfix.mixins.json" whichever version project is compiling.
tasks.withType<JavaCompile>().configureEach {
    if (!name.lowercase().contains("test")) {
        dependsOn(checkDanglingMixinPackageInfo)
        options.compilerArgs.addAll(
            listOf(
                "-ArootProject.name=${rootProject.name}",
                "-Aproject.name=${rootProject.name}",
                "-Amixin.compatibilityLevel=$mixinCompatibilityLevel",
                // Only package-info classes with annotations read at runtime are needed; @ModOption is source-only.
                "-Xpkginfo:nonempty"
            )
        )
    }
}

sourceSets {
    main {
        resources.srcDir(
            layout.buildDirectory.dir("generated/sources/annotationProcessor/java/main/resources")
        )
    }
}

tasks.named<ProcessResources>("processResources") {
    dependsOn(tasks.named("compileJava"))

    inputs.property("version", project.version)

    filesMatching(listOf("META-INF/mods.toml", "META-INF/neoforge.mods.toml")) {
        expand("version" to project.version)
    }

    // Option names and descriptions come from the @ModOption annotations, via the annotation processor.
    val optionLang = layout.buildDirectory.file("generated/sources/annotationProcessor/java/main/option_lang.json")
    inputs.file(optionLang)
    doLast {
        val langFile = destinationDir.resolve("assets/modernfix/lang/en_us.json")
        val slurper = groovy.json.JsonSlurper()
        @Suppress("UNCHECKED_CAST")
        val generated = slurper.parse(optionLang.get().asFile) as Map<String, String>
        @Suppress("UNCHECKED_CAST")
        val duplicated = (slurper.parse(langFile) as Map<String, String>).keys.filter { it in generated }
        if (duplicated.isNotEmpty()) {
            throw GradleException("en_us.json defines keys generated from @ModOption: $duplicated")
        }
        val generatedLines = generated.entries.joinToString(",\n") { (key, value) ->
            "  ${groovy.json.JsonOutput.toJson(key)}: ${groovy.json.JsonOutput.toJson(value)}"
        }
        langFile.writeText(langFile.readText().trimEnd().removeSuffix("}").trimEnd() + ",\n" + generatedLines + "\n}\n")
    }
}

// The jar a player installs: Legacy Forge needs the SRG-named reobfJar, NeoForge runs Mojang names directly.
val finalJarTask = if (isForge) "reobfJar" else "jar"

tasks.register<Copy>("copyJarNameConsistent") {
    from(tasks.named<Jar>(finalJarTask).get().outputs.files)
    into(project.file("build/libs"))
    rename { _ -> "modernfix-" + project.name + "-latest.jar" }
}

tasks.register<Copy>("copyJarToBin") {
    from(tasks.named<Jar>(finalJarTask).get().outputs.files)
    into(rootProject.file("bin"))
    mustRunAfter(tasks.named("copyJarNameConsistent"))
}

tasks.named("build") {
    dependsOn("copyJarToBin", "copyJarNameConsistent")
}

publishMods {
    file.set(tasks.named<Jar>(finalJarTask).flatMap { it.archiveFile })
    displayName.set(tasks.named<Jar>(finalJarTask).flatMap { it.archiveFileName })
    changelog = "Please check the [GitHub wiki](https://github.com/embeddedt/ModernFix/wiki/Changelog) for major changes."
    type = STABLE

    modLoaders.add(loader)

    curseforge {
        projectId = "790626"
        projectSlug = "modernfix"
        accessToken = providers.environmentVariable("CURSEFORGE_TOKEN")
        minecraftVersions.add(minecraft_version)
        client = true
        server = true
    }
    modrinth {
        projectId = "nmDcB62a"
        accessToken = providers.environmentVariable("MODRINTH_TOKEN")
        minecraftVersions.add(minecraft_version)
        environment = CLIENT_OR_SERVER_PREFERS_BOTH
    }
}

tasks.named("publishMods") {
    dependsOn(finalJarTask)
}
