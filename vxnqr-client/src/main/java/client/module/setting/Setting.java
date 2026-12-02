package client.module.setting;

import com.google.gson.JsonElement;

import java.util.function.BooleanSupplier;

public abstract class Setting<T> {

    private final String name;
    private final T defaultValue;
    protected T value;
    private BooleanSupplier visibility = () -> true;

    protected Setting(String name, T defaultValue) {
        this.name = name;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public String getName() {
        return name;
    }

    public T get() {
        return value;
    }

    public void set(T value) {
        this.value = value;
    }

    public T getDefault() {
        return defaultValue;
    }

    public void reset() {
        set(defaultValue);
    }

    /** Hides the setting in the ClickGUI while the supplier returns false (value is still saved). */
    public void setVisibility(BooleanSupplier visibility) {
        this.visibility = visibility;
    }

    public boolean isVisible() {
        return visibility.getAsBoolean();
    }

    public abstract JsonElement toJson();

    /** Ignores values of the wrong JSON type, so a hand-edited config can't crash the client. */
    public abstract void fromJson(JsonElement element);
}
