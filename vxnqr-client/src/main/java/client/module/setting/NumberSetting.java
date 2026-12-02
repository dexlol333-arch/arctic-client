package client.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class NumberSetting extends Setting<Double> {

    private final double min;
    private final double max;
    private final double step;

    public NumberSetting(String name, double defaultValue, double min, double max, double step) {
        super(name, defaultValue);
        if (!(min < max) || !(step > 0)) {
            throw new IllegalArgumentException("Bad range for " + name);
        }
        this.min = min;
        this.max = max;
        this.step = step;
        set(defaultValue);
    }

    @Override
    public void set(Double requested) {
        if (requested == null || Double.isNaN(requested) || Double.isInfinite(requested)) {
            return;
        }
        double snapped = min + Math.round((requested - min) / step) * step;
        snapped = Math.max(min, Math.min(max, snapped));
        // Strip floating point noise from the snap (0.30000000000000004 -> 0.3).
        value = Math.round(snapped * 1_000_000d) / 1_000_000d;
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public double getStep() {
        return step;
    }

    public float getFloat() {
        return value.floatValue();
    }

    public int getInt() {
        return (int) Math.round(value);
    }

    /** Position of the value inside [min, max] as 0..1. */
    public double getPercent() {
        return (value - min) / (max - min);
    }

    public String format() {
        if (step >= 1) {
            return Integer.toString(getInt());
        }
        String text = String.format(java.util.Locale.ROOT, "%.2f", value);
        if (text.endsWith("0")) {
            text = text.substring(0, text.length() - 1);
        }
        return text;
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(value);
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
            set(element.getAsDouble());
        }
    }
}
