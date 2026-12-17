package de.teamlapen.vampirism_integrations.mca;

import de.teamlapen.faction.api.factions.IFactionPredicate;
import de.teamlapen.faction.api.world.ICaptureAttributes;
import de.teamlapen.faction.common.world.entities.goals.DefendVillageGoal;
import de.teamlapen.vampirism.api.world.entity.IAggressiveVillager;
import de.teamlapen.vampirism.common.core.ModItems;
import de.teamlapen.vampirism.common.util.UtilLib;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.conczin.mca.entity.ai.relationship.Gender;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveThroughVillageGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

/**
 * MCA villager that is equipped with a pitchfork and defends its village against vampires.
 *
 * @see de.teamlapen.vampirism.common.world.entity.hunter.AggressiveVillagerEntity
 */
public class AggressiveVillagerEntityMCA extends VillagerEntityMCA implements IAggressiveVillager {

    /**
     * Creates an aggressive copy of the given villager. Keeps the UUID, which MCA uses to track family and relationships, so the old entity has to be removed before the new one is added.
     *
     * @param villager Is not modified or removed
     */
    public static @Nullable AggressiveVillagerEntityMCA makeAngry(VillagerEntityMCA villager) {
        if (villager.isInfected()) {
            return null;
        }
        AggressiveVillagerEntityMCA angry = MCARegistration.aggressiveType(villager.getGenetics().getGender()).create(villager.level(), EntitySpawnReason.EVENT);
        if (angry == null) {
            return null;
        }
        if (villager.isSleeping()) {
            villager.stopSleeping();
        }
        angry.restoreFrom(villager);
        angry.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.PITCHFORK.get()));
        return angry;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return VillagerEntityMCA.createAttributes();
    }

    private @Nullable ICaptureAttributes villageAttributes;

    @SuppressWarnings({"unchecked", "rawtypes"})
    public AggressiveVillagerEntityMCA(EntityType<AggressiveVillagerEntityMCA> type, Level level, Gender gender) {
        super((EntityType) type, level, gender);
    }

    @Override
    public VillagerEntityMCA asEntity() {
        return this;
    }

    @Override
    public void attackVillage(ICaptureAttributes villageAttributes) {
        this.villageAttributes = villageAttributes;
    }

    @Override
    public void defendVillage(ICaptureAttributes villageAttributes) {
        this.villageAttributes = villageAttributes;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData spawnData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData);
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.PITCHFORK.get()));
        return data;
    }

    @Override
    public @Nullable ICaptureAttributes getCaptureInfo() {
        return this.villageAttributes;
    }

    @Override
    public @Nullable AABB getTargetVillageArea() {
        return this.villageAttributes == null ? null : this.villageAttributes.getVillageArea();
    }

    @Override
    public boolean isAttackingVillage() {
        return false;
    }

    @Override
    public boolean isDefendingVillage() {
        return this.villageAttributes != null;
    }

    @Override
    public void stopVillageAttackDefense() {
        VillagerEntityMCA villager = this.getGenetics().getGender().binary().getVillagerType().create(this.level(), EntitySpawnReason.EVENT);
        if (villager == null) {
            return;
        }
        this.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        villager.restoreFrom(this);
        UtilLib.replaceEntity(this, villager);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(6, new MeleeAttackGoal(this, 0.6, false));
        this.goalSelector.addGoal(8, new MoveThroughVillageGoal(this, 0.55, false, 400, () -> true));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 5, true, false, IFactionPredicate.builder(getFaction()).onlyPlayer().notNeutral().build()));
        this.targetSelector.addGoal(3, new DefendVillageGoal<>(this));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, PathfinderMob.class, 5, true, false, IFactionPredicate.builder(getFaction()).onlyNonPlayers().notNeutral().build()) {

            @Override
            protected double getFollowDistance() {
                return super.getFollowDistance() / 2;
            }
        });
    }
}
