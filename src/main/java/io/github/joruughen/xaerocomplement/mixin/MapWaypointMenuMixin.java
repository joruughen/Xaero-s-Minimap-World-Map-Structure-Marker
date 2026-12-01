package io.github.joruughen.xaerocomplement.mixin;

import io.github.joruughen.xaerocomplement.client.IconBackground;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xaero.map.mods.gui.Waypoint;

/** World Map's waypoint mini-menu: no coloured box behind the nether star. */
@Pseudo
@Mixin(targets = "xaero.map.mods.gui.WaypointMenuRenderer", remap = false)
abstract class MapWaypointMenuMixin {
    private static final String RENDER = "renderInMenu(Lxaero/map/mods/gui/Waypoint;"
            + "Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/screens/Screen;IIDZZ"
            + "Lnet/minecraft/client/Minecraft;ZI)V";

    @Inject(method = RENDER, at = @At("HEAD"))
    private void xaerocomplement$beginEntry(Waypoint waypoint, GuiGraphicsExtractor graphics, Screen screen, int mouseX,
                                            int mouseY, double scale, boolean enabled, boolean hovered, Minecraft mc,
                                            boolean pressed, int textX, CallbackInfo ci) {
        IconBackground.begin(waypoint.getThirdPartyOrigin());
    }

    @Inject(method = RENDER, at = @At("RETURN"))
    private void xaerocomplement$endEntry(CallbackInfo ci) {
        IconBackground.end();
    }
}
