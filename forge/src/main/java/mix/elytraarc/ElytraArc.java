package mix.elytraarc;

import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod("elytraarc")
public final class ElytraArc {
    public ElytraArc(@context@) {
        if (FMLEnvironment.dist != Dist.CLIENT) return;
        @contextInit@
        ElytraArcConfig.INSTANCE.load();
        @bus@.addListener(ElytraArc::registerKeys);
        @extensions@.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new ElytraArcScreen(parent)));
    }

    private static void registerKeys(RegisterKeyMappingsEvent event) {
        for (KeyMapping mapping : ElytraArcKeys.all()) {
            event.register(mapping);
        }
    }
}
