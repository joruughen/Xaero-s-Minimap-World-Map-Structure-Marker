package io.github.joruughen.xaerocomplement.server;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.storage.SavedDataStorage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DiscoveryDataTest {
    private static final Discovery.Key KEY = new Discovery.Key(Identifier.parse("minecraft:the_nether"),
            Identifier.parse("minecraft:fortress"), new ChunkPos(-7, 12));
    private static final BlockPos CENTER = new BlockPos(-100, 64, 200);
    private static final UUID ALICE = UUID.randomUUID();
    private static final UUID BOB = UUID.randomUUID();

    @BeforeAll
    static void detectVersion() {
        SharedConstants.tryDetectVersion();
    }

    @Test
    void recordsInstancesAndDiscoverers() {
        DiscoveryData data = new DiscoveryData();
        assertEquals(DiscoveryData.Result.NEW_INSTANCE, data.record(KEY, CENTER, ALICE));
        assertTrue(data.isDirty());

        data.setDirty(false);
        assertEquals(DiscoveryData.Result.KNOWN, data.record(KEY, CENTER, ALICE));
        assertFalse(data.isDirty());

        assertEquals(DiscoveryData.Result.NEW_DISCOVERER, data.record(KEY, CENTER, BOB));
        assertTrue(data.isDirty());
        assertEquals(1, data.all().size());
        assertEquals(Set.of(ALICE, BOB), data.get(KEY).discoverers());
    }

    @Test
    void survivesASaveAndReload(@TempDir Path folder) {
        SavedDataStorage storage = new SavedDataStorage(folder, null, RegistryAccess.EMPTY);
        storage.computeIfAbsent(DiscoveryData.TYPE).record(KEY, CENTER, ALICE);
        storage.close();

        DiscoveryData loaded = new SavedDataStorage(folder, null, RegistryAccess.EMPTY).get(DiscoveryData.TYPE);

        assertEquals(List.of(new Discovery(KEY.structure(), KEY.dimension(), KEY.startChunk(), CENTER, Set.of(ALICE))),
                List.copyOf(loaded.all()));
        // The decoded discoverer set must still accept new players.
        assertEquals(DiscoveryData.Result.NEW_DISCOVERER, loaded.record(KEY, CENTER, BOB));
    }
}
