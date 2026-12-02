# VXNQR client base for Minecraft 1.8.9 (MCP 9.19)

A modular client base: event bus, module system with settings (toggles, sliders, modes,
keybinds), atomic JSON config, a rounded glass ClickGUI with world blur, and a draggable HUD.

## Package layout

```
client/
  core/
    Client.java              entry point: wires the bus, modules and config
    Hooks.java               the only class vanilla calls (see PATCHES.md)
    config/ConfigManager     JSON: modules, keys, settings, HUD + panel positions
    event/                   EventBus, @Subscribe, Event
    event/events/            TickEvent, Render2DEvent, KeyEvent, MouseEvent
  module/
    Module, HudModule, Category, ModuleManager
    setting/                 Setting, BooleanSetting, NumberSetting, ModeSetting
    impl/movement/           ToggleSprint
    impl/render/             Fullbright, Crosshair
    impl/hud/                Watermark, ArrayList, Info (FPS/CPS/Ping), ArmorHUD, PotionHUD, TargetHUD
    impl/client/             ClickGUI (theme, blur, RSHIFT)
  ui/
    Theme, Glass             palette + glass panel primitive
    clickgui/                ClickGuiScreen, Panel, ModuleButton, component/*
    hud/HudEditorScreen      drag/snap editor
  util/
    RenderUtil, ColorUtil, Animation, BlurUtil, CpsCounter, TargetTracker
```

## IntelliJ setup

1. Open your MCP 9.19 Gradle project (the one that already runs vanilla 1.8.9 from source).
2. Copy the `client/` folder into the same source root as `net/minecraft/`
   (usually `src/main/java/`).
3. Apply the edits in `PATCHES.md` (Minecraft.java, GuiIngame.java).
4. Project Structure, then Project: SDK **Java 8**, language level **8**. LWJGL 2 on 1.8.9 needs Java 8.
5. Build, then Rebuild Project. Run the existing client run configuration (main class `Start`, natives on
   `-Djava.library.path`, the same as before).
6. In game: **Right Shift** opens the ClickGUI. "Edit HUD" at the bottom opens the HUD editor.

The config is written to `<mcDataDir>/vxnqr/config.json` (the `jars/` or run directory of your workspace).
A config that can't be parsed is renamed to `config.json.broken` and defaults are used.

## ClickGUI controls

| Where | Action |
|---|---|
| Panel header | Left drag: move. Right click: collapse. |
| Module row | Left click: toggle. Right click: settings. Hover: description. |
| Slider | Click or drag |
| Mode | Left click: next mode. Right click: previous mode. |
| Bind | Click, then press a key. ESC cancels. DELETE/BACKSPACE unbinds. |
| Mouse wheel | Scroll all panels |
| ESC / Right Shift | Close (saves config) |

HUD editor: drag elements, snapping to edges and centre lines; hold SHIFT for free placement.

## Adding a module

```java
public final class MyModule extends Module {
    private final NumberSetting amount = add(new NumberSetting("Amount", 5, 0, 10, 0.5));
    private final ModeSetting mode = add(new ModeSetting("Mode", "A", "A", "B"));

    public MyModule() {
        super("MyModule", "What it does.", Category.RENDER, Keyboard.KEY_NONE, false);
        amount.setVisibility(() -> mode.is("A"));   // hide a setting by condition
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (mc.thePlayer == null) return;
        // ...
    }
}
```

Register it in `ModuleManager.registerDefaults()`. Listeners are subscribed only while the module is enabled.
A HUD element extends `HudModule` instead, implements `render(...)` and `defaultPosition(...)`, and sets
`width`/`height` every frame.

The event bus dispatches by exact class. Add new events by subclassing `Event` and posting
them from a new `Hooks` method.
