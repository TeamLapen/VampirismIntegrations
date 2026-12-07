package de.teamlapen.vampirism_integrations.tan;

import de.teamlapen.integration.Integration;
import de.teamlapen.vampirism_integrations.util.REFERENCE;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;
import toughasnails.api.temperature.TemperatureHelper;

@Integration(modIds = "toughasnails")
public class ToughAsNailsIntegration {

    public static final String NAME = "tan";

    private static final ModConfigSpec.BooleanValue DISABLE_THIRST;
    private static final ModConfigSpec CONFIG_SPEC;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        DISABLE_THIRST = builder.comment("Limit thirst for vampires").define("disableThirst", true);
        CONFIG_SPEC = builder.build();
    }

    public ToughAsNailsIntegration(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, CONFIG_SPEC, REFERENCE.MODID + "-" + NAME + ".toml");
        modBus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(() -> TemperatureHelper.registerPlayerTemperatureModifier(new TemperatureModifier())));
        NeoForge.EVENT_BUS.addListener(ThirstHandler::onPlayerTick);
    }

    public static boolean isThirstDisabled() {
        return DISABLE_THIRST.get();
    }
}
