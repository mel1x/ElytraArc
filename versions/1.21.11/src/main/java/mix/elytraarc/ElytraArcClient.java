package mix.elytraarc;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;

public final class ElytraArcClient implements ClientModInitializer {
    private static final String MODID = "elytraarc";
    public static KeyBinding TOGGLE_KEY;
    public static KeyBinding MODE_KEY;
    public static KeyBinding CONFIG_KEY;

    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of(MODID, "main"));

    @Override
    public void onInitializeClient() {
        ElytraArcConfig.INSTANCE.load();

        int unknown = InputUtil.UNKNOWN_KEY.getCode();
        TOGGLE_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.elytraarc.toggle", InputUtil.Type.KEYSYM, unknown, CATEGORY));
        MODE_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.elytraarc.mode", InputUtil.Type.KEYSYM, unknown, CATEGORY));
        CONFIG_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.elytraarc.config", InputUtil.Type.KEYSYM, unknown, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(client -> ElytraArcManager.tick(client, TOGGLE_KEY, MODE_KEY, CONFIG_KEY));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ElytraArcManager.reset(client));
        ClientLifecycleEvents.CLIENT_STOPPING.register(ElytraArcManager::reset);
    }
}
