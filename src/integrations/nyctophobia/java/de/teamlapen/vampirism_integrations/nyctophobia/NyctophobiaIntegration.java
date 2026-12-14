package de.teamlapen.vampirism_integrations.nyctophobia;

import de.teamlapen.integration.Integration;
import de.teamlapen.vampirism_integrations.util.IntegrationPacks;
import net.neoforged.bus.api.IEventBus;

@Integration(modIds = "nyctophobia")
public class NyctophobiaIntegration {

    public static final String NAME = "nyctophobia";

    public NyctophobiaIntegration(IEventBus modBus) {
        IntegrationPacks.registerPack(modBus, NAME);
    }
}
