package mix.elytraarc;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

public final class ElytraArcClient implements ClientModInitializer {
    public static KeyBinding TOGGLE_KEY;
    public static KeyBinding MODE_KEY;
    public static KeyBinding CONFIG_KEY;

    @Override
    public void onInitializeClient() {
        ElytraArcConfig.INSTANCE.load();

        int unknown = InputUtil.UNKNOWN_KEY.getCode();
        TOGGLE_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.elytraarc.toggle", InputUtil.Type.KEYSYM, unknown, "key.categories.elytraarc"));
        MODE_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.elytraarc.mode", InputUtil.Type.KEYSYM, unknown, "key.categories.elytraarc"));
        CONFIG_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.elytraarc.config", InputUtil.Type.KEYSYM, unknown, "key.categories.elytraarc"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> ElytraArcManager.tick(client, TOGGLE_KEY, MODE_KEY, CONFIG_KEY));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ElytraArcManager.reset(client));
        ClientLifecycleEvents.CLIENT_STOPPING.register(ElytraArcManager::reset);
    }
}
