package com.orange;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class OrangeClient implements ClientModInitializer {
    public static KeyMapping menuKey;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("orangeclient", "main"));
        menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.orangeclient.menu", InputConstants.Type.KEYBOARD, InputConstants.KEY_RSHIFT, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                client.gui.setScreen(new MenuScreen());
            }
        });

        // Active module list, top right of the game screen
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("orangeclient", "modules"), (graphics, delta) -> {
            var font = Minecraft.getInstance().font;
            int y = 4;
            for (Module m : Module.ALL) {
                if (!m.enabled) continue;
                int x = graphics.guiWidth() - font.width(m.name) - 6;
                graphics.fill(x - 3, y - 2, graphics.guiWidth(), y + 10, 0x90000000);
                graphics.text(font, m.name, x, y, 0xFFFF9A1F, true);
                y += 12;
            }
        });
    }
}
