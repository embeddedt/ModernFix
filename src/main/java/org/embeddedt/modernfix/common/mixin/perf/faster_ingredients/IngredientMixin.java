package org.embeddedt.modernfix.common.mixin.perf.faster_ingredients;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntComparators;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.embeddedt.modernfix.forge.load.MinecraftServerReloadTracker;
import org.embeddedt.modernfix.forge.recipe.ExtendedIngredient;
import org.embeddedt.modernfix.forge.recipe.IngredientItemStacksSoftReference;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
//? if forge
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if neoforge {
/*import java.util.stream.Collectors;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.minecraftforge.common.crafting.ICustomIngredient;
*///?}

@Mixin(value = Ingredient.class, priority = 700)
public abstract class IngredientMixin implements ExtendedIngredient {
    //? if forge {
    @Shadow
    public abstract boolean isVanilla();
    //?}

    @Shadow @Final
    private Ingredient.Value[] values;

    @Shadow private @Nullable IntList stackingIds;

    @Shadow @Nullable private ItemStack[] itemStacks;
    //? if neoforge {
    /*@Shadow public abstract boolean isCustom();

    @Shadow private ICustomIngredient customIngredient;

    @Unique
    private boolean isVanilla() {
        return !this.isCustom();
    }
    *///?}

    private volatile IngredientItemStacksSoftReference mfix$cachedItemStacks;

    /**
     * Minecraft's server resource loading process has a design flaw in that tags are loaded, recipes are loaded,
     * then tags are bound to the server registries. This results in recipe modification mods like KubeJS/CraftTweaker
     * not being able to use Ingredient.test reliably as the TagValue will not find any contents for the given tag.
     * To work around this issue these mods track tag context themselves and then patch TagValue.getItems to use it
     * during the resource reload process. We often bypass Value.getItems, so we must disable that bypass
     * whenever a server reload is in progress.
     * <p>
     * An alternative fix would be to bind tags ourselves when the recipe manager reload begins, before control is
     * handed to these mods. However, it's unclear if there would be any negative side effects from binding tags early
     * like this. Moreover, this fix would only work if the mod-provided patches to getItems read exactly what the
     * registry would normally contain, rather than a modified version.
     * <p>
     * Note: this is a separate problem from the issue where clients may receive recipes before tags in 1.21.
     */
    private boolean mfix$areTagsAvailable() {
        return !MinecraftServerReloadTracker.isReloadActive();
    }

    /**
     * @author embeddedt
     * @reason tag ingredients can be tested without iterating over all items
     */
    @Inject(method = "test(Lnet/minecraft/world/item/ItemStack;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/Ingredient;getItems()[Lnet/minecraft/world/item/ItemStack;"), cancellable = true)
    private void modernfix$fasterTagIngredientTest(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (this.isVanilla() && this.values.length == 1 && this.values[0] instanceof Ingredient.TagValue tagValue && mfix$areTagsAvailable()) {
            //? if forge
            cir.setReturnValue(stack.getItemHolder().is(tagValue.tag));
            //? else
            //cir.setReturnValue(stack.getItemHolder().is(tagValue.tag()));
        }
    }

    //? if forge {
    @Override
    public boolean mfix$hasNoElements() {
        return !this.containsItems();
    //?} else {
    /*/^*
     * @author embeddedt
     * @reason exploding the stack list is unnecessary
     ^/
    @Inject(method = "hasNoItems", at = @At("HEAD"), cancellable = true, remap = false)
    public void hasNoItems(CallbackInfoReturnable<Boolean> cir) {
        if (this.isVanilla()) {
            cir.setReturnValue(!this.containsItems());
        }
    *///?}
    }

    @Unique
    private boolean isEmptyTagStack(ItemStack item) {
        return item.getItem() == net.minecraft.world.item.Items.BARRIER && item.getHoverName() instanceof net.minecraft.network.chat.MutableComponent hoverName && hoverName.getString().startsWith("Empty Tag: ");
    }

    @Unique
    private boolean containsItems() {
        for (Ingredient.Value value : this.values) {
            if (value instanceof Ingredient.ItemValue) {
                return true;
            } else if (value instanceof Ingredient.TagValue tagValue && mfix$areTagsAvailable()) {
                //? if forge
                var holderSetOpt = BuiltInRegistries.ITEM.getTag(tagValue.tag);
                //? else
                //var holderSetOpt = BuiltInRegistries.ITEM.getTag(tagValue.tag());
                if (holderSetOpt.isPresent() && holderSetOpt.get().size() > 0) {
                    return true;
                }
            } else {
                var items = value.getItems();
                if (items.isEmpty() || isEmptyTagStack(items.iterator().next())) {
                    // Doesn't have items
                    continue;
                }
                return true;
            }
        }
        return false;
    }

    /**
     * @author embeddedt
     * @reason tag ingredients can be converted to stacking IDs without expanding into stacks, since stacking only
     * goes by item ID
     */
    @Inject(method = "getStackingIds", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/Ingredient;getItems()[Lnet/minecraft/world/item/ItemStack;"), cancellable = true)
    private void modernfix$fasterTagIngredientStacking(CallbackInfoReturnable<IntList> cir) {
        if (this.isVanilla() && this.values.length == 1 && this.values[0] instanceof Ingredient.TagValue tagValue && mfix$areTagsAvailable()) {
            //? if forge
            var tag = BuiltInRegistries.ITEM.getTag(tagValue.tag);
            //? else
            //var tag = BuiltInRegistries.ITEM.getTag(tagValue.tag());
            if (!tag.isPresent() || tag.get().size() == 0) {
                return;
            }
            var list = new IntArrayList(tag.get().stream().mapToInt(h -> BuiltInRegistries.ITEM.getId(h.value())).toArray());
            list.sort(IntComparators.NATURAL_COMPARATOR);
            this.stackingIds = list;
            cir.setReturnValue(list);
        }
    }

    /**
     * @author embeddedt
     * @reason Change caching of item stacks to use a soft reference, which allows the GC to evict the array under
     * memory pressure/when it hasn't been used.
     */
    @Overwrite
    public ItemStack[] getItems() {
        // For compatibility if mods explicitly force a set of item stacks to be used
        if (this.itemStacks != null) {
            return this.itemStacks;
        }
        //? if neoforge {
        /*if (this.customIngredient != null) {
            // We probably have to cache this as mods won't make it fast if they expect Neo to cache it
            this.itemStacks = this.customIngredient.getItems().collect(Collectors.toCollection(ItemStackLinkedSet::createTypeAndComponentsSet)).toArray(ItemStack[]::new);
            return this.itemStacks;
        }
        *///?}
        var cache = this.mfix$cachedItemStacks;
        if (cache != null) {
            var stacks = cache.get();
            if (stacks != null) {
                return stacks;
            }
        }
        IngredientItemStacksSoftReference.clearReferences();
        ItemStack[] result = computeItemsArray();
        this.mfix$cachedItemStacks = new IngredientItemStacksSoftReference((Ingredient)(Object)this, result);
        return result;
    }

    private ItemStack[] computeItemsArray() {
        // Fast path for case with one item
        if (this.values.length == 1) {
            if (this.values[0] instanceof Ingredient.TagValue tagValue && mfix$areTagsAvailable()) {
                //? if forge
                var tag = BuiltInRegistries.ITEM.getTag(tagValue.tag);
                //? else
                //var tag = BuiltInRegistries.ITEM.getTag(tagValue.tag());
                if (tag.isPresent() && tag.get().size() > 0) {
                    var holderSet = tag.get();
                    ItemStack[] result = new ItemStack[holderSet.size()];
                    for (int i = 0; i < result.length; i++) {
                        result[i] = new ItemStack(holderSet.get(i));
                    }
                    return result;
                }
            }
        }
        ArrayList<ItemStack> itemList = new ArrayList<>(2);
        for (var value : this.values) {
            var collection = value.getItems();
            itemList.ensureCapacity(collection.size() + itemList.size());
            for (var item : collection) {
                itemList.add(item);
            }
        }
        return itemList.toArray(ItemStack[]::new);
    }

    @Override
    public void mfix$clearReference() {
        this.mfix$cachedItemStacks = null;
    }

    //? if forge {
    @Inject(method = "invalidate", at = @At("RETURN"), remap = false)
    private void invalidateSoftReference(CallbackInfo ci) {
        mfix$clearReference();
    }
}
    //?} else {
/*}
    *///?}
