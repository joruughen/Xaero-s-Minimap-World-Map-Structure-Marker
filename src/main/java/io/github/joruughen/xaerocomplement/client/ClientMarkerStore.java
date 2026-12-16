package io.github.joruughen.xaerocomplement.client;

import io.github.joruughen.xaerocomplement.common.StructureMarker;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Markers received from the server, keyed by {@link StructureMarker#key()}. Client main thread only.
 * Deliberately free of client-only types, because the packet registration references it on servers too.
 */
public final class ClientMarkerStore {
    private static final Map<String, StructureMarker> MARKERS = new LinkedHashMap<>();
    private static int revision;
    private static boolean showInWorld;
    private static boolean showOnMinimap;

    public static void accept(boolean replace, boolean inWorld, boolean onMinimap, List<StructureMarker> markers) {
        showInWorld = inWorld;
        showOnMinimap = onMinimap;
        if (replace) {
            MARKERS.clear();
        }
        for (StructureMarker marker : markers) {
            MARKERS.put(marker.key(), marker);
        }
        revision++;
    }

    public static Collection<StructureMarker> all() {
        return Collections.unmodifiableCollection(MARKERS.values());
    }

    public static void clear() {
        MARKERS.clear();
        showInWorld = false;
        showOnMinimap = false;
        revision++;
    }

    /** The server's choice of drawing structure waypoints in the world too. */
    public static boolean showInWorld() {
        return showInWorld;
    }

    /** The server's choice of drawing structure waypoints on the minimap too, not only on the World Map. */
    public static boolean showOnMinimap() {
        return showOnMinimap;
    }

    /** Changes whenever the markers may have changed. */
    public static int revision() {
        return revision;
    }

    private ClientMarkerStore() {
    }
}
