package io.github.joruughen.xaerocomplement.server;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.ForgeConfigSpec;
import org.slf4j.Logger;

import java.util.List;

/** {@code config/xaerocomplement-server.toml}. */
final class ServerConfig {
    static final String FILE_NAME = "xaerocomplement-server.toml";

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final List<String> DEFAULT_STRUCTURES = List.of(
            "minecraft:ancient_city",
            "minecraft:bastion_remnant",
            "minecraft:end_city",
            "minecraft:fortress=Nether Fortress",
            "minecraft:mansion=Woodland Mansion",
            "minecraft:monument=Ocean Monument",
            "minecraft:stronghold",
            "minecraft:trial_chambers");

    static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.ConfigValue<List<?>> STRUCTURES;
    private static final ForgeConfigSpec.BooleanValue SHARE_DISCOVERIES;
    private static final ForgeConfigSpec.IntValue CHECK_INTERVAL_TICKS;
    private static final ForgeConfigSpec.BooleanValue SHOW_IN_WORLD;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        // Not defineList: Forge drops the elements it rejects and restores the defaults when none are left.
        // Any list is accepted here and Whitelist.parse validates each entry.
        STRUCTURES = builder.comment(
                        "ES: Estructuras que generan un waypoint al entrar en ellas.",
                        "    Formato: \"namespace:ruta\" o \"namespace:ruta=Nombre personalizado\",",
                        "    por ejemplo \"minecraft:ancient_city=Ciudad Antigua\". Puede estar vacia ([]).",
                        "EN: Structures that create a waypoint when a player enters them.",
                        "    Format: \"namespace:path\" or \"namespace:path=Custom Name\". May be empty ([]).")
                .define("structures", (List<?>) DEFAULT_STRUCTURES, value -> value instanceof List<?>);
        SHARE_DISCOVERIES = builder.comment(
                        "ES: true: cada descubrimiento se comparte con todos los jugadores (conectados o no).",
                        "    false: cada jugador solo ve lo que ha descubierto el mismo.",
                        "EN: true: every discovery is shared with all players, online or not.",
                        "    false: each player only sees what they discovered themselves.")
                .define("shareDiscoveries", true);
        CHECK_INTERVAL_TICKS = builder.comment(
                        "ES: Cada cuantos ticks se comprueba en que estructuras estan los jugadores (20 ticks = 1 segundo).",
                        "EN: How often, in ticks, to check which structures players are in (20 ticks = 1 second).")
                .defineInRange("checkIntervalTicks", 20, 1, 1200);
        SHOW_IN_WORLD = builder.comment(
                        "ES: true: los waypoints de estructuras tambien se ven flotando en el mundo.",
                        "    false: solo aparecen en el minimapa, el mapa y la lista de waypoints.",
                        "EN: true: structure waypoints are also drawn floating in the world.",
                        "    false: they only appear on the minimap, the world map and the waypoint list.")
                .define("showInWorld", false);
        SPEC = builder.build();
    }

    record Settings(Whitelist whitelist, boolean shareDiscoveries, int checkIntervalTicks, boolean showInWorld) {
    }

    // Replaced as a whole, because Forge reloads configs on its file watcher thread.
    private static volatile Settings settings = new Settings(Whitelist.EMPTY, true, 20, false);

    static Settings settings() {
        return settings;
    }

    /** Reads the loaded config into {@link #settings()}. */
    static void refresh() {
        Whitelist whitelist = Whitelist.parse(STRUCTURES.get(), entry -> LOGGER.warn(
                "Ignoring malformed entry in {} 'structures': '{}' (expected \"namespace:path\" or \"namespace:path=Name\")",
                FILE_NAME, entry));
        settings = new Settings(whitelist, SHARE_DISCOVERIES.get(), CHECK_INTERVAL_TICKS.get(), SHOW_IN_WORLD.get());
    }

    private ServerConfig() {
    }
}
