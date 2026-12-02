package de.teamlapen.vampirism_integrations.jade.provider;

import de.teamlapen.vampirism.common.world.blocks.WeaponTableBlock;
import de.teamlapen.vampirism_integrations.jade.JadePlugin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.impl.ui.ItemStackElement;
import snownee.jade.impl.ui.SpacerElement;

public enum WeaponTableProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip iTooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
        BlockState blockState = blockAccessor.getBlockState();
        int value = blockState.getValue(WeaponTableBlock.LAVA);
        if (value > 0) {
            iTooltip.add(ItemStackElement.of(Items.LAVA_BUCKET.getDefaultInstance(), 0.5f));
        } else {
            iTooltip.add(ItemStackElement.of(Items.BUCKET.getDefaultInstance(), 0.5f));
        }
        iTooltip.append(new SpacerElement(5, 0));
        iTooltip.append(Component.literal("%s/%s".formatted(value, WeaponTableBlock.MAX_LAVA)));
    }

    @Override
    public Identifier getUid() {
        return JadePlugin.WEAPON_TABLE;
    }
}
