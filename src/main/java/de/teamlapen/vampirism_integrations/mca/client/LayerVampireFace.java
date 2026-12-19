package de.teamlapen.vampirism_integrations.mca.client;

import com.mojang.blaze3d.vertex.PoseStack;
import de.teamlapen.vampirism_integrations.util.REFERENCE;
import net.conczin.mca.MCAClient;
import net.conczin.mca.client.model.VillagerOverlayModel;
import net.conczin.mca.client.render.layer.VillagerLayer;
import net.conczin.mca.client.resources.EyeTextureLayers;
import net.conczin.mca.entity.VillagerLike;
import net.conczin.mca.entity.ai.Genetics;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class LayerVampireFace<T extends LivingEntity> extends VillagerLayer<T> {
    private static final int FACE_COUNT = 22;

    public LayerVampireFace(RenderLayerParent<T, PlayerModel<T>> renderer, VillagerOverlayModel<T> model) {
        super(renderer, model);
    }

    @Override
    protected void configureModel(T villager) {
        this.model.setAllVisible(false);
        this.model.head.visible = this.getParentModel().head.visible;
    }

    @Override
    protected void renderFinal(PoseStack transform, MultiBufferSource provider, int light, T villager, float tickDelta, Visibility visibility) {
        VillagerLike<?> appearance = MCAClient.resolveVillager(villager);
        int time = villager.tickCount / 2 + (int) (appearance.getGenetics().getGene(Genetics.HEMOGLOBIN) * 65536.0F);
        boolean blink = time % 50 == 1 || time % 57 == 1 || villager.isSleeping() || villager.isDeadOrDying();
        if (blink) { //Don't render vampire eyes when blinking
            return;
        }
        ResourceLocation skin = getSkin(appearance);
        if (canUse(skin)) {
            this.renderModel(transform, provider, light, -1, skin, LivingEntityRenderer.getOverlayCoords(villager, 0.0F), visibility);
        }
    }

    @Override
    protected boolean isTranslucent() {
        return true;
    }

    private static ResourceLocation getSkin(VillagerLike<?> villager) {
        int index = Math.floorMod(faceIndex(EyeTextureLayers.resolveTexture(villager)), FACE_COUNT);
        String gender = villager.getGenetics().getGender().getDataName();
        return cached("textures/mca/eye_overlay/" + gender + "/" + index + ".png", id -> ResourceLocation.fromNamespaceAndPath(REFERENCE.MODID, id));
    }

    private static int faceIndex(ResourceLocation face) {
        if (face == null) return 0;
        String path = face.getPath();
        String name = path.substring(path.lastIndexOf('/') + 1);
        int end = 0;
        while (end < name.length() && Character.isDigit(name.charAt(end))) end++;
        return end == 0 ? 0 : Integer.parseInt(name.substring(0, Math.min(end, 9)));
    }
}
