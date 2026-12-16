package io.github.joruughen.xaerocomplement.mixin;

import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.joruughen.xaerocomplement.client.ClientMarkerStore;
import io.github.joruughen.xaerocomplement.client.IconBackground;
import io.github.joruughen.xaerocomplement.client.ReadOnlyWaypoints;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xaero.common.minimap.render.MinimapRendererHelper;
import xaero.common.minimap.waypoints.Waypoint;
import xaero.hud.minimap.element.render.MinimapElementRenderInfo;
import xaero.hud.minimap.element.render.MinimapElementRenderLocation;
import xaero.hud.minimap.waypoint.render.WaypointMapRenderer;

/**
 * Minimap: structure waypoints hidden unless the server enables them.
 * Minimap and waypoint list: no coloured box behind the nether star. Xaero adds boxes and textured icons to buffers of
 * their own, apart from the symbol, so for structure waypoints those two buffers are swapped for one that drops
 * everything.
 */
@Mixin(value = WaypointMapRenderer.class, remap = false)
abstract class WaypointMapRendererMixin {
    private static final String RENDER = "renderElement(Lxaero/common/minimap/waypoints/Waypoint;ZZDFDD"
            + "Lxaero/hud/minimap/element/render/MinimapElementRenderInfo;Lnet/minecraft/client/gui/GuiGraphics;"
            + "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;)Z";
    private static final String GUI_ICON = "drawIconOnGUI(Lnet/minecraft/client/gui/GuiGraphics;"
            + "Lxaero/common/minimap/render/MinimapRendererHelper;Lxaero/common/minimap/waypoints/Waypoint;II"
            + "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;"
            + "Lcom/mojang/blaze3d/vertex/VertexConsumer;Lcom/mojang/blaze3d/vertex/VertexConsumer;)V";
    private static final String GUI_ICON_OFFSET = "drawIconOnGUI(Lnet/minecraft/client/gui/GuiGraphics;"
            + "Lxaero/common/minimap/render/MinimapRendererHelper;Lxaero/common/minimap/waypoints/Waypoint;III"
            + "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;"
            + "Lcom/mojang/blaze3d/vertex/VertexConsumer;Lcom/mojang/blaze3d/vertex/VertexConsumer;)V";

    @Shadow
    private VertexConsumer texturedIconConsumer;
    @Shadow
    private VertexConsumer waypointBackgroundConsumer;

    @Unique
    private VertexConsumer xaerocomplement$icons;
    @Unique
    private VertexConsumer xaerocomplement$boxes;

    @Inject(method = RENDER, at = @At("HEAD"), cancellable = true)
    private void xaerocomplement$hideBox(Waypoint waypoint, boolean highlighted, boolean outOfBounds, double depth,
                                         float scale, double partialX, double partialY, MinimapElementRenderInfo info,
                                         GuiGraphics graphics, MultiBufferSource.BufferSource buffers,
                                         CallbackInfoReturnable<Boolean> cir) {
        if (!ReadOnlyWaypoints.isStructure(waypoint.getThirdPartyOrigin())) {
            return;
        }
        if (!ClientMarkerStore.showOnMinimap() && (info.location == MinimapElementRenderLocation.IN_MINIMAP
                || info.location == MinimapElementRenderLocation.OVER_MINIMAP)) {
            // Cancelled before the buffers are swapped, so the RETURN injector has nothing to restore.
            cir.setReturnValue(false);
            return;
        }
        xaerocomplement$icons = texturedIconConsumer;
        xaerocomplement$boxes = waypointBackgroundConsumer;
        texturedIconConsumer = IconBackground.DISCARD;
        waypointBackgroundConsumer = IconBackground.DISCARD;
    }

    @Inject(method = RENDER, at = @At("RETURN"))
    private void xaerocomplement$restoreBuffers(CallbackInfoReturnable<Boolean> cir) {
        if (texturedIconConsumer == IconBackground.DISCARD) {
            texturedIconConsumer = xaerocomplement$icons;
            waypointBackgroundConsumer = xaerocomplement$boxes;
        }
    }

    // The waypoint list draws icons through drawIconOnGUI, which receives the two buffers as its last arguments.

    @ModifyVariable(method = GUI_ICON, at = @At("HEAD"), argsOnly = true, index = 7)
    private VertexConsumer xaerocomplement$guiFirst(VertexConsumer buffer, GuiGraphics graphics,
                                                    MinimapRendererHelper helper, Waypoint waypoint) {
        return xaerocomplement$pick(waypoint, buffer);
    }

    @ModifyVariable(method = GUI_ICON, at = @At("HEAD"), argsOnly = true, index = 8)
    private VertexConsumer xaerocomplement$guiSecond(VertexConsumer buffer, GuiGraphics graphics,
                                                     MinimapRendererHelper helper, Waypoint waypoint) {
        return xaerocomplement$pick(waypoint, buffer);
    }

    @ModifyVariable(method = GUI_ICON_OFFSET, at = @At("HEAD"), argsOnly = true, index = 8)
    private VertexConsumer xaerocomplement$guiOffsetFirst(VertexConsumer buffer, GuiGraphics graphics,
                                                          MinimapRendererHelper helper, Waypoint waypoint) {
        return xaerocomplement$pick(waypoint, buffer);
    }

    @ModifyVariable(method = GUI_ICON_OFFSET, at = @At("HEAD"), argsOnly = true, index = 9)
    private VertexConsumer xaerocomplement$guiOffsetSecond(VertexConsumer buffer, GuiGraphics graphics,
                                                           MinimapRendererHelper helper, Waypoint waypoint) {
        return xaerocomplement$pick(waypoint, buffer);
    }

    @Unique
    private static VertexConsumer xaerocomplement$pick(Waypoint waypoint, VertexConsumer buffer) {
        return ReadOnlyWaypoints.isStructure(waypoint.getThirdPartyOrigin()) ? IconBackground.DISCARD : buffer;
    }
}
