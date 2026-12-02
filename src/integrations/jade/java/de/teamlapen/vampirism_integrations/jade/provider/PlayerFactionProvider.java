package de.teamlapen.vampirism_integrations.jade.provider;

import de.teamlapen.faction.api.FactionRegistries;
import de.teamlapen.faction.api.factions.IFaction;
import de.teamlapen.faction.api.world.entities.player.IFactionPlayer;
import de.teamlapen.faction.common.factions.FactionPlayerHandler;
import de.teamlapen.vampirism.api.world.entity.player.hunter.IMarshallPlayer;
import de.teamlapen.vampirism.api.world.entity.player.vampire.IDraculaPlayer;
import de.teamlapen.vampirism.common.util.Helper;
import de.teamlapen.vampirism_integrations.jade.JadePlugin;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum PlayerFactionProvider implements IServerDataProvider<EntityAccessor> {
    INSTANCE;

    private static final String KEY_FACTION = "faction";
    private static final String KEY_LORD_LEVEL = "lordLevel";
    private static final String KEY_LEVEL_DISPLAY = "levelDisplay";
    private static final String KEY_SPECIAL_TITLE = "specialTitle";

    @Override
    public Identifier getUid() {
        return JadePlugin.PLAYER_FACTION;
    }

    @Override
    public void appendServerData(CompoundTag compoundTag, EntityAccessor entityAccessor) {
        if (!(entityAccessor.getEntity() instanceof Player target)) {
            return;
        }
        // the faction the looking player sees, which differs from the actual faction if the target is disguised
        Holder<? extends IFaction<?>> viewed = Helper.viewedFaction(target, entityAccessor.getPlayer());
        if (IFaction.isNeutral(viewed)) {
            return;
        }
        IFactionPlayer<?> factionPlayer = FactionPlayerHandler.getCurrentFactionPlayer(target).orElse(null);
        if (factionPlayer == null) {
            return;
        }
        viewed.unwrapKey().ifPresent(key -> {
            CompoundTag tag = new CompoundTag();
            tag.putString(KEY_FACTION, key.identifier().toString());
            // only reveal level and titles if the target is shown as their actual faction
            if (IFaction.is(viewed, factionPlayer.getFaction())) {
                HolderLookup.Provider registries = entityAccessor.getLevel().registryAccess();
                // Dracula / Marshall title, otherwise lord title, otherwise "Level x"
                Component levelDisplay = factionPlayer.getLevelDisplay();
                if (levelDisplay != null) {
                    ComponentSerialization.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), levelDisplay).result().ifPresent(t -> tag.put(KEY_LEVEL_DISPLAY, t));
                }
                tag.putBoolean(KEY_SPECIAL_TITLE, IDraculaPlayer.getPresentDracula(target).isPresent() || IMarshallPlayer.getPresent(target).isPresent());
                factionPlayer.getPlayerLord().ifPresent(lord -> tag.putInt(KEY_LORD_LEVEL, lord.getLordLevel()));
            }
            compoundTag.put("playerFaction", tag);
        });
    }

    public enum Client implements IEntityComponentProvider {
        INSTANCE;

        @Override
        public void appendTooltip(ITooltip iTooltip, EntityAccessor entityAccessor, IPluginConfig iPluginConfig) {
            entityAccessor.getServerData().getCompound("playerFaction").ifPresent(tag -> {
                IFaction<?> faction = tag.getString(KEY_FACTION).map(Identifier::tryParse).flatMap(id -> FactionRegistries.FACTION.get().getOptional(id)).orElse(null);
                if (faction == null) {
                    return;
                }
                MutableComponent component = faction.getName().copy();
                Component levelDisplay = levelDisplay(tag, entityAccessor.getLevel().registryAccess());
                int lordLevel = tag.getIntOr(KEY_LORD_LEVEL, 0);
                boolean specialTitle = tag.getBooleanOr(KEY_SPECIAL_TITLE, false);
                if (!specialTitle && lordLevel > 0 && iPluginConfig.get(JadePlugin.PLAYER_FACTION_LORD_LEVEL_NUMBER)) {
                    component.append(": ").append(Component.translatable("task_reward.factionapi.lord_level", lordLevel));
                } else if (levelDisplay != null) {
                    component.append(": ").append(levelDisplay);
                }
                iTooltip.add(component.withStyle(style -> style.withColor(faction.getChatColor())));
            });
        }

        private static @Nullable Component levelDisplay(CompoundTag tag, HolderLookup.Provider registries) {
            Tag t = tag.get(KEY_LEVEL_DISPLAY);
            return t == null ? null : ComponentSerialization.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), t).result().orElse(null);
        }

        @Override
        public Identifier getUid() {
            return JadePlugin.PLAYER_FACTION;
        }
    }
}
