package de.teamlapen.vampirism_integrations.jade.provider;

import de.teamlapen.faction.api.FactionRegistries;
import de.teamlapen.faction.api.factions.IFaction;
import de.teamlapen.faction.common.world.blockentity.TotemBlockEntity;
import de.teamlapen.vampirism_integrations.jade.JadePlugin;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import java.util.Optional;

public enum TotemProvider implements IServerDataProvider<BlockAccessor> {
    INSTANCE;

    private static @Nullable IFaction<?> getFaction(CompoundTag tag, String key) {
        return tag.getString(key).map(Identifier::tryParse).flatMap(id -> FactionRegistries.FACTION.get().getOptional(id)).orElse(null);
    }

    private static MutableComponent factionName(IFaction<?> faction) {
        return faction.getNamePlural().plainCopy().withStyle(s -> s.withColor(faction.getChatColor()));
    }

    @Override
    public void appendServerData(CompoundTag tag, BlockAccessor blockAccessor) {
        if (blockAccessor.getBlockEntity() instanceof TotemBlockEntity totem) {
            CompoundTag compoundTag = new CompoundTag();
            id(totem.getControllingFaction()).ifPresent(id -> compoundTag.putString("controllingFaction", id.toString()));
            id(totem.getCapturingFaction()).ifPresent(id -> compoundTag.putString("capturingFaction", id.toString()));
            tag.put("totem", compoundTag);
        }
    }

    private static Optional<Identifier> id(@Nullable Holder<? extends IFaction<?>> faction) {
        return Optional.ofNullable(faction).flatMap(Holder::unwrapKey).map(key -> key.identifier());
    }

    @Override
    public Identifier getUid() {
        return JadePlugin.TOTEM;
    }

    public enum Client implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendTooltip(ITooltip iTooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
            blockAccessor.getServerData().getCompound("totem").ifPresent(tag -> {
                IFaction<?> controlling = getFaction(tag, "controllingFaction");
                IFaction<?> capturing = getFaction(tag, "capturingFaction");
                if (capturing != null) {
                    if (controlling != null) {
                        iTooltip.add(Component.translatable("text.vampirism_integrations.defending").append(": ").append(factionName(controlling)));
                    }
                    iTooltip.add(Component.translatable("text.vampirism_integrations.attacking").append(": ").append(factionName(capturing)));
                } else if (controlling != null) {
                    iTooltip.add(Component.translatable("text.vampirism_integrations.controlling").append(": ").append(factionName(controlling)));
                }
            });
        }

        @Override
        public Identifier getUid() {
            return JadePlugin.TOTEM;
        }
    }
}
