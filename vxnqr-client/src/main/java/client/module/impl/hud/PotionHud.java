package client.module.impl.hud;

import client.module.HudModule;
import client.module.setting.BooleanSetting;
import client.ui.Glass;
import client.ui.Theme;
import client.util.RenderUtil;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/** Active potion effects with vanilla status icons and remaining time. */
public final class PotionHud extends HudModule {

    private static final ResourceLocation INVENTORY = new ResourceLocation("textures/gui/container/inventory.png");
    private static final String[] NUMERALS = {"", " II", " III", " IV", " V", " VI", " VII", " VIII", " IX", " X"};

    private final BooleanSetting icons = add(new BooleanSetting("Icons", true));
    private final BooleanSetting potionColors = add(new BooleanSetting("Potion Colors", true));
    private final BooleanSetting background = add(new BooleanSetting("Background", true));

    public PotionHud() {
        super("PotionHUD", "Active potion effects and timers.", false);
    }

    private static final class Line {
        final Potion potion;
        final String name;
        final String duration;

        Line(Potion potion, String name, String duration) {
            this.potion = potion;
            this.name = name;
            this.duration = duration;
        }
    }

    @Override
    protected void render(ScaledResolution resolution, float partialTicks, boolean editor) {
        List<Line> lines = new ArrayList<>();
        if (mc.thePlayer != null) {
            for (PotionEffect effect : mc.thePlayer.getActivePotionEffects()) {
                int id = effect.getPotionID();
                if (id < 0 || id >= Potion.potionTypes.length || Potion.potionTypes[id] == null) {
                    continue;
                }
                Potion potion = Potion.potionTypes[id];
                int amplifier = effect.getAmplifier();
                String level = amplifier >= 0 && amplifier < NUMERALS.length ? NUMERALS[amplifier] : " " + (amplifier + 1);
                lines.add(new Line(potion, I18n.format(potion.getName()) + level, Potion.getDurationString(effect)));
            }
        }
        if (lines.isEmpty() && editor) {
            lines.add(new Line(null, "Speed II", "1:30"));
        }
        if (lines.isEmpty()) {
            width = 0;
            height = 0;
            return;
        }

        float padding = 4;
        float iconSize = icons.isOn() ? 18 : 0;
        float lineHeight = Math.max(iconSize, RenderUtil.fontHeight() * 2 + 1) + 2;
        float textWidth = 0;
        for (Line line : lines) {
            textWidth = Math.max(textWidth, Math.max(RenderUtil.width(line.name), RenderUtil.width(line.duration)));
        }
        width = padding * 2 + (iconSize > 0 ? iconSize + 3 : 0) + textWidth;
        height = padding * 2 + lineHeight * lines.size() - 2;

        if (background.isOn()) {
            Glass.panel(getX(), getY(), width, height, 4);
        }

        float y = getY() + padding;
        for (Line line : lines) {
            float x = getX() + padding;
            if (iconSize > 0 && line.potion != null && line.potion.hasStatusIcon()) {
                int index = line.potion.getStatusIconIndex();
                RenderUtil.resetColor();
                GlStateManager.enableBlend();
                mc.getTextureManager().bindTexture(INVENTORY);
                Gui.drawModalRectWithCustomSizedTexture((int) x, (int) y, index % 8 * 18, 198 + index / 8 * 18, 18, 18, 256, 256);
                GlStateManager.disableBlend();
            }
            x += iconSize > 0 ? iconSize + 3 : 0;
            int nameColor = potionColors.isOn() && line.potion != null ? 0xFF000000 | line.potion.getLiquidColor() : Theme.TEXT;
            RenderUtil.text(line.name, x, y, nameColor, true);
            RenderUtil.text(line.duration, x, y + RenderUtil.fontHeight() + 1, Theme.TEXT_DIM, true);
            y += lineHeight;
        }
    }

    @Override
    protected float[] defaultPosition(ScaledResolution resolution) {
        return new float[]{4, resolution.getScaledHeight() / 2f - 30};
    }
}
