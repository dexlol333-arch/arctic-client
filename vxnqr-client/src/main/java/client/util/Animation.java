package client.util;

/**
 * Frame-rate independent exponential easing: the value covers the same share of the distance
 * to its target per second at 30 or 300 FPS.
 */
public final class Animation {

    private double value;
    private long lastNanos = System.nanoTime();

    /**
     * @param speed higher is snappier; ~10-16 feels right for UI.
     */
    public double update(double target, double speed) {
        long now = System.nanoTime();
        double delta = Math.min((now - lastNanos) / 1_000_000_000d, 0.1); // cap after a hitch
        lastNanos = now;
        value += (target - value) * (1 - Math.exp(-speed * delta));
        if (Math.abs(target - value) < 0.001) {
            value = target;
        }
        return value;
    }

    public double get() {
        return value;
    }

    public void set(double value) {
        this.value = value;
        this.lastNanos = System.nanoTime();
    }
}
