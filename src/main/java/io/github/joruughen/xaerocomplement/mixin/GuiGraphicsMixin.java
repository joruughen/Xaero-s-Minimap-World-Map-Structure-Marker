package io.github.joruughen.xaerocomplement.mixin;

import io.github.joruughen.xaerocomplement.client.IconBackground;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The World Map's waypoint menu fills a waypoint's box with vanilla's {@code fill}, whose overloads all end up here.
 * No refmap is generated, so the method is listed under both its development and its in-game (SRG) name.
 */
@Mixin(value = GuiGraphics.class, remap = false)
abstract class GuiGraphicsMixin {
    @Inject(method = {"fill(Lnet/minecraft/client/renderer/RenderType;IIIIII)V",
            "m_285795_(Lnet/minecraft/client/renderer/RenderType;IIIIII)V"}, at = @At("HEAD"), cancellable = true)
    private void xaerocomplement$skipWaypointBox(CallbackInfo ci) {
        if (IconBackground.isHidden()) {
            ci.cancel();
        }
    }
}
