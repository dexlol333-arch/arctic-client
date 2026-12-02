package client.module.impl.hud;

import client.core.Client;
import client.module.HudModule;
import client.module.setting.BooleanSetting;
import client.module.setting.ModeSetting;
import client.ui.Glass;
import client.ui.Theme;
import client.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.network.NetworkPlayerInfo;

import java.util.ArrayList;
import java.util.List;

/** FPS / CPS / Ping readout. */
public final class InfoHud extends HudModule {

    private final ModeSetting layout = add(new ModeSetting("Layout", "Vertical", "Vertical", "Horizontal"));
    private final BooleanSetting fps = add(new BooleanSetting("FPS", true));
    private final BooleanSetting cps = add(new BooleanSetting("CPS", true));
    private final BooleanSetting ping = add(new BooleanSetting("Ping", true));
    private final BooleanSetting background = add(new BooleanSetting("Background", true));

    public InfoHud() {
        super("Info", "FPS, CPS and ping.", true);
    }

    @Override
    protected void render(ScaledResolution resolution, float partialTicks, boolean editor) {
        List<String[]> lines = new ArrayList<>();
        if (fps.isOn()) {
            lines.add(new String[]{"FPS", Integer.toString(Minecraft.getDebugFPS())});
        }
        if (cps.isOn()) {
            lines.add(new String[]{"CPS", Client.INSTANCE.getCpsCounter().getLeft() + " | " + Client.INSTANCE.getCpsCounter().getRight()});
        }
        if (ping.isOn()) {
            lines.add(new String[]{"Ping", pingText()});
        }
        if (lines.isEmpty()) {
            width = editor ? RenderUtil.width("Info") + 8 : 0;
            height = editor ? 12 : 0;
            if (editor) {
                RenderUtil.text("Info", getX() + 4, getY() + 2, Theme.TEXT_DIM, true);
            }
            return;
        }

        float padding = 4;
        float lineHeight = RenderUtil.fontHeight() + 2;
        boolean horizontal = layout.is("Horizontal");
        float contentWidth = 0;
        for (String[] line : lines) {
            float w = RenderUtil.width(line[0] + " ") + RenderUtil.width(line[1]);
            contentWidth = horizontal ? contentWidth + w + (contentWidth > 0 ? 10 : 0) : Math.max(contentWidth, w);
        }
        width = contentWidth + padding * 2;
        height = (horizontal ? lineHeight : lineHeight * lines.size()) + padding * 2 - 2;

        if (background.isOn()) {
            Glass.panel(getX(), getY(), width, height, 4);
        }
        float x = getX() + padding;
        float y = getY() + padding;
        for (int i = 0; i < lines.size(); i++) {
            String[] line = lines.get(i);
            float end = RenderUtil.text(line[0] + " ", x, y, Theme.gradient(i * 0.5), true);
            end = RenderUtil.text(line[1], end, y, Theme.TEXT, true);
            if (horizontal) {
                x = end + 10;
            } else {
                y += lineHeight;
            }
        }
    }

    private String pingText() {
        if (mc.isSingleplayer()) {
            return "0ms";
        }
        if (mc.getNetHandler() == null || mc.thePlayer == null) {
            return "?";
        }
        NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
        return info == null ? "?" : info.getResponseTime() + "ms";
    }

    @Override
    protected float[] defaultPosition(ScaledResolution resolution) {
        return new float[]{4, 24};
    }
}
