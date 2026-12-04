package io.github.joruughen.xaerocomplement.client;

import io.github.joruughen.xaerocomplement.common.StructureMarker;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.ModList;
import xaero.common.minimap.waypoints.Waypoint;
import xaero.common.minimap.waypoints.WaypointVisibilityType;
import xaero.hud.minimap.BuiltInHudModules;
import xaero.hud.minimap.module.MinimapSession;
import xaero.hud.minimap.waypoint.WaypointColor;
import xaero.hud.minimap.waypoint.WaypointPurpose;
import xaero.hud.minimap.waypoint.WaypointRenderInfo;
import xaero.hud.minimap.waypoint.thirdparty.ThirdPartyWaypoints;
import xaero.hud.minimap.world.MinimapWorld;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Mirrors {@link ClientMarkerStore} into Xaero's third-party waypoints, which Xaero does not save as the player's own.
 * Every tick it also reverts whatever the player changed on them, except disabling (hiding) a waypoint.
 */
final class XaeroWaypoints {
    private static final ResourceLocation ORIGIN = ReadOnlyWaypoints.ORIGIN;
    /** Private-use codepoint drawn as a nether star, see assets/minecraft/font/default.json. */
    private static final String SYMBOL = "\uE9A0";
    /** Xaero requires one. Its box is not drawn (see IconBackground), so it only shows up in copies shared in chat. */
    private static final WaypointColor COLOR = WaypointColor.DARK_PURPLE;

    private final boolean worldMap = ModList.get().isLoaded("xaeroworldmap");
    /** Waypoints currently in {@link #target}, by marker key. */
    private final Map<String, Shown> shown = new HashMap<>();
    /** Keys the player disabled, so that they stay hidden when their waypoint is created again. */
    private final Set<String> hidden = new HashSet<>();
    /** Markers of {@link #dimension} as of {@link #revision}. */
    private List<StructureMarker> markers = List.of();
    private ThirdPartyWaypoints target;
    private ResourceKey<Level> dimension;
    private int revision;
    private boolean changed;

    void tick() {
        MinimapWorld world = Minecraft.getInstance().level == null ? null : targetWorld();
        if (world == null || world.getDimId() == null) {
            release();
        } else {
            reconcile(world.getContainer().getThirdPartyWaypointManager().get(ORIGIN), world.getDimId());
        }
        if (changed) {
            changed = false;
            // The world map keeps its own converted copy of the minimap's waypoints.
            if (worldMap) {
                WorldMapSupport.refreshWaypoints();
            }
        }
    }

    void logout() {
        release();
        hidden.clear();
        changed = false;
    }

    /** The waypoint world whose waypoints the player is looking at, or null if there is none yet. */
    private MinimapWorld targetWorld() {
        MinimapSession session = BuiltInHudModules.MINIMAP.getCurrentSession();
        if (session == null) {
            return null;
        }
        MinimapWorld viewed = worldMap ? WorldMapSupport.viewedWorld() : null;
        return viewed != null ? viewed : session.getWorldManager().getCurrentWorld();
    }

    private void reconcile(ThirdPartyWaypoints waypoints, ResourceKey<Level> dim) {
        if (waypoints != target || dim != dimension || revision != ClientMarkerStore.revision()) {
            if (waypoints != target) {
                release();
                target = waypoints;
            }
            dimension = dim;
            revision = ClientMarkerStore.revision();
            collectMarkers();
        }
        for (int i = 0; i < markers.size(); i++) {
            enforce(markers.get(i));
        }
    }

    /** Reloads the wanted markers and drops the waypoints that are no longer among them. */
    private void collectMarkers() {
        ResourceLocation dim = dimension.location();
        Map<String, StructureMarker> wanted = new LinkedHashMap<>();
        for (StructureMarker marker : ClientMarkerStore.all()) {
            if (marker.dimension().equals(dim)) {
                wanted.put(marker.key(), marker);
            }
        }
        List<String> stale = new ArrayList<>();
        for (String id : target.getIds()) {
            if (!wanted.containsKey(id)) {
                stale.add(id);
            }
        }
        stale.forEach(this::remove);
        markers = new ArrayList<>(wanted.values());
    }

    /** Makes sure the waypoint of a marker exists and is as we created it. */
    private void enforce(StructureMarker marker) {
        String id = marker.key();
        Waypoint waypoint = target.get(id);
        if (waypoint != null) {
            // Player customizations of third-party waypoints live in these overrides.
            revert(waypoint.getThirdPartyRenderOverride());
            revert(target.getRenderInfoOverrides().get(id));
            if (waypoint.isThirdPartyDeleted()) {
                waypoint.setThirdPartyDeleted(false);
                changed = true;
            }
        }
        Shown current = shown.get(id);
        if (current == null || current.waypoint != waypoint || !current.marker.equals(marker) || !current.isUntouched()) {
            add(marker);
        }
    }

    /** Clears an override, keeping only whether the player disabled the waypoint. */
    private void revert(WaypointRenderInfo override) {
        if (override == null || override.getInitials() == null && override.getWaypointColor() == null
                && override.getVisibility() == null && !override.isThirdPartyDeleted()) {
            return;
        }
        Boolean disabled = override.getDisabled();
        override.clear();
        override.setThirdPartyDeleted(false);
        if (disabled != null) {
            override.setDisabled(disabled);
        }
        changed = true;
    }

    private void add(StructureMarker marker) {
        String id = marker.key();
        remove(id);
        BlockPos pos = marker.pos();
        Waypoint waypoint = new Waypoint(pos.getX(), pos.getY(), pos.getZ(), marker.name(), SYMBOL, COLOR,
                WaypointPurpose.NORMAL, false, true);
        if (hidden.contains(id)) {
            waypoint.setDisabled(true);
        }
        target.add(id, waypoint);
        shown.put(id, Shown.of(marker, waypoint));
        changed = true;
    }

    private void remove(String id) {
        shown.remove(id);
        Waypoint waypoint = target.get(id);
        if (waypoint != null) {
            rememberHidden(id, waypoint);
            target.remove(id);
            changed = true;
        }
    }

    private void rememberHidden(String id, Waypoint waypoint) {
        WaypointRenderInfo override = waypoint.getThirdPartyRenderOverride();
        Boolean disabled = override == null ? null : override.getDisabled();
        if (disabled != null ? disabled : waypoint.isDisabled()) {
            hidden.add(id);
        } else {
            hidden.remove(id);
        }
    }

    /** Takes all our waypoints out of the collection we last filled. */
    private void release() {
        if (target == null) {
            return;
        }
        shown.forEach((id, entry) -> rememberHidden(id, entry.waypoint));
        target.clear();
        target = null;
        dimension = null;
        markers = List.of();
        shown.clear();
        changed = true;
    }

    /**
     * A waypoint and its state right after creation. Compared against what Xaero returned back then rather than what we
     * passed in, so that any normalization on Xaero's side does not make us recreate the waypoint every tick.
     */
    private record Shown(StructureMarker marker, Waypoint waypoint, int x, int y, int z, String name, String initials,
                         WaypointColor color, WaypointVisibilityType visibility, boolean temporary) {
        static Shown of(StructureMarker marker, Waypoint waypoint) {
            return new Shown(marker, waypoint, waypoint.getX(), waypoint.getY(), waypoint.getZ(), waypoint.getName(),
                    waypoint.getInitials(), waypoint.getWaypointColor(), waypoint.getVisibility(), waypoint.isTemporary());
        }

        boolean isUntouched() {
            return waypoint.getX() == x && waypoint.getY() == y && waypoint.getZ() == z
                    && Objects.equals(waypoint.getName(), name) && Objects.equals(waypoint.getInitials(), initials)
                    && waypoint.getWaypointColor() == color && waypoint.getVisibility() == visibility
                    && waypoint.isTemporary() == temporary;
        }
    }
}
