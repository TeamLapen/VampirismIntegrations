package de.teamlapen.vampirism_integrations.wthit.provider;

import de.teamlapen.vampirism.api.util.VIdentifier;
import de.teamlapen.vampirism_integrations.wthit.WthitCommonPlugin;
import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IData;
import mcp.mobius.waila.api.IDataProvider;
import mcp.mobius.waila.api.IDataWriter;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.IServerAccessor;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.ITooltipLine;
import mcp.mobius.waila.api.component.ItemComponent;
import mcp.mobius.waila.api.component.SpacingComponent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringUtil;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;

/**
 * Provides fuel and brewing time of alchemy and potion tables
 */
public enum BrewingProvider implements IDataProvider<BaseContainerBlockEntity> {
    ALCHEMY_TABLE(WthitCommonPlugin.ALCHEMY_TABLE),
    POTION_TABLE(WthitCommonPlugin.POTION_TABLE);

    public static final IData.Type<Data> DATA = IData.createType(VIdentifier.mod("brewing"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Data> DATA_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, Data::fuel,
            ByteBufCodecs.VAR_INT, Data::time,
            Data::new
    );

    private final Identifier config;

    BrewingProvider(Identifier config) {
        this.config = config;
    }

    public record Data(int fuel, int time) implements IData {
        @Override
        public Type<? extends IData> type() {
            return DATA;
        }
    }

    @Override
    public void appendData(IDataWriter data, IServerAccessor<BaseContainerBlockEntity> accessor, IPluginConfig config) {
        BaseContainerBlockEntity table = accessor.getTarget();
        if (config.getBoolean(this.config) && !table.isEmpty()) {
            CompoundTag saved = table.saveWithoutMetadata(accessor.getLevel().registryAccess());
            data.addImmediate(new Data(saved.getIntOr("Fuel", 0), saved.getIntOr("BrewTime", 0)));
        }
    }

    public enum Client implements IBlockComponentProvider {
        ALCHEMY_TABLE(WthitCommonPlugin.ALCHEMY_TABLE),
        POTION_TABLE(WthitCommonPlugin.POTION_TABLE);

        private final Identifier config;

        Client(Identifier config) {
            this.config = config;
        }

        @Override
        public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
            Data data = accessor.getData().get(DATA);
            if (data == null || !config.getBoolean(this.config)) {
                return;
            }
            ITooltipLine line = tooltip.addLine()
                    .with(new ItemComponent(Items.BLAZE_POWDER))
                    .with(Component.literal(String.valueOf(data.fuel())));
            if (data.time() > 0) {
                line.with(new SpacingComponent(5, 0))
                        .with(new ItemComponent(Items.CLOCK))
                        .with(Component.literal(StringUtil.formatTickDuration(data.time(), 20)));
            }
        }
    }
}
