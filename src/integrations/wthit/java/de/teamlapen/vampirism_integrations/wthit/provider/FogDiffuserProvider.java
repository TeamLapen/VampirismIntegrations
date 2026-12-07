package de.teamlapen.vampirism_integrations.wthit.provider;

import de.teamlapen.vampirism.api.util.VIdentifier;
import de.teamlapen.vampirism.common.core.ModDataMaps;
import de.teamlapen.vampirism.common.world.blockentity.diffuser.FogDiffuserBlockEntity;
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
import net.minecraft.network.codec.StreamCodec;

/**
 * Provides fuel of fog diffusers
 */
public enum FogDiffuserProvider implements IDataProvider<FogDiffuserBlockEntity> {
    INSTANCE;

    public static final IData.Type<Data> DATA = IData.createType(VIdentifier.mod("fog_diffuser"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Data> DATA_CODEC = StreamCodec.composite(
            DiffuserFuel.STREAM_CODEC, Data::fuel,
            Data::new
    );

    public record Data(DiffuserFuel fuel) implements IData {
        @Override
        public Type<? extends IData> type() {
            return DATA;
        }
    }

    @Override
    public void appendData(IDataWriter data, IServerAccessor<FogDiffuserBlockEntity> accessor, IPluginConfig config) {
        if (!config.getBoolean(WthitCommonPlugin.FOG_DIFFUSER)) {
            return;
        }
        FogDiffuserBlockEntity diffuser = accessor.getTarget();
        CompoundTag saved = diffuser.saveWithoutMetadata(accessor.getLevel().registryAccess());
        data.addImmediate(new Data(DiffuserFuel.of(diffuser, saved, ModDataMaps.FOG_DIFFUSER_FUEL_MAP)));
    }

    public enum Client implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
            Data data = accessor.getData().get(DATA);
            if (data == null || !config.getBoolean(WthitCommonPlugin.FOG_DIFFUSER)) {
                return;
            }
            data.fuel().append(tooltip, 0xFF8E7CC3);
        }
    }
}
