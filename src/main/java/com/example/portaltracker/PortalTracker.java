package com.example.portaltracker;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lwjgl.glfw.GLFW;

@Mod("portaltracker")
public class PortalTracker {

    private static KeyMapping saveKey;
    private static KeyMapping loadKey;
    private static BlockPos savedPortal;
    private static String savedDimension;

    public PortalTracker() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(this::onClientSetup);
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(ChunkOptimizer.class);
    }

    private void onClientSetup(final FMLClientSetupEvent event) {
        saveKey = new KeyMapping(
                "key.portaltracker.save",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_P,
                "key.categories.portaltracker"
        );
        loadKey = new KeyMapping(
                "key.portaltracker.load",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_L,
                "key.categories.portaltracker"
        );

        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        bus.addListener((RegisterKeyMappingsEvent e) -> {
            e.register(saveKey);
            e.register(loadKey);
        });
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        // Save portal
        if (saveKey != null && saveKey.consumeClick()) {
            savedPortal = player.blockPosition();
            savedDimension = player.level().dimension().location().toString();
            player.displayClientMessage(Component.literal("🔖 Portal saved at " + savedPortal.toShortString() + " in " + savedDimension), false);
        }

        // Load portal
        if (loadKey != null && loadKey.consumeClick()) {
            if (savedPortal != null && savedDimension.equals(player.level().dimension().location().toString())) {
                player.teleportTo(savedPortal.getX() + 0.5, savedPortal.getY(), savedPortal.getZ() + 0.5);
                player.displayClientMessage(Component.literal("🌀 Teleported to saved portal!"), false);
            } else {
                player.displayClientMessage(Component.literal("❌ No saved portal in this dimension!"), false);
            }
        }
    }
}
