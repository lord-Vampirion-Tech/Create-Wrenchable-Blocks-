package net.zif_tech.create_wrenchable_blocks_plus;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.AddPackFindersEvent;

import java.nio.file.Path;
import java.util.Optional;

@Mod(WrenchPickupConfig.MOD_ID)
public final class WrenchableBlocksPlus {

    public WrenchableBlocksPlus(IEventBus modEventBus) {
        modEventBus.addListener(this::registerConfigPack);
    }

    private void registerConfigPack(final AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA) return;

        try {
            Path packRoot = WrenchPickupConfig.prepareGeneratedPack();

            PackLocationInfo location = new PackLocationInfo(
                    WrenchPickupConfig.MOD_ID + ":config",
                    Component.literal("Create: Wrenchable Blocks+"),
                    PackSource.BUILT_IN,
                    Optional.empty()
            );

            Pack pack = Pack.readMetaAndCreate(
                    location,
                    new PathPackResources.PathResourcesSupplier(packRoot),
                    PackType.SERVER_DATA,
                    new PackSelectionConfig( true, Pack.Position.TOP, false )
            );

            if (pack != null) event.addRepositorySource(consumer -> consumer.accept(pack));

        }
        catch (Exception e) {
            WrenchPickupConfig.LOGGER.error( "Failed to create the generated wrench pickup tag from {}", WrenchPickupConfig.CONFIG_FILE_NAME, e );
        }
    }
}
