package net.zif_tech.create_wrenchable_blocks_plus;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public final class ModBlockCollector {
    private static final Logger LOGGER = LoggerFactory.getLogger(WrenchPickupConfig.MOD_ID);

    public static List<String> getBlocksFromMod(String modId) {
        List<String> blocks = new ArrayList<>();

        if (!ModList.get().isLoaded(modId)) {
            LOGGER.warn("Mod '{}' is not loaded, skipping", modId);
            return blocks;
        }

        for (ResourceLocation id : BuiltInRegistries.BLOCK.keySet()) {
            if (id.getNamespace().equals(modId)) {
                blocks.add(id.toString());
            }
        }

        if (blocks.isEmpty())
            LOGGER.warn("No blocks found for mod '{}'", modId);
        else
            LOGGER.debug("Found {} blocks for mod '{}'", blocks.size(), modId);

        return blocks;
    }

    public static boolean isModReference(String value) {
        return value != null && value.startsWith("@") && value.length() > 1;
    }

    public static String extractModId(String reference) {
        if (!isModReference(reference)) return null;
        return reference.substring(1);
    }
}