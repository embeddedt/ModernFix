package org.embeddedt.modernfix.registry;

import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
//? if forge
import com.mojang.serialization.Lifecycle;
//? if neoforge {
/*import net.minecraft.core.RegistrationInfo;
import net.minecraft.resources.ResourceKey;
*///?}

//? if forge
public class LifecycleMap<T> extends Reference2ReferenceOpenHashMap<T, Lifecycle> {
//? else
//public class LifecycleMap<T> extends Reference2ReferenceOpenHashMap<ResourceKey<T>, RegistrationInfo> {
    public LifecycleMap() {
        //? if forge
        this.defaultReturnValue(Lifecycle.stable());
        //? else
        //this.defaultReturnValue(RegistrationInfo.BUILT_IN);
    }

    @Override
    //? if forge
    public Lifecycle put(T t, Lifecycle lifecycle) {
    //? else
    //public RegistrationInfo put(ResourceKey<T> t, RegistrationInfo lifecycle) {
        if(lifecycle != defRetValue)
            return super.put(t, lifecycle);
        else {
            // need the duplicate containsKey/get logic here to override the default return value
            return super.containsKey(t) ? super.get(t) : null;
        }
    }
}
