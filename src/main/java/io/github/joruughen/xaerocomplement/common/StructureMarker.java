package io.github.joruughen.xaerocomplement.common;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

/**
 * A discovered structure as the client sees it.
 *
 * @param key       stable, unique id of this structure instance (dimension, structure id and start chunk)
 * @param dimension id of the dimension the structure is in
 * @param name      display name, already resolved by the server from its whitelist
 * @param pos       center of the structure
 */
public record StructureMarker(String key, Identifier dimension, String name, BlockPos pos) {
    /** Keys contain two unbounded identifiers; going over the limit would disconnect the receiving player. */
    public static final int MAX_KEY_LENGTH = 32767;
    public static final int MAX_NAME_LENGTH = 128;

    public static final StreamCodec<FriendlyByteBuf, StructureMarker> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(MAX_KEY_LENGTH), StructureMarker::key,
            Identifier.STREAM_CODEC, StructureMarker::dimension,
            ByteBufCodecs.stringUtf8(MAX_NAME_LENGTH), StructureMarker::name,
            BlockPos.STREAM_CODEC, StructureMarker::pos,
            StructureMarker::new);
}
