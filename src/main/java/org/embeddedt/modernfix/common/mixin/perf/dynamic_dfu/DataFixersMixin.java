package org.embeddedt.modernfix.common.mixin.perf.dynamic_dfu;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixer;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.datafixers.DataFixerBuilder;
import net.minecraft.util.datafix.DataFixers;
import org.embeddedt.modernfix.dfu.DFUBlaster;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;
//? if forge
import org.embeddedt.modernfix.dfu.LazyDataFixer;

@Mixin(DataFixers.class)
//? if forge {
public abstract class DataFixersMixin {
    @Shadow protected static DataFixer createFixerUpper(Set<DSL.TypeReference> set) {
        throw new AssertionError();
    }

    private static LazyDataFixer lazyDataFixer;

    /**
     * Avoid classloading the DFU logic until we actually need it.
     */
    @Inject(method = "createFixerUpper", at = @At("HEAD"), cancellable = true)
    private static void createLazyFixerUpper(Set<DSL.TypeReference> set, CallbackInfoReturnable<DataFixer> cir) {
        if(lazyDataFixer == null) {
            lazyDataFixer = new LazyDataFixer(() -> createFixerUpper(set));
            cir.setReturnValue(lazyDataFixer);
//?} else {
/*public class DataFixersMixin {
    @ModifyReturnValue(method = "createFixerUpper", at = @At("RETURN"))
    private static DataFixerBuilder.Result setupMapBlasting(DataFixerBuilder.Result original) {
        DFUBlaster.blastMaps();
        return original;
*///?}
        }
    }
//? if forge
}
