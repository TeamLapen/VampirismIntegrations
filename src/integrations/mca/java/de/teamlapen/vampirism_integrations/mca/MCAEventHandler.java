package de.teamlapen.vampirism_integrations.mca;

import de.teamlapen.faction.api.event.FactionVillageEvent;
import de.teamlapen.faction.api.factions.IFaction;
import de.teamlapen.faction.api.factions.IFactionEntity;
import de.teamlapen.vampirism.api.world.entity.convertible.IConvertedCreature;
import de.teamlapen.vampirism.common.core.ModFactions;
import de.teamlapen.vampirism.common.util.UtilLib;
import de.teamlapen.vampirism.common.world.entity.ExtendedCreature;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.conczin.mca.entity.ai.relationship.Gender;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;

public class MCAEventHandler {

    /**
     * Vampirism replaces villagers with its own aggressive villager, which would lose the MCA identity. So we handle MCA villagers ourselves.
     * High priority, because Vampirism converts the villagers in a listener of the same event.
     *
     * @see de.teamlapen.vampirism.common.world.VillageEventHandler#onMakeAggressive(FactionVillageEvent.MakeAggressive)
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onMakeAggressive(FactionVillageEvent.MakeAggressive event) {
        if (!(event.getVillager() instanceof VillagerEntityMCA villager)) {
            return;
        }
        event.setCanceled(true);
        if (villager instanceof IFactionEntity) {
            return;
        }
        if (villager.getAge() >= 0
                && IFaction.is(event.getCapturingFaction(), ModFactions.VAMPIRE)
                && (IFaction.is(event.getControllingFaction(), ModFactions.HUNTER) || IFaction.isNeutral(event.getControllingFaction()))
                && villager.getRandom().nextInt(3) == 0) {
            AggressiveVillagerEntityMCA angry = AggressiveVillagerEntityMCA.makeAngry(villager);
            if (angry != null) {
                UtilLib.replaceEntity(villager, angry);
            }
        }
    }

    /**
     * Spawns MCA villagers in faction villages and cures vampire MCA villagers when the village is taken over.
     * Low priority, so Vampirism has already decided whether a vampire or a normal villager is spawned.
     *
     * @see de.teamlapen.vampirism.common.world.VillageEventHandler#onSpawnVillager(FactionVillageEvent.SpawnNewVillager)
     */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onSpawnNewVillager(FactionVillageEvent.SpawnNewVillager event) {
        Level level = event.getLevel();
        if (level == null) {
            return;
        }
        boolean hunter = IFaction.is(event.getFaction(), ModFactions.HUNTER);
        if (event.isReplace()) {
            // Only vampire MCA villagers are replaced. Other replaced entities are not MCA villagers, so they don't have any MCA data
            if (event.getEntityToReplace().orElse(null) instanceof ConvertedVillagerEntityMCA converted && !IFaction.is(event.getFaction(), ModFactions.VAMPIRE)) {
                VillagerEntityMCA cured = converted.createCuredEntity(converted);
                if (hunter) {
                    ExtendedCreature.getSafe(cured).ifPresent(x -> x.setPoisonousBlood(ExtendedCreature.POISONOUS_BLOOD_DOSE_DURATION));
                }
                event.setNewVillager(cured);
            }
            return;
        }

        Villager current = event.getOrCreateNewVillager();
        if (current == null || current instanceof VillagerEntityMCA) {
            return;
        }
        Gender gender = level.getRandom().nextBoolean() ? Gender.MALE : Gender.FEMALE;
        EntityType<? extends VillagerEntityMCA> type = current instanceof IConvertedCreature<?> ? MCARegistration.convertedType(gender) : gender.getVillagerType();
        VillagerEntityMCA villager = type.create(level, EntitySpawnReason.EVENT);
        if (villager != null) {
            if (hunter) {
                ExtendedCreature.getSafe(villager).ifPresent(x -> x.setPoisonousBlood(ExtendedCreature.POISONOUS_BLOOD_DOSE_DURATION));
            }
            event.setNewVillager(villager);
        }
    }
}
