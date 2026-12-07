package de.teamlapen.vampirism_integrations.guardvillagers;

import de.teamlapen.faction.api.event.FactionVillageEvent;
import de.teamlapen.vampirism.misc.extension.INearestTargetGoal;
import de.teamlapen.vampirism.misc.mixin.accessor.NearestAttackableTargetGoalAccessor;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import tallestegg.guardvillagers.common.entities.Guard;

public class GuardEventHandler {

    /**
     * The guards defend the village, so villagers don't have to become aggressive.
     * High priority, because Vampirism converts the villagers in a listener of the same event.
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onMakeAggressive(FactionVillageEvent.MakeAggressive event) {
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Guard guard) {
            // With the "attack all mobs" option of Guard Villagers, guards attack all enemies including faction entities.
            // These are handled by our goal, which respects the faction of the village.
            for (WrappedGoal wrapped : guard.targetSelector.getAvailableGoals()) {
                if (wrapped.getGoal() instanceof NearestAttackableTargetGoal<?> goal && Mob.class.equals(((NearestAttackableTargetGoalAccessor<?>) goal).getTargetType())) {
                    ((INearestTargetGoal) goal).vampirism$ignoreFactionEntities();
                }
            }

            guard.targetSelector.addGoal(3, new GuardTargetNonVillageFactionGoal(guard));
        }
    }

    /**
     * After a village is captured, guards tend to continue attacking the (no longer) aggressors. Resetting the target goals helps a bit.
     */
    @SubscribeEvent
    public static void onVillageCaptured(FactionVillageEvent.VillagerCaptureFinish.Pre event) {
        if (event.getLevel() != null) {
            event.getLevel().getEntitiesOfClass(Guard.class, event.getVillageArea()).forEach(guard -> guard.targetSelector.getAvailableGoals().forEach(WrappedGoal::stop));
        }
    }
}
