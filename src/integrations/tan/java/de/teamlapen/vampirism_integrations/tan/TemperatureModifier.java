package de.teamlapen.vampirism_integrations.tan;

import de.teamlapen.vampirism.common.util.Helper;
import net.minecraft.world.entity.player.Player;
import toughasnails.api.temperature.IPlayerTemperatureModifier;
import toughasnails.api.temperature.TemperatureLevel;

public class TemperatureModifier implements IPlayerTemperatureModifier {

    @Override
    public TemperatureLevel modify(Player player, TemperatureLevel temperatureLevel) {
        if (!Helper.isVampire(player)) {
            return temperatureLevel;
        }
        return switch (temperatureLevel) {
            case ICY, COLD -> TemperatureLevel.NEUTRAL;
            default -> temperatureLevel;
        };
    }
}
