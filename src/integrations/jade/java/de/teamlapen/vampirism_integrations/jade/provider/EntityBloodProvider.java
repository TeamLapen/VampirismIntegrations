package de.teamlapen.vampirism_integrations.jade.provider;

import de.teamlapen.vampirism.api.VampirismApi;
import de.teamlapen.vampirism.common.util.Helper;
import de.teamlapen.vampirism_integrations.jade.elements.BloodElement;
import de.teamlapen.vampirism_integrations.jade.JadePlugin;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.PathfinderMob;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum EntityBloodProvider implements IEntityComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip iTooltip, EntityAccessor entityAccessor, IPluginConfig iPluginConfig) {
        if(entityAccessor.getEntity() instanceof PathfinderMob e && Helper.isVampire(entityAccessor.getPlayer())){
            var x = VampirismApi.extendedCreatureVampirism(e);
            if (x.hasPoisonousBlood()) {
                iTooltip.add(Component.translatable("text.vampirism_integrations.blood.poisonous").withStyle(ChatFormatting.DARK_GREEN));
            } else {
                iTooltip.add(new BloodElement(x.getMaxBlood(), x.getBlood()));
            }
        }
    }

    @Override
    public Identifier getUid() {
        return JadePlugin.ENTITY_BLOOD;
    }
}
