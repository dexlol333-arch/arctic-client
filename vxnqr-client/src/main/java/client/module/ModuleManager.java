package client.module;

import client.module.impl.client.ClickGuiModule;
import client.module.impl.hud.ArmorHud;
import client.module.impl.hud.ArrayListHud;
import client.module.impl.hud.InfoHud;
import client.module.impl.hud.PotionHud;
import client.module.impl.hud.TargetHud;
import client.module.impl.hud.WatermarkHud;
import client.module.impl.movement.ToggleSprint;
import client.module.impl.render.Crosshair;
import client.module.impl.render.Fullbright;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ModuleManager {

    private final List<Module> modules = new ArrayList<>();
    private final Map<Class<? extends Module>, Module> byClass = new HashMap<>();

    public void registerDefaults() {
        register(new ToggleSprint());

        register(new Fullbright());
        register(new Crosshair());

        register(new WatermarkHud());
        register(new ArrayListHud());
        register(new InfoHud());
        register(new ArmorHud());
        register(new PotionHud());
        register(new TargetHud());

        register(new ClickGuiModule());
    }

    public void register(Module module) {
        if (byClass.containsKey(module.getClass()) || getByName(module.getName()) != null) {
            throw new IllegalStateException("Duplicate module: " + module.getName());
        }
        modules.add(module);
        byClass.put(module.getClass(), module);
    }

    public <T extends Module> T get(Class<T> type) {
        return type.cast(byClass.get(type));
    }

    public Module getByName(String name) {
        for (Module module : modules) {
            if (module.getName().equalsIgnoreCase(name)) {
                return module;
            }
        }
        return null;
    }

    public List<Module> getModules() {
        return Collections.unmodifiableList(modules);
    }

    public List<Module> getByCategory(Category category) {
        List<Module> result = new ArrayList<>();
        for (Module module : modules) {
            if (module.getCategory() == category) {
                result.add(module);
            }
        }
        return result;
    }

    public List<HudModule> getHudModules() {
        List<HudModule> result = new ArrayList<>();
        for (Module module : modules) {
            if (module instanceof HudModule) {
                result.add((HudModule) module);
            }
        }
        return result;
    }

    public void handleKeybind(int key) {
        if (key == Keyboard.KEY_NONE) {
            return;
        }
        for (Module module : modules) {
            if (module.getKey() == key) {
                module.toggle();
            }
        }
    }
}
