package de.teamlapen.vampirism_integrations.mca.client;

import net.conczin.mca.client.render.VillagerEntityMCARenderer;
import net.conczin.mca.client.render.VillagerRenderData;
import net.conczin.mca.client.render.VillagerStateHolder;
import net.conczin.mca.client.render.VillagerVisuals;
import net.conczin.mca.client.resources.EyeTextureLayers;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

/**
 * Renders vampire MCA villagers with red eyes. MCA's face layer tints the eye texture with the eye color, so we only have to replace the color in the captured visuals.
 */
public class ConvertedVillagerMCARenderer extends VillagerEntityMCARenderer {

    private static final int EYE_COLOR = 0xFFD00000;

    public ConvertedVillagerMCARenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void extractRenderState(VillagerEntityMCA entity, AvatarRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        VillagerStateHolder holder = VillagerStateHolder.require(state);
        VillagerRenderData data = holder.mca$getVillagerRenderData();
        if (data != null && data.visuals() != null) {
            holder.mca$setVillagerRenderData(new VillagerRenderData(data.playerModel(), withVampireEyes(data.visuals())));
        }
    }

    private static VillagerVisuals withVampireEyes(VillagerVisuals v) {
        EyeTextureLayers.Appearance eyes = v.eyes();
        EyeTextureLayers.Appearance vampireEyes = new EyeTextureLayers.Appearance(eyes.style(), eyes.texture(), eyes.definition(), eyes.height(), EYE_COLOR, EYE_COLOR, false, false, eyes.brightness());
        return new VillagerVisuals(v.genderDataName(), v.female(), v.baby(), v.breastSize(), v.dimensions(), v.rawHorizontalScaleFactor(), v.rawVerticalScaleFactor(),
                v.burned(), v.albinism(), v.rainbowHair(), v.skinGene(), v.melaninGene(), v.hemoglobinGene(), v.eumelaninGene(), v.pheomelaninGene(),
                vampireEyes, v.skin(), v.hairBase(), v.hairBangs(), v.hairBack(), v.hairFront(), v.hairExtra(), v.skinDye(), v.hairDye(), v.clothes(),
                v.infectionProgress(), v.tickCount(), v.blinkTime(), v.sleeping(), v.deadOrDying(), v.slim(), v.zombie());
    }
}
