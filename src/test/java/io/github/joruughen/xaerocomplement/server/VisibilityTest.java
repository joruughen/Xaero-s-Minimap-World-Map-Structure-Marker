package io.github.joruughen.xaerocomplement.server;

import io.github.joruughen.xaerocomplement.common.StructureMarker;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VisibilityTest {
    private static final ResourceLocation CITY = new ResourceLocation("minecraft:ancient_city");
    private static final ResourceLocation OVERWORLD = new ResourceLocation("minecraft:overworld");
    private static final UUID ALICE = new UUID(0, 1);
    private static final UUID BOB = new UUID(0, 2);
    private static final Discovery ALICES = new Discovery(CITY, OVERWORLD, new ChunkPos(3, -4),
            new BlockPos(50, -40, -60), Set.of(ALICE));
    private static final Whitelist LISTED = whitelist("minecraft:ancient_city=Ciudad Antigua");

    private static Whitelist whitelist(String... entries) {
        return Whitelist.parse(List.of(entries), entry -> {
        });
    }

    @Test
    void sharedDiscoveriesAreVisibleToEveryone() {
        assertTrue(Visibility.isVisible(ALICES, ALICE, LISTED, true));
        assertTrue(Visibility.isVisible(ALICES, BOB, LISTED, true));
    }

    @Test
    void unsharedDiscoveriesAreVisibleOnlyToDiscoverers() {
        assertTrue(Visibility.isVisible(ALICES, ALICE, LISTED, false));
        assertFalse(Visibility.isVisible(ALICES, BOB, LISTED, false));
    }

    @Test
    void structuresOffTheWhitelistAreHidden() {
        assertFalse(Visibility.isVisible(ALICES, ALICE, Whitelist.EMPTY, true));
        assertFalse(Visibility.isVisible(ALICES, ALICE, whitelist("minecraft:stronghold"), false));
    }

    @Test
    void markersTakeTheirNameFromTheCurrentWhitelist() {
        assertEquals(List.of(new StructureMarker("minecraft:overworld|minecraft:ancient_city|3,-4", OVERWORLD,
                        "Ciudad Antigua", new BlockPos(50, -40, -60))),
                Visibility.visibleMarkers(List.of(ALICES), BOB, LISTED, true));
        assertEquals("Renamed", Visibility.visibleMarkers(List.of(ALICES), ALICE,
                whitelist("minecraft:ancient_city=Renamed"), false).get(0).name());
        assertEquals(List.of(), Visibility.visibleMarkers(List.of(ALICES), BOB, LISTED, false));
    }

    @Test
    void decidesWhoIsToldAboutADiscovery() {
        assertEquals(Visibility.Audience.EVERYONE,
                Visibility.audience(DiscoveryData.Result.NEW_INSTANCE, true));
        assertEquals(Visibility.Audience.DISCOVERER,
                Visibility.audience(DiscoveryData.Result.NEW_INSTANCE, false));
        assertEquals(Visibility.Audience.DISCOVERER,
                Visibility.audience(DiscoveryData.Result.NEW_DISCOVERER, true));
        assertEquals(Visibility.Audience.DISCOVERER,
                Visibility.audience(DiscoveryData.Result.NEW_DISCOVERER, false));
        assertEquals(Visibility.Audience.NOBODY, Visibility.audience(DiscoveryData.Result.KNOWN, true));
        assertEquals(Visibility.Audience.NOBODY, Visibility.audience(DiscoveryData.Result.KNOWN, false));
    }
}
