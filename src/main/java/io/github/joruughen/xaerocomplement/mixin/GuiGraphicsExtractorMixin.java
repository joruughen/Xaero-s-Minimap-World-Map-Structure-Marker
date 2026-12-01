package io.github.joruughen.xaerocomplement.mixin;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import io.github.joruughen.xaerocomplement.client.IconBackground;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Xaero fills the box of a waypoint in its menus with vanilla's {@code fill}: skip it for structure waypoints. */
@Mixin(GuiGraphicsExtractor.class)
abstract class GuiGraphicsExtractorMixin {
    @Inject(method = {"fill(IIIII)V", "fill(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;IIIII)V"},
            at = @At("HEAD"), cancellable = true, remap = false)
    private void xaerocomplement$skipWaypointBox(CallbackInfo ci) {
        if (IconBackground.isHidden()) {
            ci.cancel();
        }
    }
}
