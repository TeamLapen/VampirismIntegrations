package de.teamlapen.vampirism_integrations.wthit.provider;

import de.teamlapen.faction.api.world.entities.IFactionMob;
import de.teamlapen.vampirism.api.VampirismApi;
import de.teamlapen.vampirism.common.util.Helper;
import de.teamlapen.vampirism_integrations.wthit.WthitCommonPlugin;
import de.teamlapen.vampirism_integrations.wthit.component.BloodComponent;
import mcp.mobius.waila.api.IEntityAccessor;
import mcp.mobius.waila.api.IEntityComponentProvider;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.component.SpriteComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.PathfinderMob;

/**
 * Provides blood and faction of creatures
 */
public enum CreatureProvider implements IEntityComponentProvider {
    INSTANCE;

    @Override
    public void appendBody(ITooltip tooltip, IEntityAccessor accessor, IPluginConfig config) {
        if (!config.getBoolean(WthitCommonPlugin.SHOW_CREATURE_INFO) || !(accessor.getEntity() instanceof PathfinderMob mob)) {
            return;
        }
        if (Helper.isVampire(accessor.getPlayer())) {
            appendBlood(tooltip, mob, config);
        }
        if (mob instanceof IFactionMob factionMob) {
            var faction = factionMob.getFaction().value();
            tooltip.addLine(Component.translatable("text.vampirism_integrations.faction", faction.getName().copy().withStyle(style -> style.withColor(faction.getChatColor()))));
        }
    }

    private static void appendBlood(ITooltip tooltip, PathfinderMob mob, IPluginConfig config) {
        var creature = VampirismApi.extendedCreatureVampirism(mob);
        int blood = creature.getBlood();
        int maxBlood = creature.getMaxBlood();
        if (creature.hasPoisonousBlood()) {
            tooltip.addLine(Component.translatable("text.vampirism_integrations.blood.poisonous").withStyle(ChatFormatting.DARK_GREEN));
        } else if (blood > 0) {
            if (maxBlood > config.getInt(WthitCommonPlugin.BLOOD_LONG_MAX)) {
                tooltip.addLine()
                        .with(new SpriteComponent(BloodComponent.HALF, 9, 9))
                        .with(Component.literal("%d/%d".formatted(blood, maxBlood)).withStyle(ChatFormatting.RED));
            } else {
                tooltip.addLine(new BloodComponent(blood, maxBlood, config.getInt(WthitCommonPlugin.BLOOD_ICONS_PER_LINE)));
            }
        }
    }
}
