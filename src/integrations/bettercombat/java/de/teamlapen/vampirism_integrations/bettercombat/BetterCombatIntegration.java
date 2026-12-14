package de.teamlapen.vampirism_integrations.bettercombat;

import de.teamlapen.integration.Integration;
import de.teamlapen.vampirism_integrations.util.IntegrationPacks;
import net.neoforged.bus.api.IEventBus;

@Integration(modIds = "bettercombat")
public class BetterCombatIntegration {

    public static final String NAME = "bettercombat";

    public BetterCombatIntegration(IEventBus modBus) {
        IntegrationPacks.registerPack(modBus, NAME);
    }
}
