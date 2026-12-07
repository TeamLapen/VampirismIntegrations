package de.teamlapen.vampirism_integrations.wthit.provider;

import de.teamlapen.faction.api.FactionRegistries;
import de.teamlapen.faction.api.factions.IFaction;
import de.teamlapen.faction.common.world.blockentity.TotemBlockEntity;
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
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

/**
 * Provides the controlling and capturing faction of village totems
 */
public enum TotemProvider implements IDataProvider<TotemBlockEntity> {
    INSTANCE;

    public static final IData.Type<Data> DATA = IData.createType(VIdentifier.mod("totem"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Data> DATA_CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(ByteBufCodecs.holderRegistry(FactionRegistries.Keys.FACTION)), Data::controlling,
            ByteBufCodecs.optional(ByteBufCodecs.holderRegistry(FactionRegistries.Keys.FACTION)), Data::capturing,
            Data::new
    );

    public record Data(Optional<Holder<IFaction<?>>> controlling, Optional<Holder<IFaction<?>>> capturing) implements IData {
        @Override
        public Type<? extends IData> type() {
            return DATA;
        }
    }

    @Override
    public void appendData(IDataWriter data, IServerAccessor<TotemBlockEntity> accessor, IPluginConfig config) {
        if (!config.getBoolean(WthitCommonPlugin.TOTEM)) {
            return;
        }
        TotemBlockEntity totem = accessor.getTarget();
        data.addImmediate(new Data(optional(totem.getControllingFaction()), optional(totem.getCapturingFaction())));
    }

    @SuppressWarnings("unchecked")
    private static Optional<Holder<IFaction<?>>> optional(@Nullable Holder<? extends IFaction<?>> faction) {
        return Optional.ofNullable((Holder<IFaction<?>>) faction);
    }

    public enum Client implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
            Data data = accessor.getData().get(DATA);
            if (data == null || !config.getBoolean(WthitCommonPlugin.TOTEM)) {
                return;
            }
            if (data.capturing().isPresent()) {
                data.controlling().ifPresent(faction -> addLine(tooltip, "text.vampirism_integrations.defending", faction));
                addLine(tooltip, "text.vampirism_integrations.attacking", data.capturing().get());
            } else {
                data.controlling().ifPresent(faction -> addLine(tooltip, "text.vampirism_integrations.controlling", faction));
            }
        }

        private static void addLine(ITooltip tooltip, String key, Holder<IFaction<?>> holder) {
            IFaction<?> faction = holder.value();
            tooltip.addLine(Component.translatable(key).append(": ").append(faction.getNamePlural().plainCopy().withStyle(s -> s.withColor(faction.getChatColor()))));
        }
    }
}
