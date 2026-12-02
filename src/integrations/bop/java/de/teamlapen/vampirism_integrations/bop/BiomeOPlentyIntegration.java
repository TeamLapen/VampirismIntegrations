package de.teamlapen.vampirism_integrations.bop;

import biomesoplenty.api.biome.BOPBiomes;
import de.teamlapen.integration.Integration;
import de.teamlapen.vampirism.api.VampirismApi;
import de.teamlapen.vampirism_integrations.bop.data.BiomeOPlentyDataMapProvider;
import de.teamlapen.vampirism_integrations.bop.data.BiomeTagProvider;
import de.teamlapen.vampirism_integrations.util.IntegrationData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Integration(modIds = "biomesoplenty")
public class BiomeOPlentyIntegration {

    public static final String NAME = "bop";

    public BiomeOPlentyIntegration(IEventBus modBus) {
        IntegrationData.registerDataProviders(modBus, NAME, BiomeOPlentyDataMapProvider::new, BiomeTagProvider::new);
    }
}
