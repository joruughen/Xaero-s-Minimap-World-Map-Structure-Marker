package io.github.joruughen.xaerocomplement.server;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DiscoveryDataTest {
    private static final Discovery.Key KEY = new Discovery.Key(new ResourceLocation("minecraft:the_nether"),
            new ResourceLocation("minecraft:fortress"), new ChunkPos(-7, 12));
    private static final BlockPos CENTER = new BlockPos(-100, 64, 200);
    private static final UUID ALICE = UUID.randomUUID();
    private static final UUID BOB = UUID.randomUUID();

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
    void survivesASaveAndReload(@TempDir Path folder) throws IOException {
        DiscoveryData data = new DiscoveryData();
        data.record(KEY, CENTER, ALICE);
        File file = folder.resolve("data.dat").toFile();
        NbtIo.writeCompressed(data.save(new CompoundTag()), file);

        DiscoveryData loaded = DiscoveryData.load(NbtIo.readCompressed(file));

        assertEquals(List.of(new Discovery(KEY.structure(), KEY.dimension(), KEY.startChunk(), CENTER, Set.of(ALICE))),
                List.copyOf(loaded.all()));
        // The decoded discoverer set must still accept new players.
        assertEquals(DiscoveryData.Result.NEW_DISCOVERER, loaded.record(KEY, CENTER, BOB));
    }

    @Test
    void loadsAnEmptyOrMissingList() {
        assertTrue(DiscoveryData.load(new CompoundTag()).all().isEmpty());
        assertTrue(DiscoveryData.load(new DiscoveryData().save(new CompoundTag())).all().isEmpty());
    }
}
