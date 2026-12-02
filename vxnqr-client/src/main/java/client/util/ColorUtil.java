package client.util;

/** ARGB int helpers. */
public final class ColorUtil {

    private ColorUtil() {
    }

    public static int rgba(int r, int g, int b, int a) {
        return (clamp255(a) << 24) | (clamp255(r) << 16) | (clamp255(g) << 8) | clamp255(b);
    }

    public static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (clamp255(alpha) << 24);
    }

    /** Multiplies the existing alpha by factor (0..1). */
    public static int fade(int color, double factor) {
        int alpha = (color >>> 24) & 255;
        return withAlpha(color, (int) Math.round(alpha * clamp01(factor)));
    }

    public static int interpolate(int from, int to, double t) {
        t = clamp01(t);
        int a = lerp((from >>> 24) & 255, (to >>> 24) & 255, t);
        int r = lerp((from >> 16) & 255, (to >> 16) & 255, t);
        int g = lerp((from >> 8) & 255, (to >> 8) & 255, t);
        int b = lerp(from & 255, to & 255, t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /** Red (0) to yellow to green (1). */
    public static int health(double fraction) {
        fraction = clamp01(fraction);
        return fraction < 0.5
                ? interpolate(0xFFE5484D, 0xFFF5C451, fraction * 2)
                : interpolate(0xFFF5C451, 0xFF46C37B, (fraction - 0.5) * 2);
    }

    private static int lerp(int a, int b, double t) {
        return (int) Math.round(a + (b - a) * t);
    }

    private static int clamp255(int value) {
        return Math.max(0, Math.min(255, value));
    }

    private static double clamp01(double value) {
        return Math.max(0, Math.min(1, value));
    }
}
