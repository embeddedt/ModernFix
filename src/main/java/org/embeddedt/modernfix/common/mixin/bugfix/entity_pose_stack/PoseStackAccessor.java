package org.embeddedt.modernfix.common.mixin.bugfix.entity_pose_stack;

import com.mojang.blaze3d.vertex.PoseStack;
import org.embeddedt.modernfix.annotation.ClientOnlyMixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
//? if <26.1
import java.util.Deque;

@Mixin(PoseStack.class)
@ClientOnlyMixin
public interface PoseStackAccessor {
    //? if <26.1 {
    @Accessor
    Deque<PoseStack.Pose> getPoseStack();
    //?} else {
    /*@Accessor("lastIndex")
    int mfix$getLastIndex();
    *///?}
}
