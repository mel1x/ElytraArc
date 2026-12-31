package mix.elytraarc;

import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = "elytraarc", dist = Dist.CLIENT)
public final class ElytraArc {
    public ElytraArc(IEventBus bus) {
        ElytraArcConfig.INSTANCE.load();
        bus.addListener(ElytraArc::registerKeys);
        ModLoadingContext.get().registerExtensionPoint(IConfigScreenFactory.class,
                () -> (container, parent) -> new ElytraArcScreen(parent));
    }

    private static void registerKeys(RegisterKeyMappingsEvent event) {
        for (KeyMapping mapping : ElytraArcKeys.all()) {
            event.register(mapping);
        }
    }
}
