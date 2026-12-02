package client.ui;

import client.util.ColorUtil;
import client.util.RenderUtil;

/** The glassmorphic panel look shared by the ClickGUI and HUD: soft shadow, tinted body, top sheen, hairline. */
public final class Glass {

    private Glass() {
    }

    public static void panel(float x, float y, float w, float h, float radius) {
        panel(x, y, w, h, radius, 1.0);
    }

    /** @param opacity 0..1 multiplier for every layer (used by fade animations). */
    public static void panel(float x, float y, float w, float h, float radius, double opacity) {
        RenderUtil.roundedRect(x - 1, y, w + 2, h + 2, radius + 1, ColorUtil.fade(Theme.SHADOW, opacity));
        RenderUtil.roundedRect(x, y, w, h, radius, ColorUtil.fade(Theme.PANEL, opacity));
        float sheen = Math.min(h, 12);
        RenderUtil.rounded(x, y, w, sheen, radius, radius, 0, 0,
                ColorUtil.fade(Theme.PANEL_HIGHLIGHT, opacity), ColorUtil.fade(ColorUtil.withAlpha(Theme.PANEL_HIGHLIGHT, 4), opacity));
        RenderUtil.roundedOutline(x, y, w, h, radius, 1f, ColorUtil.fade(Theme.OUTLINE, opacity));
    }
}
