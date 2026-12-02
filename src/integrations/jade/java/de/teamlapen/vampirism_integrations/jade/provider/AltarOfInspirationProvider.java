package de.teamlapen.vampirism_integrations.jade.provider;

import de.teamlapen.vampirism.common.util.Helper;
import de.teamlapen.vampirism_integrations.jade.JadePlugin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum AltarOfInspirationProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip iTooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
        if(Helper.isVampire(blockAccessor.getPlayer())) {
            iTooltip.add(Component.translatable("tooltip.factionapi.for_to_levels", 2, 4));
        }
    }

    @Override
    public Identifier getUid() {
        return JadePlugin.ALTAR_OF_INSPIRATION;
    }
}
