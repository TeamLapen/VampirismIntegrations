package de.teamlapen.vampirism_integrations.ctov;

import de.teamlapen.integration.Integration;
import de.teamlapen.vampirism_integrations.util.IntegrationPacks;
import net.neoforged.bus.api.IEventBus;

/**
 * ChoiceTheorem's Overhauled Village integration.
 * <p>
 * Everything is data driven and shipped in the built-in {@code ctov} pack: Lithostitched worldgen modifiers add Vampirism totems and
 * hunter trainer houses to the CTOV villages, and {@code vampirism/single_jigsaw_pieces.json} limits the hunter trainer to one per village.
 */
@Integration(modIds = "ctov")
public class ChoiceTheoremOverhauledIntegration {

    public static final String NAME = "ctov";

    public ChoiceTheoremOverhauledIntegration(IEventBus modBus) {
        IntegrationPacks.registerPack(modBus, NAME);
    }
}
