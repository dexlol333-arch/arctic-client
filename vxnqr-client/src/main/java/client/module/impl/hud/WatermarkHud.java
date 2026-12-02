package client.module.impl.hud;

import client.core.Client;
import client.module.HudModule;
import client.module.setting.BooleanSetting;
import client.ui.Glass;
import client.ui.Theme;
import client.util.RenderUtil;
import net.minecraft.client.gui.ScaledResolution;

public final class WatermarkHud extends HudModule {

    private final BooleanSetting background = add(new BooleanSetting("Background", true));
    private final BooleanSetting showVersion = add(new BooleanSetting("Version", true));

    public WatermarkHud() {
        super("Watermark", "Client name with an animated gradient.", true);
    }

    @Override
    protected void render(ScaledResolution resolution, float partialTicks, boolean editor) {
        String name = Client.NAME;
        String version = showVersion.isOn() ? " " + Client.VERSION : "";
        float padding = 5;
        width = RenderUtil.width(name) + RenderUtil.width(version) + padding * 2;
        height = RenderUtil.fontHeight() + padding * 2 - 2;

        if (background.isOn()) {
            Glass.panel(getX(), getY(), width, height, 4);
        }
        float textX = getX() + padding;
        float textY = getY() + padding;
        for (int i = 0; i < name.length(); i++) {
            String letter = String.valueOf(name.charAt(i));
            textX = RenderUtil.text(letter, textX, textY, Theme.gradient(i * 0.35), true);
        }
        RenderUtil.text(version, textX, textY, Theme.TEXT_DIM, true);
    }

    @Override
    protected float[] defaultPosition(ScaledResolution resolution) {
        return new float[]{4, 4};
    }
}
