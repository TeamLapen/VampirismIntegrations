package de.teamlapen.vampirism_integrations.guardvillagers;

import de.teamlapen.faction.api.factions.IFaction;
import de.teamlapen.faction.api.factions.IFactionPredicate;
import de.teamlapen.faction.api.tags.FactionTags;
import de.teamlapen.faction.common.util.TotemHelper;
import de.teamlapen.faction.common.world.blockentity.TotemBlockEntity;
import de.teamlapen.vampirism.common.config.ModConfig;
import de.teamlapen.vampirism.common.core.ModFactions;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import org.jspecify.annotations.Nullable;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.Optional;

/**
 * Targets faction entities that are hostile to the faction of the village the guard is in.
 *
 * @see de.teamlapen.vampirism.common.world.entity.ai.goals.GolemTargetNonVillageFactionGoal
 */
public class GuardTargetNonVillageFactionGoal extends NearestAttackableTargetGoal<LivingEntity> {

    private final Guard guard;
    private @Nullable Holder<? extends IFaction<?>> faction;

    public GuardTargetNonVillageFactionGoal(Guard guard) {
        super(guard, LivingEntity.class, true);
        this.guard = guard;
        this.targetConditions.selector((_, _) -> false); // don't attack anybody until the faction is determined
    }

    @Override
    public boolean canContinueToUse() {
        if (guard.tickCount % 16 == 0 && updateFaction()) {
            return false;
        }
        return super.canContinueToUse();
    }

    @Override
    public boolean canUse() {
        return guard.tickCount >= 20 && super.canUse(); // some delay to allow nearby totems to load
    }

    @Override
    protected void findTarget() {
        updateFaction();
        super.findTarget();
    }

    /**
     * Determines the faction of the guard by checking for nearby totems and updates the target conditions accordingly
     *
     * @return whether the faction has changed
     */
    private boolean updateFaction() {
        Holder<? extends IFaction<?>> faction = ModFactions.HUNTER;
        if (ModConfig.balance().golemAttackNonVillageFaction.get()) {
            Optional<Holder<? extends IFaction<?>>> villageFaction = TotemHelper.getTotemNearPos((ServerLevel) guard.level(), guard.blockPosition(), true).map(TotemBlockEntity::getControllingFaction);
            if (villageFaction.isPresent()) {
                faction = villageFaction.get();
            }
        }

        if (this.faction != null && IFaction.is(faction, this.faction)) {
            return false;
        }
        this.faction = faction;
        // Never attack neutral entities. If the village is friendly towards them, only attack factions that are hostile towards them
        this.targetConditions.selector(IFactionPredicate.builder(faction).targetFaction(IFaction.is(faction, FactionTags.FRIENDLY_TOWARDS_NEUTRAL) ? FactionTags.HOSTILE_TOWARDS_NEUTRAL : FactionTags.NOT_NEUTRAL).build());
        return true;
    }
}
