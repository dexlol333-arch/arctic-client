package client.module.impl.render;

import client.module.Category;
import client.module.Module;
import client.module.setting.BooleanSetting;
import client.module.setting.ModeSetting;
import client.module.setting.NumberSetting;
import client.ui.Theme;
import client.util.ColorUtil;
import client.util.RenderUtil;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Keyboard;

/**
 * Replaces the vanilla crosshair. Drawn from the patched crosshair check in GuiIngame,
 * so it only appears where vanilla would draw its own (first person, F3 closed, etc.).
 */
public final class Crosshair extends Module {

    private final NumberSetting length = add(new NumberSetting("Length", 4, 1, 12, 0.5));
    private final NumberSetting gap = add(new NumberSetting("Gap", 2, 0, 10, 0.5));
    private final NumberSetting thickness = add(new NumberSetting("Thickness", 1, 0.5, 4, 0.5));
    private final BooleanSetting dot = add(new BooleanSetting("Dot", false));
    private final BooleanSetting tStyle = add(new BooleanSetting("T-Style", false));
    private final BooleanSetting outline = add(new BooleanSetting("Outline", true));
    private final ModeSetting colorMode = add(new ModeSetting("Color", "Static", "Static", "Accent", "Rainbow"));
    private final NumberSetting red = add(new NumberSetting("Red", 255, 0, 255, 1));
    private final NumberSetting green = add(new NumberSetting("Green", 255, 0, 255, 1));
    private final NumberSetting blue = add(new NumberSetting("Blue", 255, 0, 255, 1));
    private final NumberSetting alpha = add(new NumberSetting("Alpha", 255, 30, 255, 1));

    public Crosshair() {
        super("Crosshair", "Custom crosshair.", Category.RENDER, Keyboard.KEY_NONE, false);
        red.setVisibility(() -> colorMode.is("Static"));
        green.setVisibility(() -> colorMode.is("Static"));
        blue.setVisibility(() -> colorMode.is("Static"));
    }

    public void draw(ScaledResolution resolution) {
        float cx = resolution.getScaledWidth() / 2f;
        float cy = resolution.getScaledHeight() / 2f;
        float len = length.getFloat();
        float g = gap.getFloat();
        float t = thickness.getFloat();
        int color = ColorUtil.withAlpha(color(), alpha.getInt());
        int outlineColor = ColorUtil.rgba(0, 0, 0, (int) (alpha.getInt() * 0.8));

        // left, right, (top), bottom
        float[][] bars = {
                {cx - g - len, cy - t / 2f, len, t},
                {cx + g, cy - t / 2f, len, t},
                {cx - t / 2f, cy - g - len, t, len},
                {cx - t / 2f, cy + g, t, len},
        };
        for (int i = 0; i < bars.length; i++) {
            if (i == 2 && tStyle.isOn()) {
                continue;
            }
            float[] bar = bars[i];
            if (outline.isOn()) {
                RenderUtil.rect(bar[0] - 0.5f, bar[1] - 0.5f, bar[2] + 1f, bar[3] + 1f, outlineColor);
            }
            RenderUtil.rect(bar[0], bar[1], bar[2], bar[3], color);
        }
        if (dot.isOn()) {
            if (outline.isOn()) {
                RenderUtil.rect(cx - t / 2f - 0.5f, cy - t / 2f - 0.5f, t + 1f, t + 1f, outlineColor);
            }
            RenderUtil.rect(cx - t / 2f, cy - t / 2f, t, t, color);
        }
    }

    private int color() {
        if (colorMode.is("Accent")) {
            return Theme.gradient(0);
        }
        if (colorMode.is("Rainbow")) {
            return Theme.rainbow(0);
        }
        return ColorUtil.rgba(red.getInt(), green.getInt(), blue.getInt(), 255);
    }
}
