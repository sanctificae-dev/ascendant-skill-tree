package com.ascendtree.client;

import com.ascendtree.AscendTree;
import com.ascendtree.Network;
import com.ascendtree.SkillData;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

public final class ClientEvents {
    static final KeyMapping OPEN = new KeyMapping("key.ascendtree.open",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.ascendtree");

    @EventBusSubscriber(modid = AscendTree.ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    static final class ModBus {
        @SubscribeEvent
        static void keys(RegisterKeyMappingsEvent event) {
            event.register(OPEN);
        }
    }

    @EventBusSubscriber(modid = AscendTree.ID, value = Dist.CLIENT)
    static final class GameBus {
        @SubscribeEvent
        static void tick(ClientTickEvent.Post event) {
            Minecraft mc = Minecraft.getInstance();
            while (OPEN.consumeClick()) {
                if (mc.player != null && mc.screen == null) mc.setScreen(new SkillScreen());
            }
        }

        @SubscribeEvent
        static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
            Network.clientData = new SkillData();
        }
    }
}
