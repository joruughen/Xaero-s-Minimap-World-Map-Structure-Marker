package io.github.joruughen.xaerocomplement.client;

import net.minecraft.client.Minecraft;
import xaero.hud.minimap.world.MinimapWorld;
import xaero.map.gui.GuiMap;
import xaero.map.mods.SupportMods;

/** The only class touching Xaero's World Map: load it only when that mod is present. */
final class WorldMapSupport {
    /** The waypoint world shown by the open world map screen, which may be of another dimension; null otherwise. */
    static MinimapWorld viewedWorld() {
        if (!(Minecraft.getInstance().gui.screen() instanceof GuiMap) || !SupportMods.minimap()) {
            return null;
        }
        return SupportMods.xaeroMinimap.getMapWaypointWorld();
    }

    static void refreshWaypoints() {
        if (SupportMods.minimap()) {
            SupportMods.xaeroMinimap.requestWaypointsRefresh();
        }
    }

    private WorldMapSupport() {
    }
}
