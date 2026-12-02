package de.teamlapen.vampirism_integrations.jade.provider;

import de.teamlapen.vampirism.common.world.blockentity.AlchemyTableBlockEntity;
import de.teamlapen.vampirism_integrations.jade.JadePlugin;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;
import snownee.jade.api.ui.JadeUI;

public enum AlchemyTableProvider implements IServerDataProvider<BlockAccessor> {
    INSTANCE;

    @Override
    public void appendServerData(CompoundTag compoundTag, BlockAccessor blockAccessor) {
        if (blockAccessor.getBlockEntity() instanceof AlchemyTableBlockEntity table && !table.isEmpty()) {
            CompoundTag saved = table.saveWithoutMetadata(blockAccessor.getLevel().registryAccess());
            CompoundTag compound = new CompoundTag();
            compound.putInt("time", saved.getIntOr("BrewTime", 0));
            compound.putInt("fuel", saved.getIntOr("Fuel", 0));
            compoundTag.put("alchemyTable", compound);
        }
    }

    @Override
    public Identifier getUid() {
        return JadePlugin.ALCHEMY_TABLE;
    }

    public enum Client implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendTooltip(ITooltip iTooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
            blockAccessor.getServerData().getCompound("alchemyTable").ifPresent(tag -> {
                int fuel = tag.getIntOr("fuel", 0);
                int time = tag.getIntOr("time", 0);
                iTooltip.add(JadeUI.smallItem(new ItemStack(Items.BLAZE_POWDER)));
                iTooltip.append(IThemeHelper.get().info(fuel));
                if (time > 0) {
                    iTooltip.append(JadeUI.spacer(5, 0));
                    iTooltip.append(JadeUI.smallItem(new ItemStack(Items.CLOCK)));
                    iTooltip.append(IThemeHelper.get().seconds(time, 20));
                }
            });
        }

        @Override
        public Identifier getUid() {
            return JadePlugin.ALCHEMY_TABLE;
        }
    }
}
