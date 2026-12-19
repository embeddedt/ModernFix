//? if <26.1 {
package org.embeddedt.modernfix.common.mixin.bugfix.entity_pose_stack;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.IEventBus;
import org.embeddedt.modernfix.annotation.ClientOnlyMixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PlayerRenderer.class)
@ClientOnlyMixin
public class PlayerRendererMixin {
    //? if forge {
    @Redirect(method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/eventbus/api/IEventBus;post(Lnet/minecraftforge/eventbus/api/Event;)Z", ordinal = 0))
    private boolean fireCheckingPoseStack(IEventBus instance, Event event) {
        PoseStack stack = ((RenderPlayerEvent)event).getPoseStack();
        int size = ((PoseStackAccessor)stack).getPoseStack().size();
        if (instance.post(event)) {
            // Pop the stack if someone pushed it in the event
            while (((PoseStackAccessor)stack).getPoseStack().size() > size) {
                stack.popPose();
            }
            return true;
        } else {
            return false;
        }
    }
    //?} else {
    /*@Redirect(method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/eventbus/api/IEventBus;post(Lnet/minecraftforge/eventbus/api/Event;)Lnet/minecraftforge/eventbus/api/Event;", ordinal = 0))
    private Event fireCheckingPoseStack(IEventBus instance, Event event) {
        PoseStack stack = ((RenderPlayerEvent)event).getPoseStack();
        int size = ((PoseStackAccessor)stack).getPoseStack().size();
        instance.post(event);
        if (((RenderPlayerEvent.Pre)event).isCanceled()) {
            // Pop the stack if someone pushed it in the event
            while (((PoseStackAccessor)stack).getPoseStack().size() > size) {
                stack.popPose();
            }
        }
        return event;
    }
    *///?}
}
//?}
