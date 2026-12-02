package de.teamlapen.vampirism_integrations.jade.provider;

import de.teamlapen.vampirism.api.world.items.IBloodChargeable;
import de.teamlapen.vampirism.common.world.blockentity.PedestalBlockEntity;
import de.teamlapen.vampirism_integrations.jade.JadePlugin;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.BoxStyle;
import snownee.jade.api.ui.JadeUI;
import snownee.jade.api.view.ProgressView;

public enum PedestalProvider implements IServerDataProvider<BlockAccessor> {
    INSTANCE;

    @Override
    public void appendServerData(CompoundTag compoundTag, BlockAccessor blockAccessor) {
        if (blockAccessor.getBlockEntity() instanceof PedestalBlockEntity pedestal) {
            ItemStack stackForRender = pedestal.getStackForRender();
            if (stackForRender.getItem() instanceof IBloodChargeable chargeable) {
                compoundTag.putFloat("charge", chargeable.getChargePercentage(stackForRender));
            }
        }
    }

    @Override
    public Identifier getUid() {
        return JadePlugin.PEDESTAL_CHARGING;
    }

    public enum Client implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendTooltip(ITooltip iTooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
            float charge = blockAccessor.getServerData().getFloatOr("charge", 0);
            if (charge > 0) {
                iTooltip.add(JadeUI.progress(new ProgressView(ProgressView.Part.of(Math.clamp(charge, 0f, 1f), 0xFF650618), null, JadeUI.progressStyle(), BoxStyle.nestedBox())));
            }
        }

        @Override
        public Identifier getUid() {
            return JadePlugin.PEDESTAL_CHARGING;
        }
    }
}
