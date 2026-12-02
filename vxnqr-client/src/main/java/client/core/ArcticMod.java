package client.core;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

/** Forge entry point. Starts the client once the game has its settings, font and renderer. */
@Mod(modid = ArcticMod.MOD_ID, name = "Arctic Client", version = Client.VERSION,
        clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public final class ArcticMod {

    public static final String MOD_ID = "arcticclient";

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        Hooks.onStart();
        ForgeEventBridge bridge = new ForgeEventBridge();
        // In 1.8.9 tick/input events may still go through the FML bus; Forge ignores a duplicate registration.
        MinecraftForge.EVENT_BUS.register(bridge);
        FMLCommonHandler.instance().bus().register(bridge);
    }
}
