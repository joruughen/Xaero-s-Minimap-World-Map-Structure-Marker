package io.github.joruughen.xaerocomplement.mixin;

import io.github.joruughen.xaerocomplement.client.ReadOnlyWaypoints;
import net.minecraft.client.gui.components.Button;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xaero.common.gui.GuiWaypoints;
import xaero.common.minimap.waypoints.Waypoint;

import java.util.ArrayList;

/** Minimap's waypoint list: greys out "Add/Edit" and "Delete" while a structure waypoint is selected. */
@Mixin(value = GuiWaypoints.class, remap = false)
abstract class GuiWaypointsMixin {
    @Shadow
    private Button deleteButton;
    @Shadow
    private Button editButton;

    @Shadow
    private ArrayList<Waypoint> getSelectedWaypointsList() {
        throw new AssertionError();
    }

    @Inject(method = "updateButtons", at = @At("TAIL"))
    private void xaerocomplement$lockStructureWaypoints(CallbackInfo ci) {
        for (Waypoint waypoint : getSelectedWaypointsList()) {
            if (ReadOnlyWaypoints.isStructure(waypoint.getThirdPartyOrigin())) {
                deleteButton.active = false;
                editButton.active = false;
                return;
            }
        }
    }
}
