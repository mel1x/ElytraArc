package mix.elytraarc;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

public final class ElytraArcKeys {
    public static KeyMapping toggle;
    public static KeyMapping mode;
    public static KeyMapping config;

    private ElytraArcKeys() {
    }

    public static void ensureCreated() {
        if (toggle != null) return;
        @categoryType@ category = @category@;
        int unknown = InputConstants.UNKNOWN.getValue();
        toggle = new KeyMapping("key.elytraarc.toggle", unknown, category);
        mode = new KeyMapping("key.elytraarc.mode", unknown, category);
        config = new KeyMapping("key.elytraarc.config", unknown, category);
    }

    public static KeyMapping[] all() {
        ensureCreated();
        return new KeyMapping[]{toggle, mode, config};
    }
}
