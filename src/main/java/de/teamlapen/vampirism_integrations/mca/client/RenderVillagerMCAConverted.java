package de.teamlapen.vampirism_integrations.mca.client;


import net.conczin.mca.client.model.MCAModelLayers;
import net.conczin.mca.client.model.VillagerOverlayModel;
import net.conczin.mca.client.render.VillagerEntityMCARenderer;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class RenderVillagerMCAConverted extends VillagerEntityMCARenderer {
    public RenderVillagerMCAConverted(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.addLayer(new LayerVampireFace<VillagerEntityMCA>(this, new VillagerOverlayModel<VillagerEntityMCA>(ctx.bakeLayer(MCAModelLayers.VILLAGER_FACE), false).hideWears()));
    }
}
