package client.module;

import client.core.Client;
import client.core.event.EventBus;
import client.module.setting.Setting;
import client.util.Animation;
import net.minecraft.client.Minecraft;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Module {

    protected static final Minecraft mc = Minecraft.getMinecraft();

    private final String name;
    private final String description;
    private final Category category;
    private final boolean enabledByDefault;
    private final List<Setting<?>> settings = new ArrayList<>();
    private final Animation arrayListAnimation = new Animation();

    private int key;
    private boolean enabled;
    private boolean visibleInArrayList = true;

    protected Module(String name, String description, Category category) {
        this(name, description, category, Keyboard.KEY_NONE, false);
    }

    protected Module(String name, String description, Category category, int defaultKey, boolean enabledByDefault) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.key = defaultKey;
        this.enabledByDefault = enabledByDefault;
    }

    protected final <S extends Setting<?>> S add(S setting) {
        settings.add(setting);
        return setting;
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean state) {
        if (state == enabled) {
            return;
        }
        enabled = state;
        EventBus bus = Client.INSTANCE.getEventBus();
        if (state) {
            bus.register(this);
            onEnable();
        } else {
            bus.unregister(this);
            onDisable();
        }
    }

    protected void onEnable() {
    }

    protected void onDisable() {
    }

    /** Short state text shown next to the name in the ArrayList, or null. */
    public String getSuffix() {
        return null;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean isEnabledByDefault() {
        return enabledByDefault;
    }

    public int getKey() {
        return key;
    }

    public void setKey(int key) {
        this.key = Math.max(Keyboard.KEY_NONE, key);
    }

    public List<Setting<?>> getSettings() {
        return Collections.unmodifiableList(settings);
    }

    public Setting<?> getSetting(String settingName) {
        for (Setting<?> setting : settings) {
            if (setting.getName().equalsIgnoreCase(settingName)) {
                return setting;
            }
        }
        return null;
    }

    public boolean isVisibleInArrayList() {
        return visibleInArrayList;
    }

    protected void setVisibleInArrayList(boolean visibleInArrayList) {
        this.visibleInArrayList = visibleInArrayList;
    }

    public Animation getArrayListAnimation() {
        return arrayListAnimation;
    }
}
