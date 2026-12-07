package de.teamlapen.vampirism_integrations.wthit.provider;

import de.teamlapen.vampirism.api.util.VIdentifier;
import de.teamlapen.vampirism.api.world.items.IBloodChargeable;
import de.teamlapen.vampirism.common.world.blockentity.PedestalBlockEntity;
import de.teamlapen.vampirism_integrations.wthit.WthitCommonPlugin;
import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IData;
import mcp.mobius.waila.api.IDataProvider;
import mcp.mobius.waila.api.IDataWriter;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.IServerAccessor;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.component.BarComponent;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/**
 * Provides the blood charge of the item on a pedestal
 */
public enum PedestalProvider implements IDataProvider<PedestalBlockEntity> {
    INSTANCE;

    public static final IData.Type<Data> DATA = IData.createType(VIdentifier.mod("pedestal"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Data> DATA_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, Data::charge,
            Data::new
    );

    public record Data(float charge) implements IData {
        @Override
        public Type<? extends IData> type() {
            return DATA;
        }
    }

    @Override
    public void appendData(IDataWriter data, IServerAccessor<PedestalBlockEntity> accessor, IPluginConfig config) {
        if (!config.getBoolean(WthitCommonPlugin.PEDESTAL_CHARGING)) {
            return;
        }
        ItemStack stack = accessor.getTarget().getStackForRender();
        if (stack.getItem() instanceof IBloodChargeable chargeable) {
            data.addImmediate(new Data(Math.clamp(chargeable.getChargePercentage(stack), 0f, 1f)));
        }
    }

    public enum Client implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
            Data data = accessor.getData().get(DATA);
            if (data == null || !config.getBoolean(WthitCommonPlugin.PEDESTAL_CHARGING)) {
                return;
            }
            if (data.charge() > 0) {
                tooltip.addLine(new BarComponent(data.charge(), 0xFF650618));
            }
        }
    }
}
