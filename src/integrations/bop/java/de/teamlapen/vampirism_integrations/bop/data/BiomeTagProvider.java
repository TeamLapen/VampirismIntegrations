package de.teamlapen.vampirism_integrations.bop.data;

import biomesoplenty.api.biome.BOPBiomes;
import de.teamlapen.vampirism.api.VampirismTags;
import de.teamlapen.vampirism_integrations.util.REFERENCE;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.KeyTagProvider;
import net.minecraft.world.level.biome.Biome;

import java.util.concurrent.CompletableFuture;

public class BiomeTagProvider extends KeyTagProvider<Biome> {

    public BiomeTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.BIOME, lookupProvider, REFERENCE.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(VampirismTags.Biomes.HAS_NO_SUNDAMAGE).add(BOPBiomes.OMINOUS_WOODS);
    }
}
