package de.teamlapen.vampirism_integrations.wthit.provider;

import de.teamlapen.vampirism.common.core.ModItems;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.component.ItemComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * Shared handling of the fabric filter used by the blood grinder and blood sieve
 */
final class FilterTooltip {

    private static final int NO_FILTER = -1;

    private FilterTooltip() {
    }

    /**
     * @return the remaining durability in percent or {@link #NO_FILTER}
     */
    static int durability(ItemStack filter) {
        if (filter.isEmpty() || !filter.isDamageableItem() || filter.isBroken()) {
            return NO_FILTER;
        }
        int maxDamage = filter.getMaxDamage();
        return Math.clamp(Math.round((maxDamage - filter.getDamageValue()) * 100f / maxDamage), 0, 100);
    }

    static void append(ITooltip tooltip, int durability) {
        if (durability == NO_FILTER) {
            tooltip.addLine(Component.translatable("text.vampirism_integrations.no_filter").withStyle(ChatFormatting.RED));
        } else {
            tooltip.addLine()
                    .with(new ItemComponent(ModItems.FABRIC_FILTER.get()))
                    .with(Component.literal(durability + "%"));
        }
    }
}
