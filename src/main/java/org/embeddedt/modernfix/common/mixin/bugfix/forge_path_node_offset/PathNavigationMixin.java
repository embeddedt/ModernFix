package org.embeddedt.modernfix.common.mixin.bugfix.forge_path_node_offset;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Forge's MC-94054 patch measures the distance to the next node from an offset that is missing the int cast
 * used by {@link net.minecraft.world.level.pathfinder.Path#getEntityPosAtNode}, which is the point mobs actually
 * walk towards. Mobs whose width doesn't line up can then never reach the node and stand still or spin.
 * Backport of <a href="https://github.com/neoforged/NeoForge/pull/1298">NeoForge#1298</a>.
 */
@Mixin(PathNavigation.class)
public abstract class PathNavigationMixin {
    @Shadow
    @Final
    protected Mob mob;

    @ModifyVariable(method = "followThePath", at = @At("STORE"), ordinal = 0)
    private double mfix$fixXDistance(double distance, @Local Vec3i nodePos) {
        return Math.abs(this.mob.getX() - ((double)nodePos.getX() + this.mfix$getNodeOffset()));
    }

    @ModifyVariable(method = "followThePath", at = @At("STORE"), ordinal = 2)
    private double mfix$fixZDistance(double distance, @Local Vec3i nodePos) {
        return Math.abs(this.mob.getZ() - ((double)nodePos.getZ() + this.mfix$getNodeOffset()));
    }

    @Unique
    private double mfix$getNodeOffset() {
        return ((int)(this.mob.getBbWidth() + 1)) / 2D;
    }
}
