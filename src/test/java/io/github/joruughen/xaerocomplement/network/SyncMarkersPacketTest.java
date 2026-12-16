package io.github.joruughen.xaerocomplement.network;

import io.github.joruughen.xaerocomplement.common.StructureMarker;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SyncMarkersPacketTest {
    private static StructureMarker marker(int i) {
        return new StructureMarker("minecraft:overworld|minecraft:igloo|" + i + ",0",
                new ResourceLocation("minecraft:overworld"), "Iglú Ñandú " + i, new BlockPos(i, -60, -i));
    }

    private static SyncMarkersPacket roundTrip(SyncMarkersPacket packet) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        packet.encode(buffer);
        SyncMarkersPacket decoded = SyncMarkersPacket.decode(buffer);
        assertEquals(0, buffer.readableBytes());
        return decoded;
    }

    @Test
    void survivesTheWire() {
        SyncMarkersPacket packet = new SyncMarkersPacket(true, false, true, List.of(marker(1), marker(2)));
        assertEquals(packet, roundTrip(packet));
        SyncMarkersPacket empty = new SyncMarkersPacket(false, true, false, List.of());
        assertEquals(empty, roundTrip(empty));
    }

    @Test
    void splitsLargeSyncsAndOnlyReplacesWithTheFirstPacket() {
        List<StructureMarker> markers = IntStream.range(0, SyncMarkersPacket.MAX_MARKERS + 1)
                .mapToObj(SyncMarkersPacketTest::marker).toList();
        List<SyncMarkersPacket> packets = SyncMarkersPacket.split(true, false, true, markers);
        assertEquals(2, packets.size());
        assertEquals(List.of(true, false), packets.stream().map(SyncMarkersPacket::replace).toList());
        assertEquals(markers, packets.stream().flatMap(p -> roundTrip(p).markers().stream()).toList());
        assertEquals(1, SyncMarkersPacket.split(true, false, false, List.of()).size());
    }
}
