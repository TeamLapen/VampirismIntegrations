package de.teamlapen.vampirism_integrations.ctov;

import de.teamlapen.integration.Integration;
import de.teamlapen.vampirism_integrations.util.IntegrationData;
import de.teamlapen.vampirism_integrations.util.IntegrationPacks;
import net.neoforged.bus.api.IEventBus;

@Integration(modIds = "ctov")
public class ChoiceTheoremOverhauledIntegration {

    public static final String NAME = "ctov";

    public ChoiceTheoremOverhauledIntegration(IEventBus modBus) {
        IntegrationPacks.registerPack(modBus, NAME);
    }
}
