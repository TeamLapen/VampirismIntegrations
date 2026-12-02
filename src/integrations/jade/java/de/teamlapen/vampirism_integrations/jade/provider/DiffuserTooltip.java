package de.teamlapen.vampirism_integrations.jade.provider;

import de.teamlapen.faction.common.config.FactionConfig;
import de.teamlapen.vampirism.api.datamaps.IDiffuserFuel;
import de.teamlapen.vampirism.common.world.blockentity.diffuser.DiffuserBlockEntity;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import snownee.jade.api.ITooltip;
import snownee.jade.api.theme.IThemeHelper;
import snownee.jade.api.ui.BoxStyle;
import snownee.jade.api.ui.JadeUI;
import snownee.jade.api.view.ProgressView;

/// Shared server/client handling of the fuel and start-up state of garlic and fog diffusers
final class DiffuserTooltip {

    private static final String KEY_FUEL_TIME = "fuelTime";
    private static final String KEY_BOOT_PROGRESS = "bootProgress";

    private DiffuserTooltip() {
    }

    /// @return the saved data of the diffuser, so callers can read additional values from it
    static CompoundTag write(CompoundTag tag, DiffuserBlockEntity diffuser, HolderLookup.Provider registries, DataMapType<Item, ? extends IDiffuserFuel> fuelMap) {
        // the diffuser does not expose its timers, so they are read from the saved data
        CompoundTag saved = diffuser.saveWithoutMetadata(registries);
        int litTime = saved.getIntOr("litTime", 0);
        int bootTimer = saved.getIntOr("bootTimer", 0);
        int maxBootTime = Math.max(1, FactionConfig.server().diffuserBootTime.get() * 20);

        // remaining burn time of the current fuel plus everything left in the fuel slot
        ItemStack fuelStack = diffuser.getItem(DiffuserBlockEntity.SLOT_FUEL);
        IDiffuserFuel fuel = fuelStack.isEmpty() ? null : fuelStack.typeHolder().getData(fuelMap);
        long fuelTime = litTime + (fuel != null ? (long) fuel.burnDuration() * fuelStack.getCount() : 0);

        tag.putInt(KEY_FUEL_TIME, (int) Math.min(Integer.MAX_VALUE, fuelTime));
        tag.putFloat(KEY_BOOT_PROGRESS, litTime > 0 ? 1f - Math.clamp((float) bootTimer / maxBootTime, 0f, 1f) : 0f);
        return saved;
    }

    static void append(ITooltip tooltip, CompoundTag tag, int progressColor) {
        int fuelTime = tag.getIntOr(KEY_FUEL_TIME, 0);
        if (fuelTime <= 0) {
            tooltip.add(IThemeHelper.get().warning(Component.translatable("text.vampirism_integrations.no_fuel")));
            return;
        }
        tooltip.add(JadeUI.smallItem(new ItemStack(Items.CLOCK)));
        tooltip.append(IThemeHelper.get().seconds(fuelTime, 20));
        float bootProgress = tag.getFloatOr(KEY_BOOT_PROGRESS, 0);
        if (bootProgress < 1f) {
            tooltip.add(JadeUI.progress(new ProgressView(ProgressView.Part.of(Math.clamp(bootProgress, 0f, 1f), progressColor), Component.translatable("text.vampirism_integrations.diffuser.startup"), JadeUI.progressStyle(), BoxStyle.nestedBox())));
        }
    }
}
