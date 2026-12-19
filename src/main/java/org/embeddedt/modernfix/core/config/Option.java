package org.embeddedt.modernfix.core.config;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.Set;

public class Option<T> {
    /**
     * The sources an option's value can come from. Each source sets its own layer, and the effective value is taken from
     * the highest-precedence layer that is set, falling back to the default.
     */
    public enum Layer {
        JVM, MOD, GLOBAL, FILE
    }

    private static final boolean ALLOW_OVERRIDE_OVERRIDES = Boolean.getBoolean("modernfix.unsupported.allowOverriding");

    private static final Layer[] PRECEDENCE = ALLOW_OVERRIDE_OVERRIDES
            ? new Layer[] { Layer.JVM, Layer.GLOBAL, Layer.FILE, Layer.MOD }
            : new Layer[] { Layer.JVM, Layer.MOD, Layer.GLOBAL, Layer.FILE };

    private final String name;
    private final OptionType<T> type;
    private final T defaultValue;
    private final EnumMap<Layer, T> values = new EnumMap<>(Layer.class);

    // Cached so reading the value is a field load; recomputed whenever a layer changes.
    private T value;
    private Layer winningLayer;

    private Set<String> modDefined = null;
    private Option<?> parent = null;

    public Option(String name, OptionType<T> type, T defaultValue) {
        this.name = name;
        this.type = type;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public OptionType<T> getType() {
        return this.type;
    }

    public T getDefaultValue() {
        return this.defaultValue;
    }

    /**
     * Returns the effective value of this option.
     */
    public T getValue() {
        return this.value;
    }

    /**
     * Returns the layer the effective value comes from, or null if the default is in effect.
     */
    public Layer getWinningLayer() {
        return this.winningLayer;
    }

    private void updateValue() {
        this.winningLayer = null;
        this.value = this.defaultValue;
        for (Layer layer : PRECEDENCE) {
            if (this.values.containsKey(layer)) {
                this.winningLayer = layer;
                this.value = this.values.get(layer);
                return;
            }
        }
    }

    /**
     * Returns the highest-precedence layer above {@link Layer#FILE} that is set, or null if the config file decides the
     * effective value.
     */
    public Layer getLayerOverridingFile() {
        for (Layer layer : PRECEDENCE) {
            if (layer == Layer.FILE) {
                return null;
            }
            if (this.values.containsKey(layer)) {
                return layer;
            }
        }
        return null;
    }

    public T getValue(Layer layer) {
        return this.values.get(layer);
    }

    public void setValue(Layer layer, T value) {
        this.values.put(layer, value);
        this.updateValue();
    }

    public void clearValue(Layer layer) {
        this.values.remove(layer);
        this.updateValue();
    }

    public void setFromString(Layer layer, String value) {
        this.setValue(layer, this.type.parse(value));
    }

    public void addModOverride(T value, String modId) {
        this.setValue(Layer.MOD, value);

        if (this.modDefined == null) {
            this.modDefined = new LinkedHashSet<>();
        }

        this.modDefined.add(modId);
    }

    public String serialize(T value) {
        return this.type.serialize(value);
    }

    @SuppressWarnings("unchecked")
    public <U> Option<U> asType(Class<U> type) {
        if (this.type.type() != type) {
            throw new IllegalStateException("Option '" + this.name + "' is not an option of type " + type.getName());
        }
        return (Option<U>) this;
    }

    public Option<Boolean> asBoolean() {
        return asType(Boolean.class);
    }

    public void setParent(Option<?> option) {
        this.parent = option;
    }

    public Option<?> getParent() {
        return this.parent;
    }

    public int getDepth() {
        if(this.parent == null)
            return 0;
        else
            return this.parent.getDepth() + 1;
    }

    /**
     * Checks if this option will effectively be disabled (regardless of its own status)
     * by the parent rule being disabled.
     */
    public boolean isEffectivelyDisabledByParent() {
        return this.parent != null && (this.parent.type == OptionType.BOOLEAN && (!this.parent.asBoolean().getValue() || this.parent.isEffectivelyDisabledByParent()));
    }

    public boolean isOverridden() {
        return this.getWinningLayer() != null;
    }

    /**
     * Whether the config file sets this option, even to its default value.
     */
    public boolean isUserDefined() {
        return this.values.containsKey(Layer.FILE);
    }

    public boolean isModDefined() {
        return this.values.containsKey(Layer.MOD);
    }

    public String getName() {
        return this.name;
    }

    public String getSelfName() {
        if(this.parent == null)
            return this.name;
        else
            return this.name.substring(this.parent.getName().length() + 1);
    }

    public Collection<String> getDefiningMods() {
        return this.modDefined != null ? Collections.unmodifiableCollection(this.modDefined) : Collections.emptyList();
    }
}
