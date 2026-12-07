package de.teamlapen.vampirism_integrations.wthit.provider;

import de.teamlapen.vampirism.api.util.VIdentifier;
import de.teamlapen.vampirism.common.world.blockentity.BloodSieveBlockEntity;
import de.teamlapen.vampirism_integrations.wthit.WthitCommonPlugin;
import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IData;
import mcp.mobius.waila.api.IDataProvider;
import mcp.mobius.waila.api.IDataWriter;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.IServerAccessor;
import mcp.mobius.waila.api.ITooltip;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Provides the filter durability of blood sieves
 */
public enum BloodSieveProvider implements IDataProvider<BloodSieveBlockEntity> {
    INSTANCE;

    public static final IData.Type<Data> DATA = IData.createType(VIdentifier.mod("blood_sieve"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Data> DATA_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, Data::filter,
            Data::new
    );

    public record Data(int filter) implements IData {
        @Override
        public Type<? extends IData> type() {
            return DATA;
        }
    }

    @Override
    public void appendData(IDataWriter data, IServerAccessor<BloodSieveBlockEntity> accessor, IPluginConfig config) {
        if (!config.getBoolean(WthitCommonPlugin.BLOOD_SIEVE)) {
            return;
        }
        data.addImmediate(new Data(FilterTooltip.durability(accessor.getTarget().filterStack)));
    }

    public enum Client implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
            Data data = accessor.getData().get(DATA);
            if (data == null || !config.getBoolean(WthitCommonPlugin.BLOOD_SIEVE)) {
                return;
            }
            FilterTooltip.append(tooltip, data.filter());
        }
    }
}
