package de.teamlapen.vampirism_integrations.jade.provider;

import de.teamlapen.faction.api.world.entities.IFactionMob;
import de.teamlapen.vampirism_integrations.jade.JadePlugin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum EntityFactionProvider implements IEntityComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip iTooltip, EntityAccessor entityAccessor, IPluginConfig iPluginConfig) {
        if(entityAccessor.getEntity() instanceof IFactionMob factionMob){
            var faction = factionMob.getFaction().value();
            iTooltip.add(Component.translatable("text.vampirism_integrations.faction", faction.getName().withStyle(style -> style.withColor(faction.getChatColor()))));
        }
    }

    @Override
    public Identifier getUid() {
        return JadePlugin.ENTITY_FACTION;
    }
}
