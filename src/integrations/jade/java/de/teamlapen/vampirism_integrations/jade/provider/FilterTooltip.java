package de.teamlapen.vampirism_integrations.jade.provider;

import de.teamlapen.vampirism.common.core.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.ITooltip;
import snownee.jade.api.theme.IThemeHelper;
import snownee.jade.api.ui.JadeUI;

/// Shared server/client handling of the fabric filter used by the blood grinder and blood sieve
final class FilterTooltip {

    private static final String KEY_DAMAGE = "filterDamage";
    private static final String KEY_MAX_DAMAGE = "filterMaxDamage";

    private FilterTooltip() {
    }

    static void write(CompoundTag tag, ItemStack filter) {
        if (!filter.isEmpty() && filter.isDamageableItem() && !filter.isBroken()) {
            tag.putInt(KEY_DAMAGE, filter.getDamageValue());
            tag.putInt(KEY_MAX_DAMAGE, filter.getMaxDamage());
        }
    }

    static void append(ITooltip tooltip, CompoundTag tag) {
        int maxDamage = tag.getIntOr(KEY_MAX_DAMAGE, 0);
        if (maxDamage > 0) {
            int remaining = maxDamage - tag.getIntOr(KEY_DAMAGE, 0);
            int percent = Math.clamp(Math.round(remaining * 100f / maxDamage), 0, 100);
            tooltip.add(JadeUI.smallItem(new ItemStack(ModItems.FABRIC_FILTER.get())));
            tooltip.append(IThemeHelper.get().info(percent + "%"));
        } else {
            tooltip.add(IThemeHelper.get().warning(Component.translatable("text.vampirism_integrations.no_filter")));
        }
    }
}
