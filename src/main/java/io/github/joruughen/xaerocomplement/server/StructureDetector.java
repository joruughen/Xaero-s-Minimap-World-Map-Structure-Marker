package io.github.joruughen.xaerocomplement.server;

import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.Map;
import java.util.function.BiConsumer;

final class StructureDetector {
    /** Passes on every whitelisted structure that has a piece containing {@code pos}. */
    static void forEachAt(ServerLevel level, BlockPos pos, Whitelist whitelist,
                          BiConsumer<ResourceLocation, StructureStart> consumer) {
        // Never load the player's own chunk from here, e.g. right after a long teleport.
        if (!level.getChunkSource().hasChunk(SectionPos.blockToSectionCoord(pos.getX()),
                SectionPos.blockToSectionCoord(pos.getZ()))) {
            return;
        }
        StructureManager manager = level.structureManager();
        Map<Structure, LongSet> references = manager.getAllStructuresAt(pos);
        if (references.isEmpty()) {
            return;
        }
        Registry<Structure> registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        for (Map.Entry<Structure, LongSet> reference : references.entrySet()) {
            ResourceLocation id = registry.getKey(reference.getKey());
            if (id != null && whitelist.contains(id)) {
                manager.fillStartsForStructure(reference.getKey(), reference.getValue(), start -> {
                    if (manager.structureHasPieceAt(pos, start)) {
                        consumer.accept(id, start);
                    }
                });
            }
        }
    }

    private StructureDetector() {
    }
}
