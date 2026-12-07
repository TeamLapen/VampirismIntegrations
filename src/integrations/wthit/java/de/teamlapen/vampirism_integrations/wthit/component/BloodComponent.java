package de.teamlapen.vampirism_integrations.wthit.component;

import de.teamlapen.vampirism.api.util.VIdentifier;
import mcp.mobius.waila.api.ITooltipComponent;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class BloodComponent implements ITooltipComponent {
    public static final Identifier BACKGROUND = VIdentifier.mod("blood_bar/background");
    public static final Identifier HALF = VIdentifier.mod("blood_bar/half");
    public static final Identifier QUARTER = VIdentifier.mod("blood_bar/quarter");

    private final int blood;
    private final int iconCount;
    private final int lineWidth;

    public BloodComponent(int blood, int maxBlood, int maxPerLine) {
        this.blood = blood;
        this.iconCount = Mth.positiveCeilDiv(Math.max(blood, maxBlood), 2);
        this.lineWidth = Math.max(1, Math.min(this.iconCount, maxPerLine));
    }

    @Override
    public int getWidth() {
        return (this.lineWidth * 8) + 1;
    }

    @Override
    public int getHeight() {
        return (Mth.positiveCeilDiv(this.iconCount, this.lineWidth) * 3) + 6;
    }

    @Override
    public void render(GuiGraphicsExtractor ctx, int x, int y, DeltaTracker delta) {
        int full = this.blood / 2;
        boolean partial = this.blood % 2 != 0;

        for (int i = this.iconCount - 1; i >= 0; i--) {
            int ix = x + ((i % this.lineWidth) * 8);
            int iy = y + ((i / this.lineWidth) * 3);

            ctx.blitSprite(RenderPipelines.GUI_TEXTURED, BACKGROUND, ix, iy, 9, 9);
            if (i < full) {
                ctx.blitSprite(RenderPipelines.GUI_TEXTURED, HALF, ix, iy, 9, 9);
            } else if (i == full && partial) {
                ctx.blitSprite(RenderPipelines.GUI_TEXTURED, QUARTER, ix, iy, 9, 9);
            }
        }
    }
}
