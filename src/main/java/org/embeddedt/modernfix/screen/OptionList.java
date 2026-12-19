package org.embeddedt.modernfix.screen;
//~ if >=26.1 'new HoverEvent(HoverEvent.Action.SHOW_TEXT, ' -> 'new HoverEvent.ShowText(' as _

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import org.embeddedt.modernfix.ModernFix;
import org.embeddedt.modernfix.core.ModernFixMixinPlugin;
import org.embeddedt.modernfix.core.config.Option;
import org.embeddedt.modernfix.core.config.OptionGroups;
import org.embeddedt.modernfix.core.config.OptionType;
import org.embeddedt.modernfix.platform.ModernFixPlatformHooks;

import java.io.IOException;
import java.util.*;
//? if >=26.1
//import net.minecraft.client.input.MouseButtonEvent;

public class OptionList extends ContainerObjectSelectionList<OptionList.Entry> {
    private int maxNameWidth = 0;

    private static final int DEPTH_OFFSET = 20;

    private static final Component OPTION_ON = Component.translatable("modernfix.option.on").withStyle(style -> style.withColor(ChatFormatting.GREEN));
    private static final Component OPTION_OFF = Component.translatable("modernfix.option.off").withStyle(style -> style.withColor(ChatFormatting.RED));

    private static final Set<String> OPTIONS_MISSING_HELP = new HashSet<>();

    private ModernFixConfigScreen mainScreen;

    private static MutableComponent getOptionComponent(Option<?> option) {
        String friendlyKey = "modernfix.option.name." + option.getName();
        MutableComponent baseComponent = Component.literal(option.getSelfName());
        if(I18n.exists(friendlyKey))
            return Component.translatable(friendlyKey).withStyle(style -> style.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, baseComponent)));
        else
            return baseComponent;
    }

    public void updateOptionEntryStatuses() {
        for(Entry e : this.children()) {
            if(e instanceof OptionEntry) {
                ((OptionEntry)e).updateStatus();
            }
        }
    }

    private final Set<Option<?>> addedOptions = new HashSet<>();

    private void addOption(Option<?> option) {
        // The config screen only renders boolean toggles for now; skip any non-boolean options.
        if(option.getType() != OptionType.BOOLEAN)
            return;
        if(addedOptions.add(option)) {
            int w = this.minecraft.font.width(getOptionComponent(option)) + DEPTH_OFFSET * option.getDepth();
            this.maxNameWidth = Math.max(w, this.maxNameWidth);
            this.addEntry(new OptionEntry(option.getName(), option));
            ModernFixMixinPlugin.instance.config.getOptionMap().values().stream()
                    .filter(subOption -> subOption.getParent() == option)
                    .sorted(Comparator.comparing(Option::getName))
                    .forEach(this::addOption);
        }
    }

    public OptionList(ModernFixConfigScreen arg, Minecraft arg2) {
        //? if forge
        super(arg2,arg.width + 45, arg.height, 43, arg.height - 32, 20);
        //? else
        //super(arg2,arg.width + 45, arg.height - 52, 20, 20);

        this.mainScreen = arg;

        Multimap<String, Option<?>> optionsByGroup = ModernFixMixinPlugin.instance.config.getOptionGroupMap();
        for(String group : OptionGroups.sort(optionsByGroup.keySet())) {
            // Options directly under the mixin root (mixin.core, mixin.devenv, ...) aren't shown
            List<Option<?>> shown = optionsByGroup.get(group).stream().filter(key -> {
                int dotCount = 0;
                for(char c : key.getName().toCharArray()) {
                    if(c == '.')
                        dotCount++;
                }
                return dotCount >= 2;
            }).sorted(Comparator.comparing(Option::getName)).toList();
            if(shown.isEmpty())
                continue;
            String titleKey = OptionGroups.getTitleKey(group);
            Component title = I18n.exists(titleKey) ? Component.translatable(titleKey) : Component.literal(group);
            if(I18n.exists(titleKey + ".description"))
                title = title.copy().withStyle(Style.EMPTY.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable(titleKey + ".description"))));
            this.addEntry(new CategoryEntry(title));
            shown.forEach(this::addOption);
        }
    }

    //? if <26.1 {
    protected int getScrollbarPosition() {
        return super.getScrollbarPosition() + 15 + 20 + 22;
    }
    //?}

    public int getRowWidth() {
        return super.getRowWidth() + 54;
    }

    class CategoryEntry extends Entry {
        private final Component name;
        private final int width;

        public CategoryEntry(Component component) {
            this.name = component;
            this.width = OptionList.this.minecraft.font.width(this.name);
        }

        //? if <26.1 {
        public void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTicks) {
            Font var10000 = OptionList.this.minecraft.font;
            float x = (float)(OptionList.this.minecraft.screen.width / 2 - this.width / 2);
            int y = top + height - 10;
            guiGraphics.drawString(var10000, this.name, (int)x, y, 16777215);
            /*
            if(mouseX >= x && mouseY >= y && mouseX <= (x + this.width) && mouseY <= (y + OptionList.this.minecraft.font.lineHeight))
                OptionList.this.mainScreen.renderComponentHoverEffect(matrixStack, this.name.getStyle(), mouseX, mouseY);

             */
        }
        //?} else {
        /*public void extractContent(GuiGraphics guiGraphics, int mouseX, int mouseY, boolean isMouseOver, float partialTicks) {
            Font var10000 = OptionList.this.minecraft.font;
            float x = (float)(OptionList.this.minecraft.screen.width / 2 - this.width / 2);
            int y = getY() + getHeight() - 10;
            guiGraphics.text(var10000, this.name, (int)x, y, -1);
            /^
            if(mouseX >= x && mouseY >= y && mouseX <= (x + this.width) && mouseY <= (y + OptionList.this.minecraft.font.lineHeight))
                OptionList.this.mainScreen.renderComponentHoverEffect(matrixStack, this.name.getStyle(), mouseX, mouseY);

             ^/
        }
        *///?}

        public boolean changeFocus(boolean focus) {
            return false;
        }

        public List<? extends GuiEventListener> children() {
            return Collections.emptyList();
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return Collections.emptyList();
        }
    }

    class OptionEntry extends Entry {
        private final String name;

        private final Button toggleButton;
        private final Button helpButton;
        private final Button resetButton;
        private final Option<Boolean> option;

        public OptionEntry(String optionName, Option<?> option) {
            this.name = optionName;
            this.option = option.asBoolean();
            Tooltip toggleTooltip = null;
            Option.Layer overridingLayer = this.option.getLayerOverridingFile();
            if(overridingLayer != null) {
                Component source = switch (overridingLayer) {
                    case MOD -> Component.translatable("modernfix.option.mod_override", String.join(", ", this.option.getDefiningMods()));
                    case GLOBAL -> Component.translatable("modernfix.option.global_override");
                    default -> Component.translatable("modernfix.option.jvm_override");
                };
                toggleTooltip = Tooltip.create(Component.translatable("modernfix.option." + (this.option.getValue() ? "enabled" : "disabled"))
                        .append(source));
            }
            this.toggleButton = new Button.Builder(Component.literal(""), (arg) -> {
                Boolean previous = this.option.getValue(Option.Layer.FILE);
                ModernFixMixinPlugin.instance.config.setFileValue(this.option, !this.option.getValue());
                saveOrRevert(previous);
            }).tooltip(toggleTooltip).pos(0, 0).size(55, 20).build();
            this.resetButton = new Button.Builder(Component.literal("\u21BA"), (arg) -> {
                Boolean previous = this.option.getValue(Option.Layer.FILE);
                ModernFixMixinPlugin.instance.config.resetFileValue(this.option);
                saveOrRevert(previous);
            }).tooltip(Tooltip.create(Component.translatable("modernfix.option.reset"))).pos(97, 0).size(20, 20).build();
            updateStatus();
            this.helpButton = new Button.Builder(Component.literal("?"), (arg) -> {
                //? if <26.1
                mainScreen.setLastScrollAmount(getScrollAmount());
                //? else
                //mainScreen.setLastScrollAmount(scrollAmount());
                Minecraft.getInstance().setScreen(new ModernFixOptionInfoScreen(mainScreen, optionName));
            }).pos(75, 0).size(20, 20).build();
            if(!I18n.exists("modernfix.option." + optionName)) {
                this.helpButton.active = false;
                if(ModernFixPlatformHooks.INSTANCE.isDevEnv() && OPTIONS_MISSING_HELP.add(optionName))
                    ModernFix.LOGGER.warn("Missing help for {}", optionName);
            }
        }

        private void saveOrRevert(Boolean previousFileValue) {
            try {
                ModernFixMixinPlugin.instance.config.save();
                if(!OptionList.this.mainScreen.madeChanges) {
                    OptionList.this.mainScreen.madeChanges = true;
                }
            } catch(IOException e) {
                if(previousFileValue == null)
                    ModernFixMixinPlugin.instance.config.resetFileValue(this.option);
                else
                    ModernFixMixinPlugin.instance.config.setFileValue(this.option, previousFileValue);
                ModernFix.LOGGER.error("Unable to save config", e);
            }
            OptionList.this.updateOptionEntryStatuses();
        }

        void updateStatus() {
            // The config file can't change the value while the global file, a JVM argument or a mod override decides it
            this.toggleButton.active = this.option.getLayerOverridingFile() == null && !this.option.isEffectivelyDisabledByParent();
            this.resetButton.active = this.option.isUserDefined();
        }

        //? if <26.1 {
        @Override
        public void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTicks) {
            MutableComponent nameComponent = getOptionComponent(option);
            if(this.option.isUserDefined())
                nameComponent = nameComponent.withStyle(style -> style.withItalic(true)).append(Component.translatable("modernfix.config.not_default"));
            float textX = (float)(left + DEPTH_OFFSET * option.getDepth() + 160 - OptionList.this.maxNameWidth);
            float textY = (float)(top + height / 2 - 4);
            guiGraphics.drawString(OptionList.this.minecraft.font, nameComponent, (int)textX, (int)textY, 16777215);
            this.toggleButton.setPosition(left + 175, top);
            this.toggleButton.setMessage(getOptionMessage(this.option));
            this.toggleButton.render(guiGraphics, mouseX, mouseY, partialTicks);
            this.helpButton.setPosition(left + 175 + 55, top);
            this.helpButton.render(guiGraphics, mouseX, mouseY, partialTicks);
            this.resetButton.setPosition(left + 175 + 55 + 22, top);
            this.resetButton.render(guiGraphics, mouseX, mouseY, partialTicks);
            /*
            if(mouseX >= textX && mouseY >= textY && mouseX <= (textX + OptionList.this.maxNameWidth) && mouseY <= (textY + OptionList.this.minecraft.font.lineHeight))
                OptionList.this.mainScreen.renderComponentHoverEffect(matrixStack, nameComponent.getStyle(), mouseX, mouseY);

             */
        }
        //?} else {
        /*@Override
        public void extractContent(GuiGraphics guiGraphics, int mouseX, int mouseY, boolean isHovering, float partialTicks) {
            int left = getX(), top = getY();
            MutableComponent nameComponent = getOptionComponent(option);
            if(this.option.isUserDefined())
                nameComponent = nameComponent.withStyle(style -> style.withItalic(true)).append(Component.translatable("modernfix.config.not_default"));
            float textX = (float)(left + DEPTH_OFFSET * option.getDepth() + 160 - OptionList.this.maxNameWidth);
            float textY = (float)(top + getHeight() / 2 - 4);
            guiGraphics.text(OptionList.this.minecraft.font, nameComponent, (int)textX, (int)textY, -1);
            this.toggleButton.setPosition(left + 175, top);
            this.toggleButton.setMessage(getOptionMessage(this.option));
            this.toggleButton.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
            this.helpButton.setPosition(left + 175 + 55, top);
            this.helpButton.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
            this.resetButton.setPosition(left + 175 + 55 + 22, top);
            this.resetButton.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
            /^
            if(mouseX >= textX && mouseY >= textY && mouseX <= (textX + OptionList.this.maxNameWidth) && mouseY <= (textY + OptionList.this.minecraft.font.lineHeight))
                OptionList.this.mainScreen.renderComponentHoverEffect(matrixStack, nameComponent.getStyle(), mouseX, mouseY);

             ^/
        }
        *///?}

        private Component getOptionMessage(Option<Boolean> option) {
            return option.getValue() ? OPTION_ON : OPTION_OFF;
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return ImmutableList.of(this.toggleButton, this.helpButton, this.resetButton);
        }

        //? if <26.1 {
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            for(GuiEventListener listener : children()) {
                if(listener.mouseClicked(mouseX, mouseY, button))
                    return true;
            }
            return false;
        }
        //?} else {
        /*public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
            for(GuiEventListener listener : children()) {
                if(listener.mouseClicked(event, isDoubleClick))
                    return true;
            }
            return false;
        }
        *///?}

        //? if <26.1 {
        public boolean mouseReleased(double mouseX, double mouseY, int button) {
            for(GuiEventListener listener : children()) {
                if(listener.mouseReleased(mouseX, mouseY, button))
                    return true;
            }
            return false;
        }
        //?} else {
        /*public boolean mouseReleased(MouseButtonEvent event) {
            for(GuiEventListener listener : children()) {
                if(listener.mouseReleased(event))
                    return true;
            }
            return false;
        }
        *///?}

        @Override
        public List<? extends NarratableEntry> narratables() {
            return Collections.emptyList();
        }
    }

    public abstract static class Entry extends ContainerObjectSelectionList.Entry<Entry> {
        public Entry() {
        }
    }
}
