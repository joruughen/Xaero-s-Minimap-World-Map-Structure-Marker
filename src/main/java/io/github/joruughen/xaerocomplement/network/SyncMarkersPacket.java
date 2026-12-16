package io.github.joruughen.xaerocomplement.network;

import io.github.joruughen.xaerocomplement.common.StructureMarker;
import net.minecraft.network.FriendlyByteBuf;

import java.util.ArrayList;
import java.util.List;

/**
 * Server to client.
 *
 * @param replace       true to drop every marker the client holds before adding these
 * @param showInWorld   whether the server wants structure waypoints drawn in the world
 * @param showOnMinimap whether the server wants structure waypoints drawn on the minimap, besides the World Map
 */
public record SyncMarkersPacket(boolean replace, boolean showInWorld, boolean showOnMinimap,
                                List<StructureMarker> markers) {
    /** Larger syncs are split into several packets to stay under the payload size limit. */
    public static final int MAX_MARKERS = 256;

    void encode(FriendlyByteBuf buffer) {
        buffer.writeBoolean(replace);
        buffer.writeBoolean(showInWorld);
        buffer.writeBoolean(showOnMinimap);
        buffer.writeCollection(markers, (out, marker) -> marker.write(out));
    }

    static SyncMarkersPacket decode(FriendlyByteBuf buffer) {
        return new SyncMarkersPacket(buffer.readBoolean(), buffer.readBoolean(), buffer.readBoolean(),
                buffer.readCollection(FriendlyByteBuf.limitValue(ArrayList::new, MAX_MARKERS), StructureMarker::read));
    }

    /** Splits a marker list into packets; only the first one keeps {@code replace}. */
    public static List<SyncMarkersPacket> split(boolean replace, boolean showInWorld, boolean showOnMinimap,
                                                List<StructureMarker> markers) {
        List<SyncMarkersPacket> packets = new ArrayList<>();
        int from = 0;
        do {
            int to = Math.min(from + MAX_MARKERS, markers.size());
            packets.add(new SyncMarkersPacket(replace && from == 0, showInWorld, showOnMinimap,
                    List.copyOf(markers.subList(from, to))));
            from = to;
        } while (from < markers.size());
        return packets;
    }
}
