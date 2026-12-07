package de.teamlapen.vampirism_integrations.evilcraft.data;

import de.teamlapen.vampirism.api.datamaps.IFluidBloodConversion;
import de.teamlapen.vampirism.api.datamaps.IItemBlood;
import de.teamlapen.vampirism.common.core.ModDataMaps;
import de.teamlapen.vampirism.common.datamaps.FluidBloodConversion;
import de.teamlapen.vampirism.common.datamaps.ItemBlood;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.data.DataMapProvider;
import org.cyclops.evilcraft.RegistryEntries;

import java.util.concurrent.CompletableFuture;

public class EvilCraftDataMapProvider extends DataMapProvider {

    public EvilCraftDataMapProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        gatherFluidBloodConversion(builder(ModDataMaps.FLUID_BLOOD_CONVERSION_MAP));
        gatherItemBlood(builder(ModDataMaps.ITEM_BLOOD_MAP));
    }

    private void gatherFluidBloodConversion(Builder<IFluidBloodConversion, Fluid> builder) {
        builder.add(RegistryEntries.FLUID_BLOOD, new FluidBloodConversion(0.8f), false);
    }

    private void gatherItemBlood(Builder<IItemBlood, Item> builder) {
        builder.add(RegistryEntries.ITEM_CONDENSED_BLOOD, new ItemBlood(500), false);
        builder.add(Identifier.fromNamespaceAndPath("evilcraft", "blood_orb_filled"), new ItemBlood(800), false);
    }
}
