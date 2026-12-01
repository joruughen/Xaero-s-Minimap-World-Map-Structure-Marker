package io.github.joruughen.xaerocomplement.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.joruughen.xaerocomplement.client.IconBackground;
import net.minecraft.client.gui.Font;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xaero.common.minimap.waypoints.Waypoint;
import xaero.hud.minimap.waypoint.render.world.WaypointWorldRenderer;
import xaero.lib.client.graphics.XaeroBufferProvider;

/** Waypoints in the world: no coloured box behind the nether star. */
@Mixin(value = WaypointWorldRenderer.class, remap = false)
abstract class WaypointWorldRendererMixin {
    @Inject(method = "renderIcon", at = @At("HEAD"))
    private void xaerocomplement$beginIcon(Waypoint waypoint, boolean highlit, PoseStack pose, Font font,
                                           XaeroBufferProvider buffers, CallbackInfo ci) {
        IconBackground.begin(waypoint.getThirdPartyOrigin());
    }

    @Inject(method = "renderIcon", at = @At("RETURN"))
    private void xaerocomplement$endIcon(CallbackInfo ci) {
        IconBackground.end();
    }

    @Inject(method = "renderColorBackground", at = @At("HEAD"), cancellable = true)
    private void xaerocomplement$skipBackground(PoseStack pose, int addedFrame, float r, float g, float b, float a,
                                                VertexConsumer consumer, CallbackInfo ci) {
        if (IconBackground.isHidden()) {
            ci.cancel();
        }
    }
}
