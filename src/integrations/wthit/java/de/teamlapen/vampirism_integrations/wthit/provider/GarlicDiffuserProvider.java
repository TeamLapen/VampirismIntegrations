package de.teamlapen.vampirism_integrations.wthit.provider;

import de.teamlapen.library.api.world.EnumStrength;
import de.teamlapen.vampirism.api.util.VIdentifier;
import de.teamlapen.vampirism.common.core.ModDataMaps;
import de.teamlapen.vampirism.common.world.blockentity.diffuser.GarlicDiffuserBlockEntity;
import de.teamlapen.vampirism_integrations.wthit.WthitCommonPlugin;
import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IData;
import mcp.mobius.waila.api.IDataProvider;
import mcp.mobius.waila.api.IDataWriter;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.IServerAccessor;
import mcp.mobius.waila.api.ITooltip;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

/**
 * Provides strength, range and fuel of garlic diffusers
 */
public enum GarlicDiffuserProvider implements IDataProvider<GarlicDiffuserBlockEntity> {
    INSTANCE;

    public static final IData.Type<Data> DATA = IData.createType(VIdentifier.mod("garlic_diffuser"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Data> DATA_CODEC = StreamCodec.composite(
            NeoForgeStreamCodecs.enumCodec(EnumStrength.class), Data::strength,
            ByteBufCodecs.VAR_INT, Data::radius,
            DiffuserFuel.STREAM_CODEC, Data::fuel,
            Data::new
    );

    public record Data(EnumStrength strength, int radius, DiffuserFuel fuel) implements IData {
        @Override
        public Type<? extends IData> type() {
            return DATA;
        }
    }

    @Override
    public void appendData(IDataWriter data, IServerAccessor<GarlicDiffuserBlockEntity> accessor, IPluginConfig config) {
        if (!config.getBoolean(WthitCommonPlugin.GARLIC_DIFFUSER)) {
            return;
        }
        GarlicDiffuserBlockEntity diffuser = accessor.getTarget();
        CompoundTag saved = diffuser.saveWithoutMetadata(accessor.getLevel().registryAccess());
        EnumStrength strength = saved.read("garlicStrength", EnumStrength.CODEC).orElse(EnumStrength.NONE);
        int radius = saved.getIntOr("garlicRadius", 0);
        data.addImmediate(new Data(strength, radius, DiffuserFuel.of(diffuser, saved, ModDataMaps.GARLIC_DIFFUSER_FUEL_MAP)));
    }

    public enum Client implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
            Data data = accessor.getData().get(DATA);
            if (data == null || !config.getBoolean(WthitCommonPlugin.GARLIC_DIFFUSER)) {
                return;
            }
            if (data.strength() != EnumStrength.NONE) {
                tooltip.addLine(Component.translatable("text.vampirism_integrations.garlic_strength", Component.translatable("text.vampirism_integrations.strength." + data.strength().getSerializedName())));
            }
            if (data.radius() > 0) {
                tooltip.addLine(Component.translatable("text.vampirism_integrations.garlic_radius", data.radius()));
            }
            data.fuel().append(tooltip, 0xFFD0D0FF);
        }
    }
}
