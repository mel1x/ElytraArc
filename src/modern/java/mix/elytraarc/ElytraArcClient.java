package mix.elytraarc;

import net.fabricmc.api.ClientModInitializer;

public final class ElytraArcClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ElytraArcConfig.INSTANCE.load();
        ElytraArcKeys.ensureCreated();
    }
}
