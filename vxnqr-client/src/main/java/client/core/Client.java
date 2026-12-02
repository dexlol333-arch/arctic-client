package client.core;

import client.core.config.ConfigManager;
import client.core.event.EventBus;
import client.module.ModuleManager;
import client.util.CpsCounter;
import client.util.TargetTracker;
import net.minecraft.client.Minecraft;

import java.io.File;

/**
 * Client entry point. Started once from the end of Minecraft#startGame (see PATCHES.md),
 * stopped from Minecraft#shutdownMinecraftApplet or, as a fallback, from a JVM shutdown hook.
 */
public final class Client {

    public static final Client INSTANCE = new Client();
    public static final String NAME = "VXNQR";
    public static final String VERSION = "1.0";

    private EventBus eventBus;
    private ModuleManager moduleManager;
    private ConfigManager configManager;
    private CpsCounter cpsCounter;
    private TargetTracker targetTracker;

    private volatile boolean started;
    private boolean stopped;

    private Client() {
    }

    public void start() {
        if (started) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        File directory = new File(mc.mcDataDir, NAME.toLowerCase());

        eventBus = new EventBus();
        cpsCounter = new CpsCounter();
        targetTracker = new TargetTracker();
        eventBus.register(cpsCounter);
        eventBus.register(targetTracker);

        moduleManager = new ModuleManager();
        moduleManager.registerDefaults();

        configManager = new ConfigManager(new File(directory, "config.json"), moduleManager);
        // started must be true before load(): enabling modules registers them on the bus.
        started = true;
        configManager.load();

        Runtime.getRuntime().addShutdownHook(new Thread(this::stop, NAME + "-config-save"));
        System.out.println("[" + NAME + "] started, " + moduleManager.getModules().size() + " modules");
    }

    public synchronized void stop() {
        if (!started || stopped) {
            return;
        }
        stopped = true;
        configManager.save();
    }

    public boolean isStarted() {
        return started;
    }

    public EventBus getEventBus() {
        return eventBus;
    }

    public ModuleManager getModuleManager() {
        return moduleManager;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public CpsCounter getCpsCounter() {
        return cpsCounter;
    }

    public TargetTracker getTargetTracker() {
        return targetTracker;
    }
}
