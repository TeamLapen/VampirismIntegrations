package de.teamlapen.vampirism_integrations.wthit.provider;

import de.teamlapen.faction.api.FactionRegistries;
import de.teamlapen.faction.api.FactionsApi;
import de.teamlapen.faction.api.factions.IFaction;
import de.teamlapen.vampirism.api.util.VIdentifier;
import de.teamlapen.vampirism.common.util.Helper;
import de.teamlapen.vampirism_integrations.wthit.WthitCommonPlugin;
import mcp.mobius.waila.api.*;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

/**
 * Provides faction and level of players
 */
public enum PlayerFactionProvider implements IDataProvider<Player> {
    INSTANCE;

    public static final IData.Type<Data> DATA = IData.createType(VIdentifier.mod("faction"));
    @SuppressWarnings("unchecked")
    public static final StreamCodec<RegistryFriendlyByteBuf, Data> DATA_CODEC = StreamCodec.composite(
            ByteBufCodecs.holderRegistry(FactionRegistries.Keys.FACTION), data -> (Holder<IFaction<?>>) data.faction(),
            ComponentSerialization.TRUSTED_OPTIONAL_STREAM_CODEC, data -> Optional.ofNullable(data.display()),
            (faction, display) -> new Data(faction, display.orElse(null))
    );

    public record Data(Holder<? extends IFaction<?>> faction, @Nullable Component display) implements IData {
        @Override
        public Type<? extends IData> type() {
            return DATA;
        }
    }

    @Override
    public void appendData(IDataWriter data, IServerAccessor<Player> accessor, IPluginConfig config) {
        if (!config.getBoolean(WthitCommonPlugin.SHOW_PLAYER_INFO)) {
            return;
        }
        Player target = accessor.getTarget();

        Holder<? extends IFaction<?>> viewed = Helper.viewedFaction(target, accessor.getPlayer());
        if (IFaction.isNeutral(viewed)) {
            return;
        }

        // only reveal level and titles if the target is shown as their actual faction
        var handler = FactionsApi.factionPlayerHandler(target);
        Component display = IFaction.is(viewed, handler.getFaction()) ? handler.factionPlayer().getLevelDisplay() : null;

        data.addImmediate(new Data(viewed, display));
    }

    public enum Client implements IEntityComponentProvider {
        INSTANCE;

        @Override
        public void appendBody(ITooltip tooltip, IEntityAccessor accessor, IPluginConfig config) {
            if (!config.getBoolean(WthitCommonPlugin.SHOW_PLAYER_INFO)) {
                return;
            }

            Data data = accessor.getData().get(DATA);
            if (data != null) {
                MutableComponent component = data.faction().value().getName().copy();
                if (data.display() != null) {
                    component.append(": ").append(data.display());
                }

                tooltip.addLine(component.withStyle(x -> x.withColor(data.faction().value().getChatColor())));
            }
        }
    }
}
