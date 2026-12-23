package me.andrew.healthindicators;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class HealthIndicatorsMod implements ModInitializer {
    public static final String MOD_ID = "healthindicators";

    public static final String CONFIG_FILE = "healthindicators.json";

    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

    public static final KeyMapping RENDERING_ENABLED_KEY_BINDING = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key." + MOD_ID + ".renderingEnabled",
            InputConstants.Type.KEYBOARD,
            InputConstants.UNKNOWN.getValue(),
            CATEGORY
    ));
    public static final KeyMapping HEART_STACKING_ENABLED_KEY_BINDING = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key." + MOD_ID + ".heartStackingEnabled",
            InputConstants.Type.KEYBOARD,
            InputConstants.UNKNOWN.getValue(),
            CATEGORY
    ));
    public static final KeyMapping INCREASE_HEART_OFFSET_KEY_BINDING = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key." + MOD_ID + ".increaseHeartOffset",
            InputConstants.Type.KEYBOARD,
            InputConstants.UNKNOWN.getValue(),
            CATEGORY
    ));
    public static final KeyMapping DECREASE_HEART_OFFSET_KEY_BINDING = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key." + MOD_ID + ".decreaseHeartOffset",
            InputConstants.Type.KEYBOARD,
            InputConstants.UNKNOWN.getValue(),
            CATEGORY
    ));

    @Override
    public void onInitialize() {
        Config.load();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (RENDERING_ENABLED_KEY_BINDING.consumeClick()) {
                Config.setRenderingEnabled(!Config.getRenderingEnabled());
                if (client.player != null) {
                    client.player.sendOverlayMessage(Component.literal((Config.getRenderingEnabled() ? "Enabled" : "Disabled") + " Health Indicators"));
                }
            }

            while (HEART_STACKING_ENABLED_KEY_BINDING.consumeClick()) {
                Config.setHeartStackingEnabled(!Config.getHeartStackingEnabled());
                if (client.player != null) {
                    client.player.sendOverlayMessage(Component.literal((Config.getHeartStackingEnabled() ? "Enabled" : "Disabled") + " Heart Stacking"));
                }
            }

            while (INCREASE_HEART_OFFSET_KEY_BINDING.consumeClick()) {
                Config.setHeartOffset(Config.getHeartOffset() + 1);
                if (client.player != null) {
                    client.player.sendOverlayMessage(Component.literal("Set heart offset to " + Config.getHeartOffset()));
                }
            }

            while (DECREASE_HEART_OFFSET_KEY_BINDING.consumeClick()) {
                Config.setHeartOffset(Config.getHeartOffset() - 1);
                if (client.player != null) {
                    client.player.sendOverlayMessage(Component.literal("Set heart offset to " + Config.getHeartOffset()));
                }
            }
        });
    }
}
