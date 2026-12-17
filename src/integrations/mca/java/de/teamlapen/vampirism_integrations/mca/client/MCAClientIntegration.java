package de.teamlapen.vampirism_integrations.mca.client;

import de.teamlapen.integration.Integration;
import de.teamlapen.vampirism_integrations.mca.MCARegistration;
import net.conczin.mca.client.render.VillagerEntityMCARenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@Integration(modIds = "mca", dist = Dist.CLIENT)
public class MCAClientIntegration {

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(MCARegistration.MALE_AGGRESSIVE_VILLAGER.get(), VillagerEntityMCARenderer::new);
        event.registerEntityRenderer(MCARegistration.FEMALE_AGGRESSIVE_VILLAGER.get(), VillagerEntityMCARenderer::new);
        event.registerEntityRenderer(MCARegistration.MALE_CONVERTED_VILLAGER.get(), ConvertedVillagerMCARenderer::new);
        event.registerEntityRenderer(MCARegistration.FEMALE_CONVERTED_VILLAGER.get(), ConvertedVillagerMCARenderer::new);
    }
}
