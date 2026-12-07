package de.teamlapen.vampirism_integrations.guardvillagers;

import de.teamlapen.integration.Integration;
import net.neoforged.neoforge.common.NeoForge;

@Integration(modIds = "guardvillagers")
public class GuardVillagersIntegration {

    public GuardVillagersIntegration() {
        NeoForge.EVENT_BUS.register(GuardEventHandler.class);
    }
}
