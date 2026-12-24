package com.day.betterexperience.client.hivetracker;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.event.world.WorldEvent;

import org.lwjgl.input.Keyboard;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Call once from client initialization. The tracker only needs Forge, Minecraft and the hive block at runtime. */
@SideOnly(Side.CLIENT)
public final class HiveTracker {

    private static final String CATEGORY = "key.categories.hivetracker";

    private final Minecraft mc = Minecraft.getMinecraft();
    private final KeyBinding toggle = new KeyBinding("key.hivetracker.toggle", Keyboard.KEY_LBRACKET, CATEGORY);
    private final KeyBinding settings = new KeyBinding("key.hivetracker.settings", Keyboard.KEY_RBRACKET, CATEGORY);
    private final HiveSettings options = new HiveSettings();
    private final Block hiveBlock;
    // Keep only coordinates while disabled so the first key press also covers chunks received before it.
    private final Set<ChunkCoordIntPair> loaded = new HashSet<>();
    private HiveScanner scanner;

    private HiveTracker(Block hiveBlock) {
        this.hiveBlock = hiveBlock;
    }

    public static void register() {
        Block block = GameRegistry.findBlock("Forestry", "beehives");
        if (block == null) return;

        HiveTracker tracker = new HiveTracker(block);
        ClientRegistry.registerKeyBinding(tracker.toggle);
        ClientRegistry.registerKeyBinding(tracker.settings);
        FMLCommonHandler.instance()
            .bus()
            .register(tracker);
        MinecraftForge.EVENT_BUS.register(tracker);
    }

    @SubscribeEvent
    public void onChunkLoad(ChunkEvent.Load event) {
        if (event.world != mc.theWorld) return;
        ChunkCoordIntPair pos = event.getChunk()
            .getChunkCoordIntPair();
        loaded.add(pos);
        // ChunkProviderClient posts Load before the network handler fills the block sections.
        if (scanner != null) scanner.queue(pos);
    }

    @SubscribeEvent
    public void onChunkUnload(ChunkEvent.Unload event) {
        if (event.world != mc.theWorld) return;
        ChunkCoordIntPair pos = event.getChunk()
            .getChunkCoordIntPair();
        loaded.remove(pos);
        if (scanner != null) scanner.remove(pos);
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (event.world != mc.theWorld) return;
        loaded.clear();
        scanner = null;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || mc.theWorld == null || mc.thePlayer == null) return;

        if (mc.currentScreen == null) {
            if (toggle.isPressed()) {
                scanner = scanner == null ? new HiveScanner(hiveBlock, loaded, mc.thePlayer) : null;
            }
            if (settings.isPressed()) {
                mc.displayGuiScreen(new HiveSettingsScreen(options, hiveBlock, toggle));
            }
        }
        if (scanner != null && !mc.isGamePaused()) scanner.tick(mc.theWorld, mc.thePlayer, options);
    }

    private boolean showOverlay() {
        return scanner != null && mc.thePlayer != null && mc.currentScreen == null && !mc.gameSettings.hideGUI;
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        if (showOverlay()) HiveOverlay.drawMarkers(mc, scanner.matches, options.nearestOnly);
    }

    @SubscribeEvent
    public void onRenderHud(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL || !showOverlay()) return;
        HiveOverlay.drawHud(mc, event.resolution, scanner, options, settings);
    }
}
