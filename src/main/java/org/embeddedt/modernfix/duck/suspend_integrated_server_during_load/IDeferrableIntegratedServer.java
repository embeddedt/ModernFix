package org.embeddedt.modernfix.duck.suspend_integrated_server_during_load;

//~ if neoforge && <26.1 'new ResourceLocation(' -> 'ResourceLocation.fromNamespaceAndPath(' as _
//~ if >=26.1 'new ResourceLocation(' -> 'Identifier.fromNamespaceAndPath(' as _
import net.minecraft.resources.ResourceLocation;
import org.embeddedt.modernfix.ModernFix;

public interface IDeferrableIntegratedServer {
    ResourceLocation CLIENT_LOAD_SENTINEL = new ResourceLocation(ModernFix.MODID, "mark_client_load_finished");

    void mfix$markClientLoadFinished();
}
