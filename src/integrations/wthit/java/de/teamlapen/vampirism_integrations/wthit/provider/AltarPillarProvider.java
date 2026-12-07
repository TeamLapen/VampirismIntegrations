package de.teamlapen.vampirism_integrations.wthit.provider;

import de.teamlapen.vampirism.common.world.blocks.AltarPillarBlock;
import de.teamlapen.vampirism_integrations.wthit.WthitCommonPlugin;
import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.component.ItemComponent;
import net.minecraft.network.chat.Component;

/**
 * Provides filling and value of altar pillars
 */
public enum AltarPillarProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
        if (!config.getBoolean(WthitCommonPlugin.ALTAR_PILLAR)) {
            return;
        }
        AltarPillarBlock.FillType type = accessor.getBlockState().getValue(AltarPillarBlock.PILLAR_TYPE);
        float value = type.getValue();
        if (value > 0) {
            tooltip.addLine()
                    .with(new ItemComponent(type.fillerBlock))
                    .with(Component.translatable("text.vampirism_integrations.value", value));
        }
    }
}
