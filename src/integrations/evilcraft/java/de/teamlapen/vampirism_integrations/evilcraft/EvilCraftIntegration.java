package de.teamlapen.vampirism_integrations.evilcraft;

import de.teamlapen.integration.Integration;
import de.teamlapen.vampirism_integrations.evilcraft.data.EvilCraftDataMapProvider;
import de.teamlapen.vampirism_integrations.util.IntegrationData;
import net.neoforged.bus.api.IEventBus;

@Integration(modIds = "evilcraft")
public class EvilCraftIntegration {

    public static final String NAME = "evilcraft";

    public EvilCraftIntegration(IEventBus modBus) {
        IntegrationData.registerDataProviders(modBus, NAME, EvilCraftDataMapProvider::new);
    }
}
