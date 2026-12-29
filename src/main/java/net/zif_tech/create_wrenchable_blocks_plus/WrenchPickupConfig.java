package net.zif_tech.create_wrenchable_blocks_plus;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class WrenchPickupConfig {
    public static final String MOD_ID = "create_wrenchable_blocks_plus";
    public static final String CONFIG_FILE_NAME = "create_wrenchable_blocks_plus.json";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private static final String DEFAULT_CONFIG = """
            {
              "values": [
                "minecraft:copper_bulb",
                "minecraft:exposed_copper_bulb",
                "minecraft:oxidized_copper_bulb",
                "minecraft:waxed_copper_bulb",
                "minecraft:waxed_exposed_copper_bulb",
                "minecraft:waxed_oxidized_copper_bulb",
                "minecraft:waxed_weathered_copper_bulb",
                "minecraft:weathered_copper_bulb",
                "minecraft:iron_bars",
                "minecraft:lantern",
                "minecraft:soul_lantern",
                "minecraft:dispenser",
                "minecraft:comparator",
                "minecraft:beacon",
                "minecraft:conduit",
                "minecraft:decorated_pot",
                "minecraft:end_rod",
                "minecraft:crafter",
                "minecraft:calibrated_sculk_sensor",
                "minecraft:jukebox",
                "minecraft:end_rod",
                "minecraft:lightning_rod",
                "minecraft:redstone_block",
                "minecraft:dropper",
                "#minecraft:anvil",
                "minecraft:note_block",
                "minecraft:crafting_table",
                "minecraft:enchanting_table",
                "minecraft:lodestone",
                "create:schematicannon",
                "create:schematic_table",
            
                "#minecraft:all_signs",
                "#c:skulls",
                "#minecraft:shulker_boxes",
                "#create:seats",
                "#c:chains",
                "#c:player_workstations/furnaces",
                "#c:glass_blocks/tinted",
                "#c:villager_job_sites",
                "#c:barrels",
                "#c:chests",
            
                "@sophisticatedbackpacks",
                "@sophisticatedstorage",
                "@computercraft",
                "@advancedperipherals",
                "@enderstorage",
                "@vista",
                "@trashcans",
                "@framedblocks"
              ],
              "remove": []
            }
            """;

    public static Path prepareGeneratedPack() throws IOException {
        Path configDir = FMLPaths.CONFIGDIR.get();
        Path configFile = configDir.resolve(CONFIG_FILE_NAME);

        Files.createDirectories(configDir);

        if (Files.notExists(configFile)) {
            Files.writeString(configFile, DEFAULT_CONFIG, StandardCharsets.UTF_8);
            LOGGER.info("Created {}", configFile.toAbsolutePath());
        }

        JsonObject config = readConfig(configFile);
        JsonObject tag = buildTag(config);

        Path packRoot = configDir.resolve(".wrenchable_blocks_pack");
        Path tagFile = packRoot
                .resolve("data")
                .resolve("create")
                .resolve("tags")
                .resolve("block")
                .resolve("wrench_pickup.json");

        Files.createDirectories(tagFile.getParent());

        Path packMeta = packRoot.resolve("pack.mcmeta");
        Files.writeString(
                packMeta,
                """
                {
                  "pack": {
                    "pack_format": 48,
                    "description": "Create: Wrenchable Blocks+"
                  }
                }
                """,
                StandardCharsets.UTF_8
        );

        Files.writeString( tagFile, GSON.toJson(tag) + System.lineSeparator(), StandardCharsets.UTF_8 );

        return packRoot;
    }

    private static JsonObject readConfig(Path configFile) throws IOException {
        String json = Files.readString(configFile, StandardCharsets.UTF_8);

        try {
            JsonElement parsed = GSON.fromJson(json, JsonElement.class);
            if (parsed == null || !parsed.isJsonObject())
                throw new JsonParseException("Root element must be a JSON object");

            return parsed.getAsJsonObject();
        }
        catch (JsonParseException | IllegalStateException e) {
            LOGGER.error("Invalid JSON in {}. Replacing it with the default configuration.", configFile, e);
            Files.writeString(configFile, DEFAULT_CONFIG, StandardCharsets.UTF_8);
            return GSON.fromJson(DEFAULT_CONFIG, JsonObject.class);
        }
    }

    private static JsonObject buildTag(JsonObject config) {
        JsonObject result = new JsonObject();
        result.add("values", readEntries(config, "values"));
        result.add("remove", readEntries(config, "remove"));
        return result;
    }

    private static JsonArray readEntries(JsonObject config, String key) {
        JsonArray result = new JsonArray();
        Set<String> seen = new HashSet<>();

        JsonElement element = config.get(key);
        if (element == null) return result;


        if (!element.isJsonArray()) {
            LOGGER.warn("Config field '{}' must be an array; ignoring it.", key);
            return result;
        }

        for (JsonElement entry : element.getAsJsonArray()) {
            if (!entry.isJsonPrimitive() || !entry.getAsJsonPrimitive().isString()) {
                LOGGER.warn("Ignoring non-string entry in '{}': {}", key, entry);
                continue;
            }

            String value = entry.getAsString().trim();
            if (value.isEmpty()) {
                continue;
            }

            if (ModBlockCollector.isModReference(value)) {
                String modId = ModBlockCollector.extractModId(value);
                if (modId != null) {
                    List<String> modBlocks = ModBlockCollector.getBlocksFromMod(modId);
                    for (String blockId : modBlocks) {
                        if (seen.add(blockId)) {
                            addOptionalEntry(result, blockId);
                            LOGGER.info("Added optional block '{}' from mod '{}' via @{} reference", blockId, modId, modId);
                        }
                    }
                }
                continue;
            }

            if (!seen.add(value)) continue;

            if (!looksLikeTagEntry(value))
                LOGGER.warn( "Entry '{}' in '{}' does not look like a block/tag id. It will still be written so Minecraft can report the exact tag error.", value, key );

            addOptionalEntry(result, value);
        }
        return result;
    }

    /**
     * Writes an optional tag entry so missing blocks or nested tags from
     * other mods do not prevent the entire wrench_pickup tag from loading.
     */
    private static void addOptionalEntry(JsonArray result, String id) {
        JsonObject entry = new JsonObject();
        entry.addProperty("id", id);
        entry.addProperty("required", false);
        result.add(entry);
    }

    private static boolean looksLikeTagEntry(String value) {
        String candidate = value.startsWith("#") ? value.substring(1) : value;
        int separator = candidate.indexOf(':');

        if (separator <= 0 || separator == candidate.length() - 1) return false;

        String namespace = candidate.substring(0, separator);
        String path = candidate.substring(separator + 1);
        return namespace.matches("[a-z0-9_.-]+") && path.matches("[a-z0-9_./-]+") && !path.endsWith("/");
    }
}