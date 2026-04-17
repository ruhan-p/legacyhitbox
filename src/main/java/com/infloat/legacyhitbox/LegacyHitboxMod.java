package com.infloat.legacyhitbox;

import com.infloat.legacyhitbox.gui.HitboxConfigScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.legacyfabric.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.legacyfabric.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class LegacyHitboxMod implements ClientModInitializer {

    public static final String MOD_ID = "legacyhitbox";

    private static KeyBinding openConfigKey;

    @Override
    public void onInitializeClient() {
        HitboxConfig.getInstance().load();

        openConfigKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.legacyhitbox.openConfig",
                Keyboard.KEY_H,
                "category.legacyhitbox"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openConfigKey.wasPressed()) {
                client.setScreen(new HitboxConfigScreen(client.currentScreen));
            }
        });
    }
}
