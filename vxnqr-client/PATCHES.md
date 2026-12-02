# Vanilla source patches (MCP 9.19 / 1.8.9, MCP names)

Seven one-line additions in three vanilla classes. Every hook is a static call into
`client.core.Hooks`, which does nothing until the client has started.

The surrounding lines below are what stock MCP 9.19 sources look like. If your copy differs
(a fork or an edited workspace), find the same spot by its role, not by line number.

---

## 1. `net/minecraft/client/Minecraft.java`

### 1a. Start: last statement of `startGame()`

```java
        this.renderGlobal.makeEntityOutlineShader();
        client.core.Hooks.onStart();          // <-- add
    }
```

It must be the last statement: it needs `gameSettings`, `fontRendererObj` and `entityRenderer`.

### 1b. Shutdown: first statement of `shutdownMinecraftApplet()`

```java
    public void shutdownMinecraftApplet()
    {
        client.core.Hooks.onShutdown();       // <-- add
        try
        {
```

Optional: `Client.start()` also registers a JVM shutdown hook that saves the config.
This patch just saves earlier and more reliably.

### 1c. Tick: first statement of `runTick()`

```java
    public void runTick() throws IOException
    {
        client.core.Hooks.onTick();           // <-- add
        if (this.rightClickDelayTimer > 0)
        {
            --this.rightClickDelayTimer;
        }
```

### 1d. Mouse: in the `while (Mouse.next())` loop inside `runTick()`

```java
            while (Mouse.next())
            {
                int i = Mouse.getEventButton();
                KeyBinding.setKeyBindState(i - 100, Mouse.getEventButtonState());
                client.core.Hooks.onMouse(i, Mouse.getEventButtonState());   // <-- add
```

### 1e. Keyboard: in the `while (Keyboard.next())` loop inside `runTick()`

```java
        while (Keyboard.next())
        {
            int k = Keyboard.getEventKey() == 0 ? Keyboard.getEventCharacter() + 256 : Keyboard.getEventKey();
            KeyBinding.setKeyBindState(k, Keyboard.getEventKeyState());
            client.core.Hooks.onKey(k, Keyboard.getEventKeyState());          // <-- add
```

`Hooks.onKey` ignores releases and ignores keys while any screen is open, so it is safe to
place here instead of deep inside the `currentScreen == null` branch.

---

## 2. `net/minecraft/client/gui/GuiIngame.java`, in `renderGameOverlay(float partialTicks)`

### 2a. HUD: last statement of the method

```java
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableLighting();
        GlStateManager.enableAlpha();
        client.core.Hooks.onRender2D(partialTicks);   // <-- add
    }
```

### 2b. Crosshair: extend the existing crosshair condition

```java
        if (this.showCrosshair() && !client.core.Hooks.drawCustomCrosshair())   // <-- change this line
        {
            GlStateManager.tryBlendFuncSeparate(775, 769, 1, 0);
            GlStateManager.enableAlpha();
            this.drawTexturedModalRect(i / 2 - 7, j / 2 - 7, 0, 0, 16, 16);
        }
```

`showCrosshair()` runs first, so the custom crosshair appears only where vanilla would draw its
own (first person, F3 closed, spectator looking at something).

---

## Nothing else

- No access transformer: the blur reaches the private `EntityRenderer#loadShader` by reflection
  and falls back to no blur if it can't find it.
- No extra libraries: Gson and LWJGL 2.9.x already ship with 1.8.9.
