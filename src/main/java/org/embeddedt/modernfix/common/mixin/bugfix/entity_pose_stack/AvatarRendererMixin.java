/*!stonecutter-disabled
package org.embeddedt.modernfix.common.mixin.bugfix.entity_pose_stack;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.client.event.RenderPlayerEvent;
import org.embeddedt.modernfix.annotation.ClientOnlyMixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AvatarRenderer.class)
@ClientOnlyMixin
public class AvatarRendererMixin {
    @Redirect(method = "submit(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/eventbus/api/IEventBus;post(Lnet/minecraftforge/eventbus/api/Event;)Lnet/minecraftforge/eventbus/api/Event;", ordinal = 0))
    private Event fireCheckingPoseStack(IEventBus instance, Event event) {
        PoseStack stack = ((RenderPlayerEvent)event).getPoseStack();
        int size = ((PoseStackAccessor)stack).mfix$getLastIndex();
        instance.post(event);
        if (((RenderPlayerEvent.Pre)event).isCanceled()) {
            // Pop the stack if someone pushed it in the event
            while (((PoseStackAccessor)stack).mfix$getLastIndex() > size) {
                stack.popPose();
            }
        }
        return event;
    }
}
*/