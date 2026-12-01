package io.github.joruughen.xaerocomplement.mixin;

import io.github.joruughen.xaerocomplement.client.ReadOnlyWaypoints;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xaero.map.gui.GuiMap;
import xaero.map.mods.gui.Waypoint;

/** World Map: ignores edit and delete requests for structure waypoints, including the keyboard shortcuts. */
@Pseudo
@Mixin(targets = "xaero.map.mods.SupportXaeroMinimap", remap = false)
abstract class SupportXaeroMinimapMixin {
    @Inject(method = "openWaypoint", at = @At("HEAD"), cancellable = true)
    private void xaerocomplement$blockEdit(GuiMap screen, Waypoint waypoint, CallbackInfo ci) {
        if (ReadOnlyWaypoints.isStructure(waypoint.getThirdPartyOrigin())) {
            ci.cancel();
        }
    }

    @Inject(method = "deleteWaypoint", at = @At("HEAD"), cancellable = true)
    private void xaerocomplement$blockDelete(Waypoint waypoint, CallbackInfo ci) {
        if (ReadOnlyWaypoints.isStructure(waypoint.getThirdPartyOrigin())) {
            ci.cancel();
        }
    }
}
