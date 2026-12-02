package de.teamlapen.vampirism_integrations.jade.provider;

import de.teamlapen.faction.api.world.entities.IFactionMob;
import de.teamlapen.vampirism_integrations.jade.JadePlugin;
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
            iTooltip.add(factionMob.getFaction().value().getName().copy().withStyle(style->style.withColor(factionMob.getFaction().value().getChatColor())));
        }
    }

    @Override
    public Identifier getUid() {
        return JadePlugin.ENTITY_FACTION;
    }
}
