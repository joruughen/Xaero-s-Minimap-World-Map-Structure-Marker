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
import xaero.map.mods.gui.WaypointRenderContext;

import java.util.ArrayList;

/**
 * World Map: greys out "Edit" and "Delete" in the right-click menu of structure waypoints, and centers their mouse area
 * on the nether star, which unlike Xaero's pin is not drawn above its position.
 */
@Pseudo
@Mixin(targets = "xaero.map.mods.gui.WaypointReader", remap = false)
abstract class WaypointReaderMixin {
    /** Half the side of the star, in the map element's units. */
    private static final int xaerocomplement$HALF = 16;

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

    @Inject(method = "getInteractionBoxLeft(Lxaero/map/mods/gui/Waypoint;Lxaero/map/mods/gui/WaypointRenderContext;F)I",
            at = @At("HEAD"), cancellable = true)
    private void xaerocomplement$interactionLeft(Waypoint waypoint, WaypointRenderContext context, float partialTicks,
            CallbackInfoReturnable<Integer> cir) {
        if (ReadOnlyWaypoints.isStructure(waypoint.getThirdPartyOrigin())) {
            cir.setReturnValue(-xaerocomplement$HALF);
        }
    }

    @Inject(method = "getInteractionBoxRight(Lxaero/map/mods/gui/Waypoint;Lxaero/map/mods/gui/WaypointRenderContext;F)I",
            at = @At("HEAD"), cancellable = true)
    private void xaerocomplement$interactionRight(Waypoint waypoint, WaypointRenderContext context, float partialTicks,
            CallbackInfoReturnable<Integer> cir) {
        if (ReadOnlyWaypoints.isStructure(waypoint.getThirdPartyOrigin())) {
            cir.setReturnValue(xaerocomplement$HALF);
        }
    }

    @Inject(method = "getInteractionBoxTop(Lxaero/map/mods/gui/Waypoint;Lxaero/map/mods/gui/WaypointRenderContext;F)I",
            at = @At("HEAD"), cancellable = true)
    private void xaerocomplement$interactionTop(Waypoint waypoint, WaypointRenderContext context, float partialTicks,
            CallbackInfoReturnable<Integer> cir) {
        if (ReadOnlyWaypoints.isStructure(waypoint.getThirdPartyOrigin())) {
            cir.setReturnValue(-xaerocomplement$HALF);
        }
    }

    @Inject(method = "getInteractionBoxBottom(Lxaero/map/mods/gui/Waypoint;Lxaero/map/mods/gui/WaypointRenderContext;F)I",
            at = @At("HEAD"), cancellable = true)
    private void xaerocomplement$interactionBottom(Waypoint waypoint, WaypointRenderContext context, float partialTicks,
            CallbackInfoReturnable<Integer> cir) {
        if (ReadOnlyWaypoints.isStructure(waypoint.getThirdPartyOrigin())) {
            cir.setReturnValue(xaerocomplement$HALF);
        }
    }

    @Inject(method = "getRenderBoxLeft(Lxaero/map/mods/gui/Waypoint;Lxaero/map/mods/gui/WaypointRenderContext;F)I",
            at = @At("HEAD"), cancellable = true)
    private void xaerocomplement$renderLeft(Waypoint waypoint, WaypointRenderContext context, float partialTicks,
            CallbackInfoReturnable<Integer> cir) {
        if (ReadOnlyWaypoints.isStructure(waypoint.getThirdPartyOrigin())) {
            cir.setReturnValue(-xaerocomplement$HALF);
        }
    }

    @Inject(method = "getRenderBoxRight(Lxaero/map/mods/gui/Waypoint;Lxaero/map/mods/gui/WaypointRenderContext;F)I",
            at = @At("HEAD"), cancellable = true)
    private void xaerocomplement$renderRight(Waypoint waypoint, WaypointRenderContext context, float partialTicks,
            CallbackInfoReturnable<Integer> cir) {
        if (ReadOnlyWaypoints.isStructure(waypoint.getThirdPartyOrigin())) {
            cir.setReturnValue(xaerocomplement$HALF);
        }
    }

    @Inject(method = "getRenderBoxTop(Lxaero/map/mods/gui/Waypoint;Lxaero/map/mods/gui/WaypointRenderContext;F)I",
            at = @At("HEAD"), cancellable = true)
    private void xaerocomplement$renderTop(Waypoint waypoint, WaypointRenderContext context, float partialTicks,
            CallbackInfoReturnable<Integer> cir) {
        if (ReadOnlyWaypoints.isStructure(waypoint.getThirdPartyOrigin())) {
            cir.setReturnValue(-xaerocomplement$HALF);
        }
    }

    @Inject(method = "getRenderBoxBottom(Lxaero/map/mods/gui/Waypoint;Lxaero/map/mods/gui/WaypointRenderContext;F)I",
            at = @At("HEAD"), cancellable = true)
    private void xaerocomplement$renderBottom(Waypoint waypoint, WaypointRenderContext context, float partialTicks,
            CallbackInfoReturnable<Integer> cir) {
        if (ReadOnlyWaypoints.isStructure(waypoint.getThirdPartyOrigin())) {
            cir.setReturnValue(xaerocomplement$HALF);
        }
    }

    /** The header of the right-click menu takes the waypoint's colour; use a neutral dark one instead. */
    @Inject(method = "getRightClickTitleBackgroundColor(Lxaero/map/mods/gui/Waypoint;)I", at = @At("HEAD"), cancellable = true)
    private void xaerocomplement$neutralTitle(Waypoint waypoint, CallbackInfoReturnable<Integer> cir) {
        if (ReadOnlyWaypoints.isStructure(waypoint.getThirdPartyOrigin())) {
            cir.setReturnValue(0xFF303030);
        }
    }
}
