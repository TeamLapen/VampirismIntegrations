package de.teamlapen.vampirism_integrations.jade.elements;

import de.teamlapen.vampirism.api.util.VIdentifier;
import de.teamlapen.vampirism_integrations.jade.JadePlugin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.config.IWailaConfig;
import snownee.jade.api.theme.IThemeHelper;
import snownee.jade.api.ui.Element;
import snownee.jade.api.ui.IDisplayHelper;

import java.text.DecimalFormat;

public class BloodElement extends Element {
    public static final Identifier BACKGROUND = VIdentifier.mod("blood_bar/background");
    public static final Identifier QUARTER = VIdentifier.mod("blood_bar/quarter");
    public static final Identifier HALF = VIdentifier.mod("blood_bar/half");
    public static final DecimalFormat DF_FORMATTER = new DecimalFormat("0.##");

    private final int maxBlood;
    private final int blood;
    private final String text;
    private final IPluginConfig config;

    public BloodElement(int maxBlood, int blood) {
        this.config = IWailaConfig.get().plugin();
        if (!this.config.get(JadePlugin.ENTITY_BLOOD_SHOW_FRACTION)) {
            maxBlood = Mth.ceil(maxBlood);
            blood = Mth.ceil(blood);
        }
        this.maxBlood = maxBlood;
        this.blood = blood;
        this.text = String.format("  %s/%s", DF_FORMATTER.format((double)blood), DF_FORMATTER.format((double)maxBlood));
        computeSize();
    }

    private void computeSize() {
        if (this.maxBlood > this.config.getInt(JadePlugin.ENTITY_BLOOD_MAX_FOR_RENDER)) {
            Font font = Minecraft.getInstance().font;
            this.width = 8 + font.width(this.text);
            this.height = 10;
        } else {
            int maxDrops = this.config.getInt(JadePlugin.ENTITY_BLOOD_ICONS_PER_LINE);
            int drops = Mth.ceil(this.maxBlood * 0.5F);
            int dropsPerLine = Math.max(1, Math.min(maxDrops, drops));
            int lineCount = Math.max(1, Mth.ceil((float) drops / dropsPerLine));
            this.width = 8 * dropsPerLine + 1;
            this.height = 10 * lineCount;
        }
    }

    @Override
    public @org.jspecify.annotations.Nullable Component getNarration() {
        return Component.translatable("narration.vampirism_integrations.blood", DF_FORMATTER.format((double)this.blood));
    }

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partial) {
        int x = this.getX();
        int y = this.getY();
        int maxDrops = this.config.getInt(JadePlugin.ENTITY_BLOOD_ICONS_PER_LINE);
        int maxDropsForRender = this.config.getInt(JadePlugin.ENTITY_BLOOD_MAX_FOR_RENDER);
        boolean showNumbers = this.maxBlood > maxDropsForRender;
        int dropCount = showNumbers ? 1 : Mth.ceil(this.maxBlood * 0.5F);
        float blood = showNumbers ? 1.0F : this.blood * 0.5F;
        int dropsPerLine = Math.max(1, Math.min(maxDrops, dropCount));
        int xOffset = 0;

        for(int i = 1; i <= dropCount; ++i) {
            guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, BACKGROUND, x + xOffset, y, 9, 9);
            if (i <= Mth.floor(blood)) {
                guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, HALF, x + xOffset, y, 9, 9);
                xOffset += 8;
            }

            if ((float)i > blood && (float)i < blood + 1.0F) {
                guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, QUARTER, x + xOffset, y, 9, 9);
                xOffset += 8;
            }

            if ((float)i >= blood + 1.0F) {
                xOffset += 8;
            }

            if (!showNumbers && i % dropsPerLine == 0) {
                y += 10;
                xOffset = 0;
            }
        }

        if (showNumbers) {
            IDisplayHelper.get().drawText(guiGraphics, this.text, x + 8, y, IThemeHelper.get().getNormalColor());
        }

    }
}
