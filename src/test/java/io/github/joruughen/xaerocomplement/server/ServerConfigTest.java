package io.github.joruughen.xaerocomplement.server;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.toml.TomlFormat;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Runs the Forge spec the way Forge does when it reads the file. */
class ServerConfigTest {
    private static CommentedConfig load(String toml) {
        CommentedConfig config = TomlFormat.instance().createParser().parse(toml);
        if (!ServerConfig.SPEC.isCorrect(config)) {
            ServerConfig.SPEC.correct(config);
        }
        ServerConfig.SPEC.setConfig(config);
        ServerConfig.refresh();
        return config;
    }

    @Test
    void defaultsAreValidVanillaStructuresAndTheWrittenFileIsStable() {
        CommentedConfig config = load("");
        String written = TomlFormat.instance().createWriter().writeToString(config);

        assertTrue(ServerConfig.SPEC.isCorrect(TomlFormat.instance().createParser().parse(written)), written);
        ServerConfig.Settings settings = ServerConfig.settings();
        assertTrue(settings.shareDiscoveries());
        assertEquals(20, settings.checkIntervalTicks());
        assertEquals(false, settings.showInWorld());
        assertEquals(false, settings.showOnMinimap());
        assertEquals("Nether Fortress", settings.whitelist().name(new ResourceLocation("minecraft:fortress")));
        for (ResourceLocation id : settings.whitelist().ids()) {
            assertNotNull(ServerConfigTest.class.getResource(
                    "/data/" + id.getNamespace() + "/worldgen/structure/" + id.getPath() + ".json"), id.toString());
        }
    }

    @Test
    void malformedEntriesDoNotResetTheList() {
        CommentedConfig config = load("structures = [\"Not An Id\", 5, \"minecraft:igloo\"]");

        assertEquals(List.of("Not An Id", 5, "minecraft:igloo"), config.get("structures"));
        assertEquals(List.of(new ResourceLocation("minecraft:igloo")),
                List.copyOf(ServerConfig.settings().whitelist().ids()));
    }

    @Test
    void onlyMalformedEntriesStillDoNotRestoreTheDefaults() {
        CommentedConfig config = load("structures = [\"Not An Id\"]");

        assertEquals(List.of("Not An Id"), config.get("structures"));
        assertTrue(ServerConfig.settings().whitelist().isEmpty());
    }

    @Test
    void emptyListIsKept() {
        CommentedConfig config = load(
                "structures = []\nshareDiscoveries = false\ncheckIntervalTicks = 40\nshowInWorld = true\n"
                        + "showOnMinimap = true");

        assertEquals(List.of(), config.get("structures"));
        assertTrue(ServerConfig.settings().whitelist().isEmpty());
        assertEquals(false, ServerConfig.settings().shareDiscoveries());
        assertEquals(40, ServerConfig.settings().checkIntervalTicks());
        assertEquals(true, ServerConfig.settings().showInWorld());
        assertEquals(true, ServerConfig.settings().showOnMinimap());
    }
}
