package de.teamlapen.vampirism_integrations.jade.provider;

import de.teamlapen.vampirism.common.world.blockentity.BloodSieveBlockEntity;
import de.teamlapen.vampirism_integrations.jade.JadePlugin;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum BloodSieveProvider implements IServerDataProvider<BlockAccessor> {
    INSTANCE;

    @Override
    public void appendServerData(CompoundTag compoundTag, BlockAccessor blockAccessor) {
        if (blockAccessor.getBlockEntity() instanceof BloodSieveBlockEntity sieve) {
            CompoundTag tag = new CompoundTag();
            FilterTooltip.write(tag, sieve.filterStack);
            compoundTag.put("bloodSieve", tag);
        }
    }

    @Override
    public Identifier getUid() {
        return JadePlugin.BLOOD_SIEVE;
    }

    public enum Client implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendTooltip(ITooltip iTooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
            blockAccessor.getServerData().getCompound("bloodSieve").ifPresent(tag -> FilterTooltip.append(iTooltip, tag));
        }

        @Override
        public Identifier getUid() {
            return JadePlugin.BLOOD_SIEVE;
        }
    }
}
