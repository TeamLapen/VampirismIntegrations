package de.teamlapen.vampirism_integrations.mca;

import com.mojang.serialization.MapCodec;
import de.teamlapen.vampirism.api.VampirismRegistries;
import de.teamlapen.vampirism.api.world.entity.convertible.Converter;
import de.teamlapen.vampirism_integrations.util.REFERENCE;
import net.conczin.mca.entity.ai.relationship.Gender;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MCARegistration {

    public static final DeferredRegister.Entities ENTITY_TYPES = DeferredRegister.createEntities(REFERENCE.MODID);
    public static final DeferredRegister<MapCodec<? extends Converter>> CONVERTERS = DeferredRegister.create(VampirismRegistries.Keys.ENTITY_CONVERTER, REFERENCE.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<ConvertedVillagerEntityMCA>> MALE_CONVERTED_VILLAGER = ENTITY_TYPES.registerEntityType("male_villager_mca_converted", (type, level) -> new ConvertedVillagerEntityMCA(type, level, Gender.MALE), MobCategory.CREATURE, b -> b.sized(0.6f, 2f).clientTrackingRange(80).setUpdateInterval(1).setShouldReceiveVelocityUpdates(true));
    public static final DeferredHolder<EntityType<?>, EntityType<ConvertedVillagerEntityMCA>> FEMALE_CONVERTED_VILLAGER = ENTITY_TYPES.registerEntityType("female_villager_mca_converted", (type, level) -> new ConvertedVillagerEntityMCA(type, level, Gender.FEMALE), MobCategory.CREATURE, b -> b.sized(0.6f, 2f).clientTrackingRange(80).setUpdateInterval(1).setShouldReceiveVelocityUpdates(true));
    public static final DeferredHolder<EntityType<?>, EntityType<AggressiveVillagerEntityMCA>> MALE_AGGRESSIVE_VILLAGER = ENTITY_TYPES.registerEntityType("male_villager_mca_angry", (type, level) -> new AggressiveVillagerEntityMCA(type, level, Gender.MALE), MobCategory.CREATURE, b -> b.sized(0.6f, 2f).clientTrackingRange(80).setUpdateInterval(1).setShouldReceiveVelocityUpdates(true).noSummon());
    public static final DeferredHolder<EntityType<?>, EntityType<AggressiveVillagerEntityMCA>> FEMALE_AGGRESSIVE_VILLAGER = ENTITY_TYPES.registerEntityType("female_villager_mca_angry", (type, level) -> new AggressiveVillagerEntityMCA(type, level, Gender.FEMALE), MobCategory.CREATURE, b -> b.sized(0.6f, 2f).clientTrackingRange(80).setUpdateInterval(1).setShouldReceiveVelocityUpdates(true).noSummon());

    /**
     * Referenced by the {@code vampirism:entity_converter} data map of the MCA villagers
     */
    public static final DeferredHolder<MapCodec<? extends Converter>, MapCodec<MCAConvertingHandler.MCAConverter>> MCA_CONVERTER = CONVERTERS.register("mca", () -> MCAConvertingHandler.MCAConverter.CODEC);

    static void register(IEventBus modBus) {
        ENTITY_TYPES.register(modBus);
        CONVERTERS.register(modBus);
        modBus.addListener(MCARegistration::onRegisterEntityTypeAttributes);
    }

    public static EntityType<ConvertedVillagerEntityMCA> convertedType(Gender gender) {
        return gender == Gender.FEMALE ? FEMALE_CONVERTED_VILLAGER.get() : MALE_CONVERTED_VILLAGER.get();
    }

    public static EntityType<AggressiveVillagerEntityMCA> aggressiveType(Gender gender) {
        return gender == Gender.FEMALE ? FEMALE_AGGRESSIVE_VILLAGER.get() : MALE_AGGRESSIVE_VILLAGER.get();
    }

    private static void onRegisterEntityTypeAttributes(EntityAttributeCreationEvent event) {
        event.put(MALE_AGGRESSIVE_VILLAGER.get(), AggressiveVillagerEntityMCA.createAttributes().build());
        event.put(FEMALE_AGGRESSIVE_VILLAGER.get(), AggressiveVillagerEntityMCA.createAttributes().build());
        event.put(MALE_CONVERTED_VILLAGER.get(), ConvertedVillagerEntityMCA.createAttributes().build());
        event.put(FEMALE_CONVERTED_VILLAGER.get(), ConvertedVillagerEntityMCA.createAttributes().build());
    }
}
