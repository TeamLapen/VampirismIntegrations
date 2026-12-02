package de.teamlapen.vampirism_integrations.bop.data;

import biomesoplenty.api.block.BOPFluids;
import de.teamlapen.vampirism.api.datamaps.IFluidBloodConversion;
import de.teamlapen.vampirism.common.core.ModDataMaps;
import de.teamlapen.vampirism.common.datamaps.FluidBloodConversion;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.data.DataMapProvider;

import java.util.concurrent.CompletableFuture;

public class BiomeOPlentyDataMapProvider extends DataMapProvider {

    public BiomeOPlentyDataMapProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        gatherFluidBloodConversion(builder(ModDataMaps.FLUID_BLOOD_CONVERSION_MAP));
    }

    private void gatherFluidBloodConversion(Builder<IFluidBloodConversion, Fluid> builder) {
        builder.add(BuiltInRegistries.FLUID.wrapAsHolder(BOPFluids.BLOOD), new FluidBloodConversion(0.4f), false);
    }
}
