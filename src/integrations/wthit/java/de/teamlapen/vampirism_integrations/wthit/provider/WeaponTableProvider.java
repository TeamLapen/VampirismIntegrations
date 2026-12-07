package de.teamlapen.vampirism_integrations.wthit.provider;

import de.teamlapen.vampirism.common.world.blocks.WeaponTableBlock;
import de.teamlapen.vampirism_integrations.wthit.WthitCommonPlugin;
import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.component.ItemComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;

/**
 * Provides the lava level of weapon tables
 */
public enum WeaponTableProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
        if (!config.getBoolean(WthitCommonPlugin.WEAPON_TABLE)) {
            return;
        }
        int lava = accessor.getBlockState().getValue(WeaponTableBlock.LAVA);
        tooltip.addLine()
                .with(new ItemComponent(lava > 0 ? Items.LAVA_BUCKET : Items.BUCKET))
                .with(Component.literal("%s/%s".formatted(lava, WeaponTableBlock.MAX_LAVA)));
    }
}
