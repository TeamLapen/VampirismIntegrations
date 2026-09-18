package de.teamlapen.vampirism_integrations.util;

import de.teamlapen.faction.api.factions.IFaction;
import de.teamlapen.faction.api.factions.IFactionPredicate;
import de.teamlapen.faction.common.factions.FactionPredicates;
import de.teamlapen.faction.common.util.TotemHelper;
import de.teamlapen.vampirism.common.core.ModFactions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;


/** 
 * Entity target AI that targets vampires unless in a vampire village
 */
public class NearestVampireSmartTargetGoal extends NearestAttackableTargetGoal<PathfinderMob> {
    private boolean insideVampireVillage;

    public NearestVampireSmartTargetGoal(PathfinderMob creature, boolean checkSight, boolean onlyNearby) {
        super(creature, PathfinderMob.class, 10, checkSight, onlyNearby, IFactionPredicate.builder(ModFactions.VAMPIRE).targetFaction(ModFactions.HUNTER).build());
    }

    @Override
    public boolean canUse() {
        if (mob.tickCount % 32 == 0 && mob.level() instanceof ServerLevel serverLevel) {
            this.insideVampireVillage = TotemHelper.getTotemNearPos(serverLevel, mob.blockPosition(), true).map(totem -> IFaction.is(totem.getControllingFaction(), ModFactions.VAMPIRE)).orElse(false);
        }
        return !insideVampireVillage && super.canUse();
    }
}
