package client.module.impl.hud;

import client.core.Client;
import client.module.HudModule;
import client.module.Module;
import client.module.setting.BooleanSetting;
import client.module.setting.ModeSetting;
import client.module.setting.NumberSetting;
import client.ui.Theme;
import client.util.ColorUtil;
import client.util.RenderUtil;
import net.minecraft.client.gui.ScaledResolution;

import java.util.ArrayList;
import java.util.List;

/**
 * Enabled-module list with slide-in/out animation and gradient colours. Anchors to the
 * screen side it sits on: on the right half it grows to the left and right-aligns rows.
 */
public final class ArrayListHud extends HudModule {

    private static final float PADDING = 3;

    private final ModeSetting colorMode = add(new ModeSetting("Color", "Gradient", "Gradient", "Rainbow", "Static"));
    private final BooleanSetting background = add(new BooleanSetting("Background", true));
    private final BooleanSetting sidebar = add(new BooleanSetting("Sidebar", true));
    private final BooleanSetting suffixes = add(new BooleanSetting("Suffixes", true));
    private final BooleanSetting lowercase = add(new BooleanSetting("Lowercase", false));
    private final BooleanSetting shadow = add(new BooleanSetting("Text Shadow", true));
    private final NumberSetting spacing = add(new NumberSetting("Spacing", 1, 0, 4, 0.5));
    private final NumberSetting animationSpeed = add(new NumberSetting("Animation Speed", 12, 4, 30, 1));

    public ArrayListHud() {
        super("ArrayList", "Animated list of enabled modules.", true);
    }

    private static final class Row {
        final Module module;
        final String name;
        final String suffix;
        final float textWidth;
        final double progress;

        Row(Module module, String name, String suffix, double progress) {
            this.module = module;
            this.name = name;
            this.suffix = suffix;
            this.textWidth = RenderUtil.width(name) + (suffix == null ? 0 : 4 + RenderUtil.width(suffix));
            this.progress = progress;
        }
    }

    @Override
    protected void render(ScaledResolution resolution, float partialTicks, boolean editor) {
        List<Row> rows = new ArrayList<>();
        for (Module module : Client.INSTANCE.getModuleManager().getModules()) {
            if (!module.isVisibleInArrayList()) {
                continue;
            }
            double progress = module.getArrayListAnimation().update(module.isEnabled() ? 1 : 0, animationSpeed.get());
            if (progress <= 0.01) {
                continue;
            }
            String name = lowercase.isOn() ? module.getName().toLowerCase() : module.getName();
            String suffix = suffixes.isOn() ? module.getSuffix() : null;
            if (suffix != null && lowercase.isOn()) {
                suffix = suffix.toLowerCase();
            }
            rows.add(new Row(module, name, suffix, progress));
        }
        rows.sort((a, b) -> Float.compare(b.textWidth, a.textWidth));

        boolean right = isRightAligned(resolution);
        float rightEdge = getX() + width;
        float rowHeight = RenderUtil.fontHeight() + 2 + spacing.getFloat();

        float maxWidth = 0;
        float totalHeight = 0;
        for (Row row : rows) {
            maxWidth = Math.max(maxWidth, row.textWidth + PADDING * 2);
            totalHeight += (float) (rowHeight * row.progress);
        }
        if (rows.isEmpty() && editor) {
            maxWidth = RenderUtil.width("ArrayList") + PADDING * 2;
            totalHeight = rowHeight;
        }
        width = Math.max(maxWidth, 10);
        height = Math.max(totalHeight, 10);
        if (right) {
            // Keep the right edge fixed while the widest entry changes.
            setPosition(rightEdge - width, getY());
            clamp(resolution);
        }

        if (rows.isEmpty() && editor) {
            RenderUtil.text("ArrayList", getX() + PADDING, getY() + 2, Theme.TEXT_DIM, true);
            return;
        }

        float y = getY();
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            float rowWidth = row.textWidth + PADDING * 2;
            float slide = (float) ((1 - row.progress) * (rowWidth + 6));
            float x = right ? getX() + width - rowWidth + slide : getX() - slide;
            int color = ColorUtil.fade(color(i), row.progress);

            if (background.isOn()) {
                RenderUtil.rect(x, y, rowWidth, rowHeight, ColorUtil.fade(0x90101018, row.progress));
            }
            if (sidebar.isOn()) {
                float barX = right ? x + rowWidth : x - 1;
                RenderUtil.rect(barX, y, 1, rowHeight, color);
            }
            float textY = y + (rowHeight - RenderUtil.fontHeight()) / 2f + 1;
            float end = RenderUtil.text(row.name, x + PADDING, textY, color, shadow.isOn());
            if (row.suffix != null) {
                RenderUtil.text(row.suffix, end + 3, textY, ColorUtil.fade(Theme.TEXT_DIM, row.progress), shadow.isOn());
            }
            y += (float) (rowHeight * row.progress);
        }
    }

    private int color(int index) {
        if (colorMode.is("Rainbow")) {
            return Theme.rainbow(index);
        }
        if (colorMode.is("Static")) {
            return Theme.accentA();
        }
        return Theme.gradient(index * 0.3);
    }

    @Override
    protected float[] defaultPosition(ScaledResolution resolution) {
        return new float[]{resolution.getScaledWidth() - 2, 2};
    }
}
