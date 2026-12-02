package de.teamlapen.vampirism_integrations.jade.provider;

import de.teamlapen.vampirism.api.world.items.IBloodChargeable;
import de.teamlapen.vampirism.common.core.ModDataComponents;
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
import snownee.jade.api.ui.MessageType;
import snownee.jade.api.ui.ProgressStyle;
import snownee.jade.api.ui.ScreenDirection;
import snownee.jade.api.view.ProgressView;
import snownee.jade.impl.ui.ProgressElement;
import snownee.jade.impl.ui.SimpleProgressStyle;

public enum PedestalProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip iTooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
        float charge = blockAccessor.getServerData().getFloatOr("charge", 0);
        if (charge > 0) {
            iTooltip.add(new ProgressElement(new ProgressView(ProgressView.Part.of(charge, 0x650618), null, new SimpleProgressStyle(), BoxStyle.nestedBox())));
        }
    }

    @Override
    public void appendServerData(CompoundTag compoundTag, BlockAccessor blockAccessor) {
        if (blockAccessor.getBlockEntity() instanceof PedestalBlockEntity pedestal) {
            ItemStack stackForRender = pedestal.getStackForRender();
            if (stackForRender.getItem() instanceof IBloodChargeable chargeable) {
                var changed = stackForRender.get(ModDataComponents.BLOOD_CHARGED);
                compoundTag.putFloat("charge", changed != null ? changed.charged() : 0);
            }
        }
    }

    @Override
    public Identifier getUid() {
        return JadePlugin.PEDESTAL_CHARGING;
    }
}
