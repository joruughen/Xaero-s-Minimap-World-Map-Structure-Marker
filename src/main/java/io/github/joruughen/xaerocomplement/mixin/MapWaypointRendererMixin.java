package io.github.joruughen.xaerocomplement.mixin;

import io.github.joruughen.xaerocomplement.client.ReadOnlyWaypoints;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xaero.map.element.render.ElementRenderInfo;
import xaero.map.graphics.renderer.multitexture.MultiTextureRenderTypeRendererProvider;
import xaero.map.mods.gui.Waypoint;

/** World Map: draws only the nether star, centered on the structure, instead of the shield-shaped pin. */
@Pseudo
@Mixin(targets = "xaero.map.mods.gui.WaypointRenderer", remap = false)
abstract class MapWaypointRendererMixin {
    /** Draws the 18 pixel glyph at about three times the size of the 16 pixel texture. */
    private static final float STAR_SCALE = 32F / 12F;

    @Inject(method = "renderElementShadow(Lxaero/map/mods/gui/Waypoint;ZFDDLxaero/map/element/render/ElementRenderInfo;"
            + "Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;"
            + "Lxaero/map/graphics/renderer/multitexture/MultiTextureRenderTypeRendererProvider;)V",
            at = @At("HEAD"), cancellable = true)
    private void xaerocomplement$noShadow(Waypoint waypoint, boolean hovered, float scale, double partialX,
                                          double partialY, ElementRenderInfo info, GuiGraphics graphics,
                                          MultiBufferSource.BufferSource buffers,
                                          MultiTextureRenderTypeRendererProvider renderers, CallbackInfo ci) {
        if (ReadOnlyWaypoints.isStructure(waypoint.getThirdPartyOrigin())) {
            ci.cancel();
        }
    }

    @Inject(method = "renderElement(Lxaero/map/mods/gui/Waypoint;ZDFDDLxaero/map/element/render/ElementRenderInfo;"
            + "Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;"
            + "Lxaero/map/graphics/renderer/multitexture/MultiTextureRenderTypeRendererProvider;)Z",
            at = @At("HEAD"), cancellable = true)
    private void xaerocomplement$starOnly(Waypoint waypoint, boolean hovered, double depth, float scale,
                                          double partialX, double partialY, ElementRenderInfo info,
                                          GuiGraphics graphics, MultiBufferSource.BufferSource buffers,
                                          MultiTextureRenderTypeRendererProvider renderers,
                                          CallbackInfoReturnable<Boolean> cir) {
        if (ReadOnlyWaypoints.isStructure(waypoint.getThirdPartyOrigin())) {
            // The element's origin is the waypoint itself. Its units are small, hence the scaling.
            var pose = graphics.pose();
            pose.pushPose();
            pose.scale(STAR_SCALE, STAR_SCALE, 1);
            // The 18 pixel glyph drawn at (-9, -4) spans -9..9 on both axes.
            graphics.drawString(Minecraft.getInstance().font, waypoint.getSymbol(), -9, -4, -1, false);
            pose.popPose();
            if (hovered) {
                xaerocomplement$drawName(graphics, waypoint.getName());
            }
            cir.setReturnValue(true);
        }
    }

    /** The label that the replaced pin showed under the cursor, drawn just above the star. */
    private static void xaerocomplement$drawName(GuiGraphics graphics, String name) {
        var font = Minecraft.getInstance().font;
        int half = font.width(name) / 2 + 2;
        var pose = graphics.pose();
        pose.pushPose();
        pose.scale(2, 2, 1);
        graphics.fill(-half, -29, half, -17, 0xC0000000);
        graphics.drawCenteredString(font, name, 0, -27, -1);
        pose.popPose();
    }
}
