package de.teamlapen.vampirism_integrations.mca;

import com.mojang.serialization.MapCodec;
import de.teamlapen.vampirism.api.world.entity.convertible.Converter;
import de.teamlapen.vampirism.api.world.entity.convertible.IConvertedCreature;
import de.teamlapen.vampirism.api.world.entity.convertible.IConvertingHandler;
import de.teamlapen.vampirism.common.core.ModAttachments;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import org.jspecify.annotations.Nullable;

/**
 * Converts MCA villagers into {@link ConvertedVillagerEntityMCA}. The registration is done via the data map {@code data/vampirism/data_maps/entity_type/entity_converter.json} in the integration pack
 */
public class MCAConvertingHandler implements IConvertingHandler<VillagerEntityMCA> {

    @Override
    public @Nullable IConvertedCreature<VillagerEntityMCA> createFrom(VillagerEntityMCA entity) {
        ConvertedVillagerEntityMCA converted = MCARegistration.convertedType(entity.getGenetics().getGender()).create(entity.level(), EntitySpawnReason.CONVERSION);
        if (converted == null) {
            return null;
        }
        if (entity.isSleeping()) {
            entity.stopSleeping();
        }
        // Copies all MCA data (name, genetics, relationships, ...) and the UUID, which MCA uses to track family and relationships. The old entity is removed before the new one is added.
        converted.restoreFrom(entity);
        // Don't keep the blood data of the human villager
        converted.removeData(ModAttachments.EXTENDED_CREATURE);
        converted.yBodyRot = entity.yBodyRot;
        converted.yHeadRot = entity.yHeadRot;
        converted.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 2));
        return converted;
    }

    public static class MCAConverter implements Converter {
        private static final MCAConverter INSTANCE = new MCAConverter();

        public static final MapCodec<MCAConverter> CODEC = MapCodec.unit(INSTANCE);

        @Override
        public IConvertingHandler<?> createHandler() {
            return new MCAConvertingHandler();
        }

        @Override
        public MapCodec<? extends Converter> codec() {
            return MCARegistration.MCA_CONVERTER.get();
        }
    }
}
