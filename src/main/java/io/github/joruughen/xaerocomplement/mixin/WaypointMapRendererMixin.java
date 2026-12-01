package io.github.joruughen.xaerocomplement.mixin;

import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.joruughen.xaerocomplement.client.IconBackground;
import io.github.joruughen.xaerocomplement.client.ReadOnlyWaypoints;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xaero.common.minimap.waypoints.Waypoint;
import xaero.hud.minimap.element.render.MinimapElementGraphics;
import xaero.hud.minimap.waypoint.render.WaypointMapRenderer;
import xaero.lib.client.graphics.XaeroBufferProvider;

/** Minimap and waypoint list: no coloured box behind the nether star. */
@Mixin(value = WaypointMapRenderer.class, remap = false)
abstract class WaypointMapRendererMixin {
    private static final String DRAW_ICON = "drawIcon(Lxaero/hud/minimap/element/render/MinimapElementGraphics;"
            + "Lxaero/common/minimap/waypoints/Waypoint;IIIIIIIIIFILxaero/lib/client/graphics/XaeroBufferProvider;"
            + "Lcom/mojang/blaze3d/vertex/VertexConsumer;Lcom/mojang/blaze3d/vertex/VertexConsumer;)V";

    /** Locals 15 and 16 are the buffers for textured icons and backgrounds; the nether star needs neither. */
    @ModifyVariable(method = DRAW_ICON, at = @At("HEAD"), argsOnly = true, index = 15)
    private VertexConsumer xaerocomplement$discardFirstBuffer(
            VertexConsumer buffer, MinimapElementGraphics graphics, Waypoint waypoint, int i1, int i2, int i3,
            int i4, int i5, int i6, int i7, int i8, int i9, float f1, int i10, XaeroBufferProvider buffers,
            VertexConsumer first, VertexConsumer second) {
        return ReadOnlyWaypoints.isStructure(waypoint.getThirdPartyOrigin()) ? IconBackground.DISCARD : buffer;
    }

    @ModifyVariable(method = DRAW_ICON, at = @At("HEAD"), argsOnly = true, index = 16)
    private VertexConsumer xaerocomplement$discardSecondBuffer(
            VertexConsumer buffer, MinimapElementGraphics graphics, Waypoint waypoint, int i1, int i2, int i3,
            int i4, int i5, int i6, int i7, int i8, int i9, float f1, int i10, XaeroBufferProvider buffers,
            VertexConsumer first, VertexConsumer second) {
        return ReadOnlyWaypoints.isStructure(waypoint.getThirdPartyOrigin()) ? IconBackground.DISCARD : buffer;
    }

    @Inject(method = "drawIconGUI(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lxaero/common/minimap/waypoints/Waypoint;III)V",
            at = @At("HEAD"))
    private void xaerocomplement$beginGuiIcon(GuiGraphicsExtractor graphics, Waypoint waypoint, int x, int y, int z,
                                              CallbackInfo ci) {
        IconBackground.begin(waypoint.getThirdPartyOrigin());
    }

    @Inject(method = "drawIconGUI(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lxaero/common/minimap/waypoints/Waypoint;III)V",
            at = @At("RETURN"))
    private void xaerocomplement$endGuiIcon(CallbackInfo ci) {
        IconBackground.end();
    }
}
