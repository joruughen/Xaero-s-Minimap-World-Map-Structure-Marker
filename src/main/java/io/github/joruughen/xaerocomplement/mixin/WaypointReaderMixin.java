package io.github.joruughen.xaerocomplement.mixin;

import io.github.joruughen.xaerocomplement.client.ReadOnlyWaypoints;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xaero.map.gui.IRightClickableElement;
import xaero.map.gui.dropdown.rightclick.RightClickOption;
import xaero.map.mods.gui.Waypoint;

import java.util.ArrayList;

/** World Map's right-click menu: greys out "Edit" and "Delete" for structure waypoints. */
@Pseudo
@Mixin(targets = "xaero.map.mods.gui.WaypointReader", remap = false)
abstract class WaypointReaderMixin {
    @Inject(method = "getRightClickOptions(Lxaero/map/mods/gui/Waypoint;Lxaero/map/gui/IRightClickableElement;)Ljava/util/ArrayList;",
            at = @At("RETURN"))
    private void xaerocomplement$greyOut(Waypoint waypoint, IRightClickableElement target,
                                         CallbackInfoReturnable<ArrayList<RightClickOption>> cir) {
        if (!ReadOnlyWaypoints.isStructure(waypoint.getThirdPartyOrigin())) {
            return;
        }
        for (RightClickOption option : cir.getReturnValue()) {
            if (option.getDisplayName().getContents() instanceof TranslatableContents text
                    && (text.getKey().equals("gui.xaero_right_click_waypoint_edit")
                    || text.getKey().startsWith("gui.xaero_right_click_waypoint_delete"))) {
                option.setActive(false);
            }
        }
    }
}
