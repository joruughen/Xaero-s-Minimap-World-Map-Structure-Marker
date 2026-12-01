package io.github.joruughen.xaerocomplement.network;

import io.github.joruughen.xaerocomplement.common.StructureMarker;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.ArrayList;
import java.util.List;

/**
 * Server to client.
 *
 * @param replace     true to drop every marker the client holds before adding these
 * @param showInWorld whether the server wants structure waypoints drawn in the world, besides on the maps
 */
public record SyncMarkersPacket(boolean replace, boolean showInWorld, List<StructureMarker> markers) {
    /** Larger syncs are split into several packets to stay under the payload size limit. */
    public static final int MAX_MARKERS = 256;

    public static final StreamCodec<FriendlyByteBuf, SyncMarkersPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, SyncMarkersPacket::replace,
            ByteBufCodecs.BOOL, SyncMarkersPacket::showInWorld,
            StructureMarker.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_MARKERS)), SyncMarkersPacket::markers,
            SyncMarkersPacket::new);

    /** Splits a marker list into packets; only the first one keeps {@code replace}. */
    public static List<SyncMarkersPacket> split(boolean replace, boolean showInWorld, List<StructureMarker> markers) {
        List<SyncMarkersPacket> packets = new ArrayList<>();
        int from = 0;
        do {
            int to = Math.min(from + MAX_MARKERS, markers.size());
            packets.add(new SyncMarkersPacket(replace && from == 0, showInWorld, List.copyOf(markers.subList(from, to))));
            from = to;
        } while (from < markers.size());
        return packets;
    }
}
