package io.github.joruughen.xaerocomplement.server;

import io.github.joruughen.xaerocomplement.common.StructureMarker;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WhitelistTest {
    private static final ResourceLocation CITY = new ResourceLocation("minecraft:ancient_city");

    private static Whitelist parse(Object... entries) {
        return Whitelist.parse(List.of(entries), entry -> {
            throw new AssertionError("unexpected invalid entry " + entry);
        });
    }

    @Test
    void derivesReadableNames() {
        Whitelist whitelist = parse("minecraft:ancient_city", "somemod:dungeons/big_tower");
        assertEquals("Ancient City", whitelist.name(CITY));
        assertEquals("Dungeons Big Tower", whitelist.name(new ResourceLocation("somemod:dungeons/big_tower")));
    }

    @Test
    void usesTrimmedCustomName() {
        assertEquals("Ciudad = Antigua", parse(" minecraft:ancient_city =  Ciudad = Antigua  ").name(CITY));
        assertEquals("Ancient City", parse("minecraft:ancient_city=   ").name(CITY));
    }

    @Test
    void reportsAndSkipsMalformedEntries() {
        List<Object> invalid = new ArrayList<>();
        Whitelist whitelist = Whitelist.parse(
                List.of("Not An Id", "", "=Name only", "minecraft:", "a:b:c", 5, "minecraft:ancient_city"),
                invalid::add);
        assertEquals(List.of("Not An Id", "", "=Name only", "minecraft:", "a:b:c", 5), invalid);
        assertEquals(List.of(CITY), List.copyOf(whitelist.ids()));
    }

    @Test
    void allowsEmptyList() {
        Whitelist whitelist = parse();
        assertTrue(whitelist.isEmpty());
        assertFalse(whitelist.contains(CITY));
    }

    @Test
    void truncatesNamesWithoutSplittingSurrogatePairs() {
        String plain = parse("minecraft:ancient_city=" + "a".repeat(500)).name(CITY);
        assertEquals(StructureMarker.MAX_NAME_LENGTH, plain.length());

        String emoji = "a".repeat(StructureMarker.MAX_NAME_LENGTH - 1) + "🏰";
        String truncated = parse("minecraft:ancient_city=" + emoji).name(CITY);
        assertEquals("a".repeat(StructureMarker.MAX_NAME_LENGTH - 1), truncated);
    }
}
