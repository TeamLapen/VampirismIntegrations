package de.teamlapen.vampirism_integrations.bop;

import biomesoplenty.api.biome.BOPBiomes;
import de.teamlapen.integration.Integration;
import de.teamlapen.vampirism.api.VampirismApi;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Integration(modIds = "biomesoplenty")
public class BiomeOPlentyIntegration {

    @SubscribeEvent
    public static void common(FMLCommonSetupEvent event) {
        VampirismApi.services().sunDamageRegistry().addNoSundamageBiomes(BOPBiomes.OMINOUS_WOODS);
    }
}
