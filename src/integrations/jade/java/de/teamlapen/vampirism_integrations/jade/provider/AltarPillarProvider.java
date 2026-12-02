package de.teamlapen.vampirism_integrations.jade.provider;

import de.teamlapen.vampirism.common.world.blocks.AltarPillarBlock;
import de.teamlapen.vampirism_integrations.jade.JadePlugin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.impl.ui.ItemStackElement;
import snownee.jade.impl.ui.SpacerElement;

public enum AltarPillarProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip iTooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
        BlockState blockState = blockAccessor.getBlockState();
        AltarPillarBlock.FillType value = blockState.getValue(AltarPillarBlock.PILLAR_TYPE);
        float meta = value.getValue();
        if (meta > 0) {
            iTooltip.add(ItemStackElement.of(value.fillerBlock.asItem().getDefaultInstance()));
            iTooltip.add(new SpacerElement(5,0));
            iTooltip.add(Component.translatable("text.vampirism_integrations.value", meta));
        }
    }

    @Override
    public Identifier getUid() {
        return JadePlugin.ALTAR_PILLAR;
    }
}
