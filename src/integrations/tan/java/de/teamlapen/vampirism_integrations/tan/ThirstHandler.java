package de.teamlapen.vampirism_integrations.tan;

import de.teamlapen.vampirism.common.util.Helper;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import toughasnails.api.thirst.IThirst;
import toughasnails.api.thirst.ThirstHelper;

/**
 * Limit thirst for vampires
 */
public class ThirstHandler {

    private static final int MIN_THIRST = 10;

    static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        // TAN syncs changed values to the client
        if (!player.level().isClientSide() && player.tickCount % 32 == 0 && ToughAsNailsIntegration.isThirstDisabled() && Helper.isVampire(player)) {
            IThirst thirst = ThirstHelper.getThirst(player);
            if (thirst.getThirst() < MIN_THIRST) {
                thirst.setThirst(MIN_THIRST);
            }
        }
    }
}
