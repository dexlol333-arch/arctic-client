package client.ui;

import client.core.Client;
import client.module.impl.client.ClickGuiModule;

import java.awt.Color;

/** Shared palette. Accent colours come from the ClickGUI module's settings. */
public final class Theme {

    public static final int PANEL = 0xA0111118;          // glass body
    public static final int PANEL_HIGHLIGHT = 0x14FFFFFF; // top sheen
    public static final int OUTLINE = 0x26FFFFFF;
    public static final int ROW_HOVER = 0x14FFFFFF;
    public static final int TRACK = 0x40FFFFFF;
    public static final int TEXT = 0xFFEDEDF5;
    public static final int TEXT_DIM = 0xFF9C9CB2;
    public static final int SHADOW = 0x50000000;

    private static final int FALLBACK_A = 0xFF8C5CFF;
    private static final int FALLBACK_B = 0xFF4CC9F0;

    private Theme() {
    }

    private static ClickGuiModule settings() {
        return Client.INSTANCE.isStarted() ? Client.INSTANCE.getModuleManager().get(ClickGuiModule.class) : null;
    }

    public static int accentA() {
        ClickGuiModule s = settings();
        return s == null ? FALLBACK_A : Color.HSBtoRGB(s.getHueA() / 360f, s.getSaturation(), 1f);
    }

    public static int accentB() {
        ClickGuiModule s = settings();
        return s == null ? FALLBACK_B : Color.HSBtoRGB(s.getHueB() / 360f, s.getSaturation(), 1f);
    }

    private static double speed() {
        ClickGuiModule s = settings();
        return s == null ? 1.0 : s.getGradientSpeed();
    }

    /** Animated blend between the two accents. offset shifts the phase (e.g. per row or per letter). */
    public static int gradient(double offset) {
        double seconds = System.currentTimeMillis() / 1000.0;
        double t = (Math.sin(seconds * speed() * 2.0 + offset) + 1) / 2;
        return interpolate(accentA(), accentB(), t);
    }

    public static int rainbow(double offset) {
        ClickGuiModule s = settings();
        float saturation = s == null ? 0.6f : s.getSaturation();
        double seconds = System.currentTimeMillis() / 1000.0;
        float hue = (float) ((seconds * speed() * 0.2 + offset * 0.05) % 1.0);
        return Color.HSBtoRGB(hue, saturation, 1f);
    }

    private static int interpolate(int a, int b, double t) {
        return client.util.ColorUtil.interpolate(a, b, t);
    }
}
