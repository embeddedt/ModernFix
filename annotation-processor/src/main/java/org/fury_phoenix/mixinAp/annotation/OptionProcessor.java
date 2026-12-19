package org.fury_phoenix.mixinAp.annotation;

import com.google.auto.service.AutoService;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.io.Writer;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.Processor;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.PackageElement;
import javax.lang.model.element.TypeElement;
import javax.tools.Diagnostic;
import javax.tools.StandardLocation;

import org.embeddedt.modernfix.annotation.ModOption;

/**
 * Collects {@link ModOption} declarations into {@code resources/modernfix/options.json} (shipped, read by the config
 * at runtime) and {@code option_lang.json} (the generated en_us keys, merged into en_us.json by the build).
 */
@SupportedAnnotationTypes({"org.spongepowered.asm.mixin.Mixin", "org.embeddedt.modernfix.annotation.ModOption"})
@AutoService(Processor.class)
public class OptionProcessor extends AbstractProcessor {
    private static final String MIXIN_ROOT = ".mixin.";

    private final Map<String, PackageElement> optionPackages = new TreeMap<>();
    private final Map<String, Element> mixinPackages = new HashMap<>();

    @Override
    public SourceVersion getSupportedSourceVersion() {
        return SourceVersion.latest();
    }

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        for (TypeElement annotation : annotations) {
            boolean isOption = annotation.getQualifiedName().contentEquals(ModOption.class.getName());
            for (Element element : roundEnv.getElementsAnnotatedWith(annotation)) {
                PackageElement pkg = processingEnv.getElementUtils().getPackageOf(element);
                String name = optionName(pkg);
                if (name == null) {
                    error(element, (isOption ? "@ModOption" : "Mixin") + " is outside the mixin package");
                } else if (isOption) {
                    optionPackages.put(name, pkg);
                } else {
                    mixinPackages.putIfAbsent(name, element);
                }
            }
        }
        if (roundEnv.processingOver() && !optionPackages.isEmpty()) {
            validate();
            try {
                write();
            } catch (IOException e) {
                processingEnv.getMessager().printMessage(Diagnostic.Kind.ERROR, "Could not write option files: " + e);
            }
        }
        return false;
    }

    private static String optionName(PackageElement pkg) {
        String pkgName = pkg.getQualifiedName().toString();
        int idx = pkgName.indexOf(MIXIN_ROOT);
        return idx < 0 ? null : "mixin." + pkgName.substring(idx + MIXIN_ROOT.length());
    }

    private void validate() {
        for (Map.Entry<String, Element> entry : mixinPackages.entrySet()) {
            if (!optionPackages.containsKey(entry.getKey())) {
                error(entry.getValue(), "Package " + entry.getKey() + " has mixins but no package-info.java with @ModOption");
            }
        }
        for (Map.Entry<String, PackageElement> entry : optionPackages.entrySet()) {
            String name = entry.getKey();
            ModOption option = entry.getValue().getAnnotation(ModOption.class);
            if (option.description().isBlank()) {
                error(entry.getValue(), "@ModOption for " + name + " has no description");
            }
            // mixin.<category>.<option> is a top-level option; anything deeper is a sub-option of its parent package
            int lastDot = name.lastIndexOf('.');
            if (name.chars().filter(c -> c == '.').count() > 2 && !optionPackages.containsKey(name.substring(0, lastDot))) {
                error(entry.getValue(), "Option " + name + " is nested under " + name.substring(0, lastDot) + ", which is not an option");
            }
        }
    }

    private void write() throws IOException {
        JsonObject options = new JsonObject();
        JsonObject lang = new JsonObject();
        for (Map.Entry<String, PackageElement> entry : optionPackages.entrySet()) {
            String name = entry.getKey();
            ModOption option = entry.getValue().getAnnotation(ModOption.class);
            JsonObject json = new JsonObject();
            json.addProperty("defaultValue", Boolean.toString(option.defaultEnabled()));
            if (option.enabledInDev()) {
                json.addProperty("enabledInDev", true);
            }
            if (option.disabledWithMods().length > 0) {
                JsonArray mods = new JsonArray();
                Arrays.stream(option.disabledWithMods()).forEach(mods::add);
                json.add("disabledWithMods", mods);
            }
            options.add(name, json);
            if (!option.name().isEmpty()) {
                lang.addProperty("modernfix.option.name." + name, option.name());
            }
            lang.addProperty("modernfix.option." + name, joinLines(option.description()));
        }
        writeJson("resources/modernfix/options.json", options);
        writeJson("option_lang.json", lang);
    }

    /**
     * Joins the lines of a text block into paragraphs separated by blank lines.
     */
    static String joinLines(String text) {
        return Arrays.stream(text.strip().split("\n\\s*\n"))
                .map(paragraph -> Arrays.stream(paragraph.split("\n"))
                        .map(String::strip)
                        .collect(Collectors.joining(" ")))
                .collect(Collectors.joining("\n\n"));
    }

    private void writeJson(String path, JsonObject json) throws IOException {
        try (Writer writer = processingEnv.getFiler().createResource(StandardLocation.SOURCE_OUTPUT, "", path).openWriter()) {
            writer.write(new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(json));
            writer.write("\n");
        }
    }

    private void error(Element element, String message) {
        processingEnv.getMessager().printMessage(Diagnostic.Kind.ERROR, message, element);
    }
}
