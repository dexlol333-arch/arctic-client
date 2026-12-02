package client.core.config;

import client.module.HudModule;
import client.module.Module;
import client.module.ModuleManager;
import client.module.setting.Setting;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;

/**
 * JSON config: module state, keybinds, settings, HUD positions and ClickGUI panel positions.
 * Saved atomically (temp file + move) so a crash mid-write can't leave a half-written config.
 */
public final class ConfigManager {

    private static final int FORMAT_VERSION = 1;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final File file;
    private final ModuleManager modules;
    private final Map<String, float[]> panelPositions = new HashMap<>();

    public ConfigManager(File file, ModuleManager modules) {
        this.file = file;
        this.modules = modules;
    }

    /** @return true if a config was read, false if defaults were applied. */
    public boolean load() {
        if (!file.isFile()) {
            applyDefaults();
            return false;
        }
        JsonObject root;
        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            JsonElement parsed = new JsonParser().parse(reader);
            if (!parsed.isJsonObject()) {
                throw new JsonParseException("root is not an object");
            }
            root = parsed.getAsJsonObject();
        } catch (IOException | JsonParseException | IllegalStateException e) {
            System.err.println("[Config] unreadable, keeping a copy and using defaults: " + e);
            File broken = new File(file.getParentFile(), file.getName() + ".broken");
            if (!file.renameTo(broken)) {
                System.err.println("[Config] could not rename broken config");
            }
            applyDefaults();
            return false;
        }

        JsonObject moduleObjects = object(root, "modules");
        for (Module module : modules.getModules()) {
            JsonObject entry = moduleObjects == null ? null : object(moduleObjects, module.getName());
            if (entry == null) {
                // Module added after this config was written.
                if (module.isEnabledByDefault()) {
                    module.setEnabled(true);
                }
                continue;
            }
            // Order matters: settings and position first, enable last, so onEnable sees loaded values.
            JsonObject settings = object(entry, "settings");
            if (settings != null) {
                for (Setting<?> setting : module.getSettings()) {
                    JsonElement value = settings.get(setting.getName());
                    if (value != null) {
                        setting.fromJson(value);
                    }
                }
            }
            Number key = number(entry, "key");
            if (key != null) {
                module.setKey(key.intValue());
            }
            if (module instanceof HudModule) {
                JsonObject hud = object(entry, "hud");
                Number x = hud == null ? null : number(hud, "x");
                Number y = hud == null ? null : number(hud, "y");
                if (x != null && y != null) {
                    ((HudModule) module).setPosition(x.floatValue(), y.floatValue());
                }
            }
            JsonElement enabled = entry.get("enabled");
            if (enabled != null && enabled.isJsonPrimitive() && enabled.getAsJsonPrimitive().isBoolean()) {
                module.setEnabled(enabled.getAsBoolean());
            }
        }

        JsonObject panels = object(root, "panels");
        if (panels != null) {
            for (Map.Entry<String, JsonElement> entry : panels.entrySet()) {
                if (!entry.getValue().isJsonArray()) {
                    continue;
                }
                JsonArray array = entry.getValue().getAsJsonArray();
                if (array.size() == 2 && isNumber(array.get(0)) && isNumber(array.get(1))) {
                    panelPositions.put(entry.getKey(), new float[]{array.get(0).getAsFloat(), array.get(1).getAsFloat()});
                }
            }
        }
        return true;
    }

    public synchronized void save() {
        JsonObject root = new JsonObject();
        root.addProperty("version", FORMAT_VERSION);

        JsonObject moduleObjects = new JsonObject();
        for (Module module : modules.getModules()) {
            JsonObject entry = new JsonObject();
            entry.addProperty("enabled", module.isEnabled());
            entry.addProperty("key", module.getKey());
            JsonObject settings = new JsonObject();
            for (Setting<?> setting : module.getSettings()) {
                settings.add(setting.getName(), setting.toJson());
            }
            entry.add("settings", settings);
            if (module instanceof HudModule && ((HudModule) module).isPositioned()) {
                HudModule hud = (HudModule) module;
                JsonObject position = new JsonObject();
                position.addProperty("x", hud.getX());
                position.addProperty("y", hud.getY());
                entry.add("hud", position);
            }
            moduleObjects.add(module.getName(), entry);
        }
        root.add("modules", moduleObjects);

        JsonObject panels = new JsonObject();
        for (Map.Entry<String, float[]> entry : panelPositions.entrySet()) {
            JsonArray array = new JsonArray();
            array.add(new JsonPrimitive(entry.getValue()[0]));
            array.add(new JsonPrimitive(entry.getValue()[1]));
            panels.add(entry.getKey(), array);
        }
        root.add("panels", panels);

        File directory = file.getParentFile();
        if (directory != null && !directory.isDirectory() && !directory.mkdirs()) {
            System.err.println("[Config] could not create " + directory);
            return;
        }
        File temp = new File(directory, file.getName() + ".tmp");
        try {
            try (Writer writer = new OutputStreamWriter(new FileOutputStream(temp), StandardCharsets.UTF_8)) {
                GSON.toJson(root, writer);
            }
            try {
                Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            System.err.println("[Config] save failed: " + e);
        }
    }

    public float[] getPanelPosition(String panel) {
        return panelPositions.get(panel);
    }

    public void setPanelPosition(String panel, float x, float y) {
        panelPositions.put(panel, new float[]{x, y});
    }

    private void applyDefaults() {
        for (Module module : modules.getModules()) {
            if (module.isEnabledByDefault()) {
                module.setEnabled(true);
            }
        }
    }

    private static JsonObject object(JsonObject parent, String key) {
        JsonElement element = parent.get(key);
        return element != null && element.isJsonObject() ? element.getAsJsonObject() : null;
    }

    private static Number number(JsonObject parent, String key) {
        JsonElement element = parent.get(key);
        return isNumber(element) ? element.getAsNumber() : null;
    }

    private static boolean isNumber(JsonElement element) {
        return element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber();
    }
}
