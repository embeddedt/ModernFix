package org.embeddedt.modernfix.common.mixin.perf.attribute_supplier_dedup;

//~ if neoforge 'Map<Attribute,' -> 'Map<Holder<Attribute>,' as _
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
//? if neoforge
//import net.minecraft.core.Holder;

@Mixin(AttributeSupplier.class)
public class AttributeSupplierMixin {
    @Shadow
    @Final
    @Mutable
    private Map<Attribute, AttributeInstance> instances;

    /**
     * @author embeddedt
     * @reason more compact than ImmutableMap due to less wrapper objects, and we do not
     * care about insertion order in this context
     */
    @Inject(method = "<init>", at = @At("RETURN"))
    private void useCompactJavaMap(Map<Attribute, AttributeInstance> instances, CallbackInfo ci) {
        this.instances = new Object2ObjectOpenHashMap<>(this.instances);
    }
}