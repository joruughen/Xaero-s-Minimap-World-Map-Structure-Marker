package io.github.joruughen.xaerocomplement.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.joruughen.xaerocomplement.client.ClientMarkerStore;
import io.github.joruughen.xaerocomplement.client.IconBackground;
import io.github.joruughen.xaerocomplement.client.ReadOnlyWaypoints;
import net.minecraft.client.gui.Font;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xaero.common.minimap.waypoints.Waypoint;
import xaero.hud.minimap.element.render.MinimapElementGraphics;
import xaero.hud.minimap.element.render.MinimapElementRenderInfo;
import xaero.hud.minimap.waypoint.render.world.WaypointWorldRenderer;
import xaero.lib.client.graphics.XaeroBufferProvider;

/** Waypoints in the world: hidden unless the server enables them, and without the coloured box behind the star. */
@Mixin(value = WaypointWorldRenderer.class, remap = false)
abstract class WaypointWorldRendererMixin {
    @Inject(method = "renderElement(Lxaero/common/minimap/waypoints/Waypoint;ZZDFDD"
            + "Lxaero/hud/minimap/element/render/MinimapElementRenderInfo;"
            + "Lxaero/hud/minimap/element/render/MinimapElementGraphics;"
            + "Lxaero/lib/client/graphics/XaeroBufferProvider;)Z", at = @At("HEAD"), cancellable = true)
    private void xaerocomplement$hideInWorld(Waypoint waypoint, boolean highlighted, boolean outOfBounds, double depth,
                                             float scale, double partialX, double partialY,
                                             MinimapElementRenderInfo info, MinimapElementGraphics graphics,
                                             XaeroBufferProvider buffers, CallbackInfoReturnable<Boolean> cir) {
        if (!ClientMarkerStore.showInWorld() && ReadOnlyWaypoints.isStructure(waypoint.getThirdPartyOrigin())) {
            cir.setReturnValue(false);
        }
    }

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
