package client.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class ModeSetting extends Setting<String> {

    private final List<String> modes;

    public ModeSetting(String name, String defaultMode, String... modes) {
        super(name, defaultMode);
        this.modes = Collections.unmodifiableList(Arrays.asList(modes));
        if (!this.modes.contains(defaultMode)) {
            throw new IllegalArgumentException("Default mode not in list for " + name);
        }
    }

    public List<String> getModes() {
        return modes;
    }

    public boolean is(String mode) {
        return value.equalsIgnoreCase(mode);
    }

    public void cycle(boolean forward) {
        int index = modes.indexOf(value);
        int size = modes.size();
        value = modes.get(((index + (forward ? 1 : -1)) % size + size) % size);
    }

    @Override
    public void set(String requested) {
        for (String mode : modes) {
            if (mode.equalsIgnoreCase(requested)) {
                value = mode;
                return;
            }
        }
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(value);
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
            set(element.getAsString());
        }
    }
}
