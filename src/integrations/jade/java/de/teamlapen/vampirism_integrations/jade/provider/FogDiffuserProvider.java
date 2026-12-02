package de.teamlapen.vampirism_integrations.jade.provider;

import de.teamlapen.vampirism.common.core.ModDataMaps;
import de.teamlapen.vampirism.common.world.blockentity.diffuser.FogDiffuserBlockEntity;
import de.teamlapen.vampirism_integrations.jade.JadePlugin;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum FogDiffuserProvider implements IServerDataProvider<BlockAccessor> {
    INSTANCE;

    @Override
    public void appendServerData(CompoundTag tag, BlockAccessor blockAccessor) {
        if (blockAccessor.getBlockEntity() instanceof FogDiffuserBlockEntity diffuser) {
            CompoundTag compoundTag = new CompoundTag();
            DiffuserTooltip.write(compoundTag, diffuser, blockAccessor.getLevel().registryAccess(), ModDataMaps.FOG_DIFFUSER_FUEL_MAP);
            tag.put("fogDiffuser", compoundTag);
        }
    }

    @Override
    public Identifier getUid() {
        return JadePlugin.FOG_DIFFUSER;
    }

    public enum Client implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendTooltip(ITooltip iTooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
            blockAccessor.getServerData().getCompound("fogDiffuser").ifPresent(tag -> DiffuserTooltip.append(iTooltip, tag, 0xFF8E7CC3));
        }

        @Override
        public Identifier getUid() {
            return JadePlugin.FOG_DIFFUSER;
        }
    }
}
