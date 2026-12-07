package de.teamlapen.vampirism_integrations.wthit.provider;

import de.teamlapen.vampirism.common.util.Helper;
import de.teamlapen.vampirism_integrations.wthit.WthitCommonPlugin;
import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

import java.util.function.Predicate;

/**
 * Provides the level range a leveling block is used for
 */
public enum LevelRangeProvider implements IBlockComponentProvider {
    ALTAR_OF_INSPIRATION(WthitCommonPlugin.ALTAR_OF_INSPIRATION, player -> Helper.isVampire(player), 2, 4),
    ALTAR_OF_INFUSION(WthitCommonPlugin.ALTAR_OF_INFUSION, player -> Helper.isVampire(player), 5, 14),
    RESEARCH_TABLE(WthitCommonPlugin.RESEARCH_TABLE, player -> Helper.isHunter(player), 5, 14);

    private final Identifier config;
    private final Predicate<Player> canUse;
    private final int minLevel;
    private final int maxLevel;

    LevelRangeProvider(Identifier config, Predicate<Player> canUse, int minLevel, int maxLevel) {
        this.config = config;
        this.canUse = canUse;
        this.minLevel = minLevel;
        this.maxLevel = maxLevel;
    }

    @Override
    public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
        if (config.getBoolean(this.config) && this.canUse.test(accessor.getPlayer())) {
            tooltip.addLine(Component.translatable("tooltip.factionapi.for_to_levels", this.minLevel, this.maxLevel));
        }
    }
}
