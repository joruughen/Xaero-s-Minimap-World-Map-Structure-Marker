package io.github.joruughen.xaerocomplement.server;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * A structure instance somebody has been in. Its name is not stored: it comes from the current config.
 *
 * @param discoverers every player who has been inside, recorded whether or not discoveries are shared
 */
record Discovery(ResourceLocation structure, ResourceLocation dimension, ChunkPos startChunk, BlockPos center,
                 Set<UUID> discoverers) {
    private static final Codec<ChunkPos> CHUNK = Codec.LONG.xmap(ChunkPos::new, ChunkPos::toLong);
    private static final Codec<Set<UUID>> PLAYERS =
            UUIDUtil.CODEC.listOf().<Set<UUID>>xmap(LinkedHashSet::new, List::copyOf);

    static final Codec<Discovery> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("structure").forGetter(Discovery::structure),
            ResourceLocation.CODEC.fieldOf("dimension").forGetter(Discovery::dimension),
            CHUNK.fieldOf("start_chunk").forGetter(Discovery::startChunk),
            BlockPos.CODEC.fieldOf("center").forGetter(Discovery::center),
            PLAYERS.fieldOf("discoverers").forGetter(Discovery::discoverers)
    ).apply(instance, Discovery::new));

    Discovery {
        discoverers = new LinkedHashSet<>(discoverers);
    }

    /** What makes a structure instance unique. */
    record Key(ResourceLocation dimension, ResourceLocation structure, ChunkPos startChunk) {
        String asString() {
            return dimension + "|" + structure + "|" + startChunk.x + "," + startChunk.z;
        }
    }

    Key key() {
        return new Key(dimension, structure, startChunk);
    }
}
