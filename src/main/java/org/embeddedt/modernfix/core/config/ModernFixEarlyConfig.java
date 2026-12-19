package org.embeddedt.modernfix.core.config;

import com.google.common.base.Splitter;
import com.google.common.collect.*;
import com.google.gson.*;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.apache.commons.lang3.SystemUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.embeddedt.modernfix.annotation.ClientOnlyMixin;
import org.embeddedt.modernfix.annotation.FeatureLevel;
import org.embeddedt.modernfix.annotation.IgnoreOutsideDev;
import org.embeddedt.modernfix.annotation.RequiresFeatureLevel;
import org.embeddedt.modernfix.annotation.RequiresMod;
import org.embeddedt.modernfix.core.ModernFixMixinPlugin;
import org.embeddedt.modernfix.platform.ModernFixPlatformHooks;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.Mixin;

import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class ModernFixEarlyConfig {
    static final Logger LOGGER = LogManager.getLogger("ModernFixConfig");

    private final Map<String, Option<?>> options = new HashMap<>();
    private final Multimap<String, Option<?>> optionsByGroup = HashMultimap.create();

    private static final boolean ALLOW_OVERRIDE_OVERRIDES = Boolean.getBoolean("modernfix.unsupported.allowOverriding");

    public static final boolean OPTIFINE_PRESENT;

    private File configFile;

    static {
        boolean hasOfClass = false;
        try {
            Class.forName("optifine.OptiFineTransformationService");
            hasOfClass = true;
        } catch(Throwable e) {
        }
        OPTIFINE_PRESENT = hasOfClass;
    }

    private static boolean modPresent(String modId) {
        if(modId.equals("optifine"))
            return OPTIFINE_PRESENT;
        else
            return ModernFixPlatformHooks.INSTANCE.modPresent(modId);
    }

    private static final String MIXIN_DESC = Type.getDescriptor(Mixin.class);
    private static final String MIXIN_CLIENT_ONLY_DESC = Type.getDescriptor(ClientOnlyMixin.class);
    private static final String MIXIN_REQUIRES_MOD_DESC = Type.getDescriptor(RequiresMod.class);
    private static final String MIXIN_DEV_ONLY_DESC = Type.getDescriptor(IgnoreOutsideDev.class);
    private static final String FEATURE_LEVEL_ANNOTATION_DESC = Type.getDescriptor(RequiresFeatureLevel.class);

    //? if forge
    private static final Pattern PLATFORM_PREFIX = Pattern.compile("(forge|fabric|common)\\.");
    //? else
    //private static final Pattern PLATFORM_PREFIX = Pattern.compile("(neoforge|fabric|common)\\.");

    public static String sanitize(String mixinClassName) {
        return PLATFORM_PREFIX.matcher(mixinClassName).replaceFirst("");
    }

    private final Map<String, String> mixinsMissingMods = new Object2ObjectOpenHashMap<>();

    private final Map<String, FeatureLevel> mixinsRequiringLowerStability = new Object2ObjectOpenHashMap<>();

    private static class PackageMetadata {
        String requiredModId;
        FeatureLevel requiredLevel;
    }

    private final Map<String, PackageMetadata> packageMetadataCache = new HashMap<>();

    public static boolean isFabric = ModernFixEarlyConfig.class.getClassLoader().getResourceAsStream("modernfix-fabric.mixins.json") != null;

    public Map<String, String> getPermanentlyDisabledMixins() {
        return mixinsMissingMods;
    }

    @SuppressWarnings("unchecked")
    private static <T> T getAnnotationValue(AnnotationNode ann, String key) {
        if (ann.values == null) return null;
        for (int i = 0; i < ann.values.size(); i += 2) {
            if (ann.values.get(i).equals(key)) return (T) ann.values.get(i + 1);
        }
        return null;
    }

    private PackageMetadata loadPackageMetadata(String packageResourcePath) {
        String classPath = packageResourcePath + "/package-info.class";
        try (InputStream stream = ModernFixEarlyConfig.class.getClassLoader().getResourceAsStream(classPath)) {
            if (stream == null) return new PackageMetadata();
            ClassReader reader = new ClassReader(stream);
            ClassNode node = new ClassNode();
            reader.accept(node, ClassReader.SKIP_CODE | ClassReader.SKIP_FRAMES | ClassReader.SKIP_DEBUG);
            PackageMetadata meta = new PackageMetadata();
            List<AnnotationNode> annotations = new ArrayList<>();
            if (node.invisibleAnnotations != null) annotations.addAll(node.invisibleAnnotations);
            if (node.visibleAnnotations != null) annotations.addAll(node.visibleAnnotations);
            for (AnnotationNode annotation : annotations) {
                if (Objects.equals(annotation.desc, MIXIN_REQUIRES_MOD_DESC)) {
                    meta.requiredModId = getAnnotationValue(annotation, "value");
                } else if (Objects.equals(annotation.desc, FEATURE_LEVEL_ANNOTATION_DESC)) {
                    String[] enumVal = getAnnotationValue(annotation, "value");
                    meta.requiredLevel = FeatureLevel.valueOf(enumVal[1]);
                }
            }
            return meta;
        } catch (IOException e) {
            LOGGER.error("Error scanning package-info " + classPath, e);
            return new PackageMetadata();
        }
    }

    private PackageMetadata getOrLoadPackageMetadata(String packageResourcePath) {
        return packageMetadataCache.computeIfAbsent(packageResourcePath, this::loadPackageMetadata);
    }

    private void scanForAndBuildMixinOptions() {
        List<String> configFiles = ImmutableList.of("modernfix-modernfix.mixins.json");
        List<String> mixinPaths = new ArrayList<>();
        for(String configFile : configFiles) {
            InputStream stream = ModernFixEarlyConfig.class.getClassLoader().getResourceAsStream(configFile);
            if(stream == null)
                continue;
            try(Reader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                JsonObject configObject = (JsonObject)new JsonParser().parse(reader);
                List<JsonElement> mixinList = Stream.of("mixins", "client")
                        .map(key -> Optional.ofNullable(configObject.getAsJsonArray(key)))
                        .flatMap(arr -> arr.map(jsonElements -> StreamSupport.stream(jsonElements.spliterator(), false)).orElseGet(Stream::of))
                        .collect(Collectors.toList());
                String packageName = configObject.get("package").getAsString().replace('.', '/');
                for(JsonElement mixin : mixinList) {
                    mixinPaths.add(packageName + "/" + mixin.getAsString().replace('.', '/') + ".class");
                }
            } catch(IOException | JsonParseException e) {
                LOGGER.error("Error loading config " + configFile, e);
            }
        }
        Splitter dotSplitter = Splitter.on('.');
        for(String mixinPath : mixinPaths) {
            try(InputStream stream = ModernFixEarlyConfig.class.getClassLoader().getResourceAsStream(mixinPath)) {
                ClassReader reader = new ClassReader(stream);
                ClassNode node = new ClassNode();
                reader.accept(node,  ClassReader.SKIP_CODE | ClassReader.SKIP_FRAMES | ClassReader.SKIP_DEBUG);
                if(node.invisibleAnnotations == null)
                    return;
                boolean isMixin = false, isClientOnly = false, requiredModPresent = true, isDevOnly = false;
                String requiredModId = "";
                FeatureLevel requiredLevel = FeatureLevel.GA;
                for(AnnotationNode annotation : node.invisibleAnnotations) {
                    if(Objects.equals(annotation.desc, MIXIN_DESC)) {
                        isMixin = true;
                    } else if(Objects.equals(annotation.desc, MIXIN_CLIENT_ONLY_DESC)) {
                        isClientOnly = true;
                    } else if(Objects.equals(annotation.desc, MIXIN_REQUIRES_MOD_DESC)) {
                        String modId = getAnnotationValue(annotation, "value");
                        if(modId != null) {
                            requiredModPresent = modId.startsWith("!") ? !modPresent(modId.substring(1)) : modPresent(modId);
                            requiredModId = modId;
                        }
                    } else if(Objects.equals(annotation.desc, MIXIN_DEV_ONLY_DESC)) {
                        isDevOnly = true;
                    } else if(Objects.equals(annotation.desc, FEATURE_LEVEL_ANNOTATION_DESC)) {
                        // ASM stores enum annotation values as String[]{typeDescriptor, constantName}
                        String[] enumVal = getAnnotationValue(annotation, "value");
                        requiredLevel = FeatureLevel.valueOf(enumVal[1]);
                    }
                }
                // Merge constraints from ancestor package-info files (up to the mixin root)
                String classPackagePath = mixinPath.substring(0, mixinPath.lastIndexOf('/'));
                int mixinRootEnd = classPackagePath.indexOf("/mixin");
                if (mixinRootEnd >= 0) {
                    String mixinRoot = classPackagePath.substring(0, mixinRootEnd + "/mixin".length());
                    String walkPkg = mixinRoot;
                    while (walkPkg.length() < classPackagePath.length()) {
                        int nextSlash = classPackagePath.indexOf('/', walkPkg.length() + 1);
                        walkPkg = (nextSlash == -1) ? classPackagePath : classPackagePath.substring(0, nextSlash);
                        PackageMetadata pkgMeta = getOrLoadPackageMetadata(walkPkg);
                        if (requiredModPresent && pkgMeta.requiredModId != null) {
                            boolean present = pkgMeta.requiredModId.startsWith("!")
                                    ? !modPresent(pkgMeta.requiredModId.substring(1))
                                    : modPresent(pkgMeta.requiredModId);
                            if (!present) {
                                requiredModPresent = false;
                                requiredModId = pkgMeta.requiredModId;
                            }
                        }
                        if (pkgMeta.requiredLevel != null && pkgMeta.requiredLevel.ordinal() > requiredLevel.ordinal()) {
                            requiredLevel = pkgMeta.requiredLevel;
                        }
                    }
                }
                if(isMixin && (!isDevOnly || ModernFixPlatformHooks.INSTANCE.isDevEnv())) {
                    String mixinClassName = sanitize(node.name.replace('/', '.')).replace("org.embeddedt.modernfix.mixin.", "");
                    if(!requiredModPresent)
                        mixinsMissingMods.put(mixinClassName, requiredModId);
                    else if(isClientOnly && !ModernFixPlatformHooks.INSTANCE.isClient())
                        mixinsMissingMods.put(mixinClassName, "[not client]");

                    // Store the required stability level so it can be checked later
                    if (requiredLevel != FeatureLevel.GA) {
                        mixinsRequiringLowerStability.put(mixinClassName, requiredLevel);
                    }
                }
            } catch(IOException e) {
                LOGGER.error("Error scanning file " + mixinPath, e);
            }
        }
    }

    private static final boolean isDevEnv = ModernFixPlatformHooks.INSTANCE.isDevEnv();

    private static class DeclaredOption {
        String defaultValue = "true";
        boolean enabledInDev;
        List<String> disabledWithMods = List.of();
    }

    private Map<String, DeclaredOption> declaredOptions;

    /**
     * The config file's text when last read or written, so it is only written when its contents would change.
     */
    private String fileText;

    /**
     * Values in the config file that can't be parsed for their option. They are written back as they were.
     */
    private final Map<String, String> invalidFileValues = new TreeMap<>();

    /**
     * Entries in the config file that don't name an option, written back in their own section.
     */
    private final Map<String, String> unrecognizedFileValues = new TreeMap<>();

    private static Map<String, DeclaredOption> loadDeclaredOptions() {
        try(InputStream stream = ModernFixEarlyConfig.class.getResourceAsStream("/modernfix/options.json")) {
            if(stream == null)
                throw new FileNotFoundException("options.json");
            Map<String, DeclaredOption> declared = new LinkedHashMap<>();
            JsonObject object = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            Gson gson = new Gson();
            for(Map.Entry<String, JsonElement> entry : object.entrySet()) {
                declared.put(entry.getKey(), gson.fromJson(entry.getValue(), DeclaredOption.class));
            }
            return declared;
        } catch(IOException | RuntimeException e) {
            throw new IllegalStateException("Could not load ModernFix option declarations", e);
        }
    }

    private ModernFixEarlyConfig(File file) {
        this.configFile = file;
        this.scanForAndBuildMixinOptions();
        this.declaredOptions = loadDeclaredOptions();
        for(Map.Entry<String, DeclaredOption> entry : declaredOptions.entrySet()) {
            String optionName = entry.getKey();
            DeclaredOption declared = entry.getValue();
            boolean defaultEnabled = OptionType.BOOLEAN.parse(declared.defaultValue) || (declared.enabledInDev && isDevEnv);
            Option<Boolean> option = new Option<>(optionName, OptionType.BOOLEAN, defaultEnabled);
            this.options.put(optionName, option);
            this.optionsByGroup.put(OptionGroups.getGroup(optionName), option);
        }
        for(BuiltInOptions.Declaration<?> declaration : BuiltInOptions.DECLARATIONS) {
            this.options.put(declaration.name(), declaration.create());
        }
        for(Map.Entry<String, Option<?>> entry : this.options.entrySet()) {
            int idx = entry.getKey().lastIndexOf('.');
            if(idx <= 0)
                continue;
            String potentialParentKey = entry.getKey().substring(0, idx);
            Option<?> potentialParent = this.options.get(potentialParentKey);
            if(potentialParent != null) {
                entry.getValue().setParent(potentialParent);
            }
        }
        for(Map.Entry<String, DeclaredOption> entry : declaredOptions.entrySet()) {
            disableIfModPresent(entry.getKey(), entry.getValue().disabledWithMods);
        }

        checkBlockstateCacheRebuilds();
        checkModelDataManager();
    }

    private void checkBlockstateCacheRebuilds() {
        if(!ModernFixPlatformHooks.INSTANCE.isDevEnv())
            return;
        try {
            URL deobfClass = isFabric ?
                    ModernFixEarlyConfig.class.getResource("/net/minecraft/world/level/Level.class") :
                    ModernFixEarlyConfig.class.getClassLoader().getResource("/net/minecraft/world/level/Level.class");
            if(deobfClass == null) {
                LOGGER.warn("We are in a non-Mojmap dev environment. Disabling blockstate cache patch");
                this.options.get("mixin.perf.reduce_blockstate_cache_rebuilds").asBoolean().addModOverride(false, "[not mojmap]");
            }
        } catch(Throwable e) {
            e.printStackTrace();
        }
    }

    private void checkModelDataManager() {
        if(!isFabric && modPresent("rubidium") && !modPresent("embeddium")) {
            Option<?> option = this.options.get("mixin.bugfix.model_data_manager_cme");
            if(option != null) {
                LOGGER.warn("ModelDataManager bugfixes have been disabled to prevent broken rendering with Rubidium installed. Please migrate to Embeddium.");
                option.asBoolean().addModOverride(false, "rubidium");
            }
        }
    }

    private void disableIfModPresent(String configName, List<String> ids) {
        for(String id : ids) {
            if(!ModernFixPlatformHooks.INSTANCE.isEarlyLoadingNormally() || modPresent(id)) {
                Option<?> option = this.options.get(configName);
                if(option != null)
                    option.asBoolean().addModOverride(false, id);
            }
        }
    }

    private void readJVMProperties() {
        for(String optionKey : this.options.keySet()) {
            String value = System.getProperty("modernfix.config." + optionKey);
            if(value == null || value.length() == 0)
                continue;
            try {
                this.options.get(optionKey).setFromString(Option.Layer.JVM, value);
                ModernFixMixinPlugin.instance.logger.info("Configured {} to '{}' via JVM property.", optionKey, value);
            } catch(RuntimeException e) {
                ModernFixMixinPlugin.instance.logger.warn("Invalid value '{}' for JVM property '{}', ignoring", value, optionKey);
            }
        }
    }

    private void readGlobalProperties() {
        try {
            Path minecraftFolder;
            if (SystemUtils.IS_OS_MAC) {
                minecraftFolder = Paths.get(System.getProperty("user.home"), "Library", "Application Support", "minecraft");
            } else if (SystemUtils.IS_OS_WINDOWS) {
                minecraftFolder = Paths.get(System.getenv("APPDATA"), ".minecraft");
            } else {
                minecraftFolder = Paths.get(System.getProperty("user.home"), ".minecraft");
            }
            Path globalPropsFile = minecraftFolder.resolve("global").resolve("modernfix-global-mixins.properties");
            if (Files.exists(globalPropsFile)) {
                Properties properties = new Properties();
                try (var is = Files.newInputStream(globalPropsFile)) {
                    properties.load(is);
                }
                if (!properties.isEmpty()) {
                    LOGGER.info("Global properties specified: [{}]", properties.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue()).collect(Collectors.joining(", ")));
                    Map<String, String> values = new TreeMap<>();
                    properties.forEach((key, value) -> values.put((String)key, (String)value));
                    readProperties(values, Option.Layer.GLOBAL);
                }
            }
        } catch (Exception e) {
            LOGGER.error("Error reading global properties file", e);
        }
    }

    private void readProperties(Map<String, String> values, Option.Layer layer) {
        for (Map.Entry<String, String> entry : values.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();

            Option<?> option = this.options.get(key);

            if (option == null) {
                LOGGER.warn("No configuration key exists with name '{}', ignoring", key);
                if (layer == Option.Layer.FILE) {
                    this.unrecognizedFileValues.put(key, value);
                }
                continue;
            }

            try {
                option.setFromString(layer, value);
            } catch(RuntimeException e) {
                LOGGER.warn("Invalid value '{}' encountered for configuration key '{}', ignoring", value, key);
                if (layer == Option.Layer.FILE) {
                    this.invalidFileValues.put(key, value);
                }
                continue;
            }

            if (!ALLOW_OVERRIDE_OVERRIDES && option.isModDefined())
                LOGGER.warn("Option '{}' already disabled by a mod. Ignoring user configuration", key);
        }
    }

    /**
     * Sets the value the config file holds for an option.
     */
    public <T> void setFileValue(Option<T> option, T value) {
        option.setValue(Option.Layer.FILE, value);
        this.invalidFileValues.remove(option.getName());
    }

    /**
     * Removes the option from the config file, so its default applies.
     */
    public void resetFileValue(Option<?> option) {
        option.clearValue(Option.Layer.FILE);
        this.invalidFileValues.remove(option.getName());
    }

    /**
     * Returns the effective option for the specified class name. This traverses the package path of the given mixin
     * and checks each root for configuration rules. If a configuration rule disables a package, all mixins located in
     * that package and its children will be disabled. The effective option is that of the highest-priority rule, either
     * a enable rule at the end of the chain or a disable rule at the earliest point in the chain.
     *
     * @return Null if no options matched the given mixin name, otherwise the effective option for this Mixin
     */
    public Option<?> getEffectiveOptionForMixin(String mixinClassName) {
        int lastSplit = 0;
        int nextSplit;

        Option<?> rule = null;

        while ((nextSplit = mixinClassName.indexOf('.', lastSplit)) != -1) {
            String key = getMixinRuleName(mixinClassName.substring(0, nextSplit));

            Option<?> candidate = this.options.get(key);

            if (candidate != null && candidate.getType() == OptionType.BOOLEAN) {
                rule = candidate;

                if (!rule.asBoolean().getValue()) {
                    return rule;
                }
            }

            lastSplit = nextSplit + 1;
        }

        return rule;
    }

    /**
     * Loads the configuration file from the specified location. The file is then rewritten if it is missing or its
     * contents are out of date, e.g. after an update changed an option.
     */
    public static ModernFixEarlyConfig load(File file) {
        ModernFixEarlyConfig config = new ModernFixEarlyConfig(file);
        if(!Boolean.getBoolean("modernfix.ignoreConfigForTesting")) {
            if(ALLOW_OVERRIDE_OVERRIDES)
                LOGGER.fatal("JVM argument given to override mod overrides. Issues opened with this option present will be ignored unless they can be reproduced without.");

            try {
                ConfigFile.Contents contents = ConfigFile.read(file.toPath());
                config.fileText = contents.text();
                config.readProperties(contents.values(), Option.Layer.FILE);
            } catch (IOException e) {
                throw new RuntimeException("Could not load config file", e);
            }

            try {
                config.save();
            } catch (IOException e) {
                LOGGER.warn("Could not write configuration file", e);
            }

            config.readGlobalProperties();
            config.readJVMProperties();

            config.finalizeLoad();
        }

        return config;
    }

    /**
     * Called after all properties have been read.
     */
    public void finalizeLoad() {
        var stabilityLevel = this.getOptionValue(BuiltInOptions.STABILITY_LEVEL, FeatureLevel.class);
        for (var entry : mixinsRequiringLowerStability.entrySet()) {
            if (!stabilityLevel.isAtLeast(entry.getValue())) {
                mixinsMissingMods.put(entry.getKey(), "[feature level: requires " + entry.getValue() + "]");
            }
        }
    }

    public void save() throws IOException {
        String text = this.render();
        if (ConfigFile.writeIfChanged(this.configFile.toPath(), this.fileText, text)) {
            this.fileText = text;
        }
    }

    private String render() {
        Map<String, String> descriptions = ConfigFile.loadDescriptions();
        Map<String, ConfigFile.Docs> docs = new HashMap<>();
        for (Map.Entry<String, DeclaredOption> entry : this.declaredOptions.entrySet()) {
            DeclaredOption declared = entry.getValue();
            docs.put(entry.getKey(), new ConfigFile.Docs(descriptions.get(entry.getKey()), declared.disabledWithMods,
                    declared.defaultValue, declared.enabledInDev));
        }
        for (BuiltInOptions.Declaration<?> declaration : BuiltInOptions.DECLARATIONS) {
            docs.put(declaration.name(), new ConfigFile.Docs(declaration.description(), List.of(), serializeDefault(declaration), false));
        }

        Map<String, String> fileValues = new HashMap<>(this.invalidFileValues);
        List<Option<?>> listed = new ArrayList<>();
        for (Option<?> option : this.options.values()) {
            String value = serializeFileValue(option);
            if (value != null) {
                fileValues.put(option.getName(), value);
            }
            // mixin.core is required for ModernFix to work, so it is only listed if someone set it anyway
            if (!option.getName().equals("mixin.core") || fileValues.containsKey(option.getName())) {
                listed.add(option);
            }
        }
        return ConfigFile.render(listed, docs, fileValues, this.unrecognizedFileValues);
    }

    private static <T> String serializeDefault(BuiltInOptions.Declaration<T> declaration) {
        return declaration.type().serialize(declaration.defaultValue());
    }

    private static <T> String serializeFileValue(Option<T> option) {
        T value = option.getValue(Option.Layer.FILE);
        return value == null ? null : option.serialize(value);
    }

    private static String getMixinRuleName(String name) {
        return "mixin." + name;
    }

    public int getOptionCount() {
        return this.options.size();
    }

    public int getOptionOverrideCount() {
        return (int) this.options.values()
                .stream()
                .filter(Option::isOverridden)
                .count();
    }

    public Map<String, Option<?>> getOptionMap() {
        return Collections.unmodifiableMap(this.options);
    }

    public Multimap<String, Option<?>> getOptionGroupMap() {
        return Multimaps.unmodifiableMultimap(this.optionsByGroup);
    }

    public <T> T getOptionValue(String optionName, Class<T> type) {
        var option = this.options.get(optionName);

        if (option == null) {
            throw new IllegalStateException("Attempting to read option '" + optionName + "' that is not registered!");
        }

        return option.asType(type).getValue();
    }
}
