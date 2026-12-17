package de.teamlapen.vampirism_integrations.mca;

import de.teamlapen.integration.Integration;
import de.teamlapen.vampirism_integrations.util.IntegrationPacks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;

/**
 * MCA Reborn integration.
 * <p>
 * MCA villagers can be converted into vampire villagers and become aggressive villagers during a vampire raid, while keeping their MCA identity (name, family, genetics, ...).
 */
@Integration(modIds = "mca")
public class MCAIntegration {

    public static final String NAME = "mca";

    public MCAIntegration(IEventBus modBus) {
        IntegrationPacks.registerPack(modBus, NAME);
        MCARegistration.register(modBus);
        NeoForge.EVENT_BUS.register(MCAEventHandler.class);
    }
}
