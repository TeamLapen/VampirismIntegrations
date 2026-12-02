package de.teamlapen.vampirism_integrations.util;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.repository.KnownPack;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.flag.FeatureFlagSet;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.resource.JarContentsPackResources;
import net.neoforged.neoforgespi.language.IModInfo;

import java.util.List;
import java.util.Optional;

/**
 * Integration data and assets are shipped as built-in packs in {@code packs/<name>} of the mod jar.
 * <p>
 * The packs are only registered by their integration, i.e. when the integrated mod is loaded, so their content does not need any mod loaded conditions and their files don't collide with the ones of the main mod (e.g. tags).
 */
public class IntegrationPacks {

    /**
     * Registers the built-in pack {@code packs/<name>} for both data and resources.
     * <p>
     * The pack is required and hidden from the pack selection screens, so it stays enabled even though it is not part of the selection the screens commit.
     * No {@code pack.mcmeta} is needed, the metadata is created here.
     * The title is the translation key {@code pack.vampirism_integrations.<name>}.
     *
     * @param modBus the mod event bus
     * @param name   the name of the integration and pack folder
     */
    public static void registerPack(IEventBus modBus, String name) {
        modBus.addListener(AddPackFindersEvent.class, event -> addPack(event, name));
    }

    private static void addPack(AddPackFindersEvent event, String name) {
        IModInfo modInfo = ModList.get().getModContainerById(REFERENCE.MODID).orElseThrow().getModInfo();
        String path = "packs/" + name;
        String id = "mod/" + REFERENCE.MODID + ":" + path;
        Component title = Component.translatable("pack." + REFERENCE.MODID + "." + name);
        Pack pack = new Pack(
                new PackLocationInfo(id, title, PackSource.BUILT_IN, Optional.of(new KnownPack("neoforge", id, modInfo.getVersion().toString()))),
                new JarContentsPackResources.JarContentsResourcesSupplier(modInfo.getOwningFile().getFile().getContents(), path),
                new Pack.Metadata(title, PackCompatibility.COMPATIBLE, FeatureFlagSet.of(), List.of(), true),
                new PackSelectionConfig(true, Pack.Position.TOP, false));
        event.addRepositorySource(consumer -> consumer.accept(pack));
    }
}
