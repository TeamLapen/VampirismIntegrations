package de.teamlapen.vampirism_integrations.wthit.provider;

import de.teamlapen.vampirism.api.util.VIdentifier;
import de.teamlapen.vampirism.common.world.blockentity.BloodGrinderBlockEntity;
import de.teamlapen.vampirism.common.world.blocks.BloodGrinderBlock;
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
import mcp.mobius.waila.api.data.ItemData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Provides the filter durability and grinding progress of blood grinders
 */
public enum BloodGrinderProvider implements IDataProvider<BloodGrinderBlockEntity> {
    INSTANCE;

    public static final IData.Type<Data> DATA = IData.createType(VIdentifier.mod("blood_grinder"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Data> DATA_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, Data::filter,
            ByteBufCodecs.FLOAT, Data::progress,
            Data::new
    );

    public record Data(int filter, float progress) implements IData {
        @Override
        public Type<? extends IData> type() {
            return DATA;
        }
    }

    @Override
    public void appendData(IDataWriter data, IServerAccessor<BloodGrinderBlockEntity> accessor, IPluginConfig config) {
        if (!config.getBoolean(WthitCommonPlugin.BLOOD_GRINDER)) {
            return;
        }
        BloodGrinderBlockEntity grinder = accessor.getTarget();
        // the cooldown counts down from GRIND_DELAY while grinding and is negative while idle
        int cooldown = grinder.saveWithoutMetadata(accessor.getLevel().registryAccess()).getIntOr(BloodGrinderBlockEntity.KEY_GRIND_COOLDOWN_TIME, -1);
        float progress = cooldown >= 0 ? 1f - Math.clamp((float) cooldown / BloodGrinderBlockEntity.GRIND_DELAY, 0f, 1f) : -1f;
        data.addImmediate(new Data(FilterTooltip.durability(grinder.filterStack), progress));
        // the filter is already shown as a durability percentage
        data.blockAll(ItemData.TYPE);
    }

    public enum Client implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
            Data data = accessor.getData().get(DATA);
            if (data == null || !config.getBoolean(WthitCommonPlugin.BLOOD_GRINDER)) {
                return;
            }
            BlockState state = accessor.getBlockState();
            if (state.hasProperty(BloodGrinderBlock.ENABLED) && !state.getValue(BloodGrinderBlock.ENABLED)) {
                tooltip.addLine(Component.translatable("text.vampirism_integrations.disabled_by_redstone").withStyle(ChatFormatting.RED));
            }
            FilterTooltip.append(tooltip, data.filter());
            if (data.progress() >= 0 && state.hasProperty(BloodGrinderBlock.GRINDING) && state.getValue(BloodGrinderBlock.GRINDING)) {
                tooltip.addLine(new BarComponent(data.progress(), 0xFF8A0303));
            }
        }
    }
}
