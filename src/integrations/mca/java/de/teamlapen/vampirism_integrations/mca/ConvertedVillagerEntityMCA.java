package de.teamlapen.vampirism_integrations.mca;

import de.teamlapen.faction.api.world.entities.ICaptureStrengthProvider;
import de.teamlapen.library.api.world.EnumStrength;
import de.teamlapen.vampirism.api.event.BloodDrinkEvent;
import de.teamlapen.vampirism.api.world.entity.player.vampire.IBloodStats;
import de.teamlapen.vampirism.api.world.entity.player.vampire.IDrinkBloodContext;
import de.teamlapen.vampirism.common.core.*;
import de.teamlapen.vampirism.common.events.VampirismEventFactory;
import de.teamlapen.vampirism.common.util.Helper;
import de.teamlapen.vampirism.common.util.UtilLib;
import de.teamlapen.vampirism.common.world.entity.converted.CurableConvertedCreature;
import de.teamlapen.vampirism.common.world.entity.player.vampire.VampirePlayer;
import de.teamlapen.vampirism.common.world.entity.vampire.DrinkBloodContext;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.conczin.mca.entity.ai.brain.VillagerTasksMCA;
import net.conczin.mca.entity.ai.relationship.Gender;
import net.conczin.mca.registry.EntitiesMCA;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.ai.village.ReputationEventType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Vampire version of the MCA villager.
 *
 * @see de.teamlapen.vampirism.common.world.entity.converted.ConvertedVillagerEntity
 */
public class ConvertedVillagerEntityMCA extends VillagerEntityMCA implements CurableConvertedCreature<VillagerEntityMCA, ConvertedVillagerEntityMCA>, ICaptureStrengthProvider {

    private static final EntityDataAccessor<Boolean> CONVERTING = SynchedEntityData.defineId(ConvertedVillagerEntityMCA.class, EntityDataSerializers.BOOLEAN);

    /**
     * MCA's brain, but with {@link SensorType#VILLAGER_HOSTILES} replaced by {@link ModAi#VAMPIRE_VILLAGER_HOSTILES}
     */
    @SuppressWarnings("deprecation")
    private static final Brain.Provider<VillagerEntityMCA> BRAIN_PROVIDER;

    static {
        Brain.Provider<VillagerEntityMCA> mca = VillagerTasksMCA.createProfile();
        List<SensorType<? extends Sensor<? super VillagerEntityMCA>>> sensorTypes = new ArrayList<>(mca.sensorTypes);
        sensorTypes.remove(SensorType.VILLAGER_HOSTILES);
        sensorTypes.add(ModAi.VAMPIRE_VILLAGER_HOSTILES.get());
        //noinspection deprecation
        BRAIN_PROVIDER = Brain.provider(VillagerTasksMCA.MEMORY_TYPES, sensorTypes, mca.activities);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return VillagerEntityMCA.createAttributes().add(ModAttributes.SUNDAMAGE); //No damage for now, because there is no avoid sun AI
    }

    private final Data<VillagerEntityMCA> convertedData = new Data<>();
    private int bloodTimer = 0;

    @SuppressWarnings({"unchecked", "rawtypes"})
    public ConvertedVillagerEntityMCA(EntityType<ConvertedVillagerEntityMCA> type, Level level, Gender gender) {
        super((EntityType) type, level, gender);
    }

    @Override
    public Data<VillagerEntityMCA> data() {
        return this.convertedData;
    }

    @Override
    public EntityType<VillagerEntityMCA> getCuredEntityType() {
        return getGenetics().getGender() == Gender.FEMALE ? EntitiesMCA.FEMALE_VILLAGER : EntitiesMCA.MALE_VILLAGER;
    }

    @Override
    public float getCaptureStrength() {
        return 0.5f;
    }

    @Override
    public VillagerEntityMCA asEntity() {
        return this;
    }

    /**
     * {@link VillagerEntityMCA#addAdditionalSaveData(ValueOutput)} is final, so we have to save our data here
     */
    @Override
    public void saveWithoutId(ValueOutput output) {
        super.saveWithoutId(output);
        this.addAdditionalSaveDataC(output);
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.readAdditionalSaveDataC(input);
    }

    @Override
    public void aiStep() {
        aiStepCommonC();
        if (this.level() instanceof ServerLevel serverLevel) {
            aiStepC(serverLevel);
        }
        ++this.bloodTimer;
        super.aiStep();
    }

    @Override
    public boolean doesResistGarlic(EnumStrength strength) {
        return false;
    }

    /**
     * Keeps the UUID, which MCA uses to track family and relationships. The converted entity is removed before the cured one is added.
     */
    @Override
    public VillagerEntityMCA createCuredEntity(PathfinderMob entity) {
        VillagerEntityMCA villager = Objects.requireNonNull(getCuredEntityType().create(entity.level(), EntitySpawnReason.CONVERSION));
        villager.restoreFrom(entity);
        villager.yBodyRot = entity.yBodyRot;
        villager.yHeadRot = entity.yHeadRot;
        return villager;
    }

    @Override
    public VillagerEntityMCA cureEntity(ServerLevel level, PathfinderMob entity) {
        VillagerEntityMCA villager = CurableConvertedCreature.super.cureEntity(level, entity);
        if (this.data().conversationStarter != null) {
            Player player = level.getPlayerByUUID(this.data().conversationStarter);
            if (player instanceof ServerPlayer serverPlayer) {
                ModAdvancements.TRIGGER_CURED_VAMPIRE_VILLAGER.get().trigger(serverPlayer, this, villager);
                level.onReputationEvent(ReputationEventType.ZOMBIE_VILLAGER_CURED, player, villager);
            }
        }
        return villager;
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity entity) {
        if (this.wantsBlood() && entity instanceof Player player && !Helper.isHunter(player) && !UtilLib.canReallySee(player, this, true)) {
            int amt = VampirePlayer.get(player).onBite(this);
            drinkBlood(amt, IBloodStats.MEDIUM_SATURATION, new DrinkBloodContext(player));
            return true;
        }
        return super.doHurtTarget(level, entity);
    }

    @Override
    public EntityDataAccessor<Boolean> getConvertingDataParam() {
        return CONVERTING;
    }

    @Override
    public void drinkBlood(int amt, float saturationMod, boolean useRemaining, IDrinkBloodContext drinkContext) {
        BloodDrinkEvent.EntityDrinkBloodEvent event = VampirismEventFactory.fireVampireDrinkBlood(this, amt, saturationMod, useRemaining, drinkContext);
        this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, event.getAmount() * 20));
        this.bloodTimer = -1200 - this.random.nextInt(1200);
    }

    @Override
    public void handleEntityEventSuper(byte id) {
        super.handleEntityEvent(id);
    }

    @Override
    public InteractionResult mobInteractSuper(Player player, InteractionHand hand) {
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean hurtSuper(ServerLevel level, DamageSource damageSource, float amount) {
        return super.hurtServer(level, damageSource, amount);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return this.hurtC(level, source, amount);
    }

    /**
     * MCA handles most interactions here (e.g. opening the interaction screen), before {@link #mobInteract(Player, InteractionHand)} is called
     */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.GOLDEN_APPLE) || stack.is(ModItems.GOLDEN_HEART.get())) {
            return interactWithCureItem(player, stack, this);
        }
        return super.interact(player, hand, location);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        return this.mobInteractC(player, hand);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (!this.handleSound(id, this)) {
            super.handleEntityEvent(id);
        }
    }

    private void registerMCABrainGoals(Brain<VillagerEntityMCA> brain) {
        VillagerTasksMCA.initializeTasks(this, brain);
        if (!this.isBaby()) {
            brain.setSchedule(ModVillage.CONVERTED_DEFAULT.get());
            brain.updateActivityFromSchedule(this.level().environmentAttributes(), this.level().getGameTime(), this.position());
        }
    }

    @Override
    public boolean wantsBlood() {
        return this.bloodTimer > 0;
    }

    @Override
    public boolean useBlood(int amt, boolean allowPartial) {
        this.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, amt * 20));
        this.bloodTimer = 0;
        return true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        this.registerConvertingData(builder);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override
    protected Brain<Villager> makeBrain(Brain.Packed packed) {
        Brain<VillagerEntityMCA> brain = BRAIN_PROVIDER.makeBrain(this, packed);
        this.registerMCABrainGoals(brain);
        return (Brain) brain;
    }

    @Override
    public void refreshBrain(ServerLevel level) {
        Brain<VillagerEntityMCA> old = this.getMCABrain();
        old.stopAll(level, this);
        this.brain = BRAIN_PROVIDER.makeBrain(this, old.pack());
        this.registerMCABrainGoals(this.getMCABrain());
    }

    @Override
    protected void updateTrades(ServerLevel level) {
        super.updateTrades(level);
        if (!this.getOffers().isEmpty() && this.getRandom().nextInt(3) == 0) {
            this.addOffersFromTradeSet(level, this.getOffers(), ModTrades.VAMPIRE_VILLAGER);
        }
    }

    @Override
    public void die(DamageSource cause) {
        super.die(cause);
        this.dieC(cause);
    }

    @Override
    protected void tickDeath() {
        super.tickDeath();
        this.tickDeathC();
    }
}
