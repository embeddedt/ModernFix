package org.embeddedt.modernfix.common.mixin.perf.dynamic_dfu;

import net.minecraft.util.datafix.DataFixers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if forge {
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixer;
import java.util.Set;
import org.embeddedt.modernfix.dfu.LazyDataFixer;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//?}
//? if neoforge {
/*import com.mojang.datafixers.DataFixerBuilder;
import org.embeddedt.modernfix.dfu.DFUBlaster;
*///?}
//? if >=26.1
//import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
//? if neoforge && <26.1
//import com.llamalad7.mixinextras.injector.ModifyReturnValue;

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
        }
    }
}
//?} elif <26.1 {
/*public class DataFixersMixin {
    @ModifyReturnValue(method = "createFixerUpper", at = @At("RETURN"))
    private static DataFixerBuilder.Result setupMapBlasting(DataFixerBuilder.Result original) {
        DFUBlaster.blastMaps();
        return original;
    }
}
*///?} else {
/*public class DataFixersMixin {
    @ModifyExpressionValue(method = "<clinit>", at = @At(value = "INVOKE", target = "Lcom/mojang/datafixers/DataFixerBuilder;build()Lcom/mojang/datafixers/DataFixerBuilder$Result;"))
    private static DataFixerBuilder.Result setupMapBlasting(DataFixerBuilder.Result original) {
        DFUBlaster.blastMaps();
        return original;
    }
}
*///?}
