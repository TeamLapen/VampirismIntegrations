package de.teamlapen.vampirism_integrations.util;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Data generation for integration packs (see {@link IntegrationPacks}).
 * <p>
 * Each integration has its own data run ({@code runData<Name>}), which sets the system property {@link #INTEGRATION_PROPERTY} to the integration name
 * and writes into the built-in pack {@code src/integrations/<name>/generated/resources/packs/<name>}.
 * The providers registered here only run in the data run of their integration.
 */
public class IntegrationData {

    public static final String INTEGRATION_PROPERTY = "vampirism_integrations.datagen.integration";

    /**
     * Registers simple data providers that only need the pack output and the lookup provider.
     *
     * @param modBus    the mod event bus
     * @param name      the name of the integration (same as the pack name)
     * @param factories the providers to add, e.g. {@code MyDataMapProvider::new}
     */
    public static void registerDataProviders(IEventBus modBus, String name, ProviderFactory... factories) {
        IntegrationPacks.registerPack(modBus, name);
        registerDataProviders(modBus, name, event -> {
            for (ProviderFactory factory : factories) {
                event.getGenerator().addProvider(true, factory.create(event.getGenerator().getPackOutput(), event.getLookupProvider()));
            }
        });
    }

    /**
     * Registers a gather data listener for more complex setups (e.g. tag providers that depend on each other or additional registry entries).
     *
     * @param modBus   the mod event bus
     * @param name     the name of the integration (same as the pack name)
     * @param listener called with the gather data event, but only in the data run of the integration
     */
    public static void registerDataProviders(IEventBus modBus, String name, Consumer<GatherDataEvent.Client> listener) {
        modBus.addListener(GatherDataEvent.Client.class, event -> {
            if (isDataRunOf(name)) {
                listener.accept(event);
            }
        });
    }

    /**
     * @return whether the current data run is the one of the given integration
     */
    public static boolean isDataRunOf(String name) {
        return name.equals(System.getProperty(INTEGRATION_PROPERTY));
    }

    /**
     * @return whether the current data run is the one of any integration
     */
    public static boolean isIntegrationDataRun() {
        return System.getProperty(INTEGRATION_PROPERTY) != null;
    }

    @FunctionalInterface
    public interface ProviderFactory {
        DataProvider create(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider);
    }
}
