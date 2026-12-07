package de.teamlapen.vampirism_integrations.tan.mixin.client;

import de.teamlapen.vampirism.common.util.Helper;
import de.teamlapen.vampirism_integrations.tan.ToughAsNailsIntegration;
import glitchcore.event.client.RenderGuiEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toughasnails.thirst.ThirstOverlayRenderer;

/**
 * Hides the thirst bar for vampires. TAN does not render it as a gui layer, so there is no event that could be canceled.
 */
@Mixin(value = ThirstOverlayRenderer.class, remap = false)
public class ThirstOverlayRendererMixin {

    @Inject(method = "onBeginRenderAir", at = @At("HEAD"), cancellable = true)
    private static void vampirism_integrations$hideForVampires(RenderGuiEvent.Pre event, CallbackInfo ci) {
        Player player = Minecraft.getInstance().player;
        if (player != null && ToughAsNailsIntegration.isThirstDisabled() && Helper.isVampire(player)) {
            ci.cancel();
        }
    }
}
