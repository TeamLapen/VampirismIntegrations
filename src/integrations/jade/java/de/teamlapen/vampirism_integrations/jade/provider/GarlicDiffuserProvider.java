package de.teamlapen.vampirism_integrations.jade.provider;

import de.teamlapen.library.api.world.EnumStrength;
import de.teamlapen.vampirism.common.core.ModDataMaps;
import de.teamlapen.vampirism.common.world.blockentity.diffuser.GarlicDiffuserBlockEntity;
import de.teamlapen.vampirism_integrations.jade.JadePlugin;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;

public enum GarlicDiffuserProvider implements IServerDataProvider<BlockAccessor> {
    INSTANCE;

    @Override
    public void appendServerData(CompoundTag tag, BlockAccessor blockAccessor) {
        if (blockAccessor.getBlockEntity() instanceof GarlicDiffuserBlockEntity diffuser) {
            CompoundTag compoundTag = new CompoundTag();
            CompoundTag saved = DiffuserTooltip.write(compoundTag, diffuser, blockAccessor.getLevel().registryAccess(), ModDataMaps.GARLIC_DIFFUSER_FUEL_MAP);
            saved.getString("garlicStrength").ifPresent(strength -> compoundTag.putString("strength", strength));
            compoundTag.putInt("radius", saved.getIntOr("garlicRadius", 0));
            tag.put("garlicDiffuser", compoundTag);
        }
    }

    @Override
    public Identifier getUid() {
        return JadePlugin.GARLIC_BEACON;
    }

    public enum Client implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendTooltip(ITooltip iTooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
            blockAccessor.getServerData().getCompound("garlicDiffuser").ifPresent(tag -> {
                tag.getString("strength").filter(s -> !EnumStrength.NONE.getSerializedName().equals(s)).ifPresent(strength ->
                        iTooltip.add(Component.translatable("text.vampirism_integrations.garlic_strength", IThemeHelper.get().info(Component.translatable("text.vampirism_integrations.strength." + strength)))));
                int radius = tag.getIntOr("radius", 0);
                if (radius > 0) {
                    iTooltip.add(Component.translatable("text.vampirism_integrations.garlic_radius", IThemeHelper.get().info(radius)));
                }
                DiffuserTooltip.append(iTooltip, tag, 0xFFD0D0FF);
            });
        }

        @Override
        public Identifier getUid() {
            return JadePlugin.GARLIC_BEACON;
        }
    }
}
