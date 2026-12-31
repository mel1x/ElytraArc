package mix.elytraarc.mixin;

import mix.elytraarc.ElytraArcManager;
import net.minecraft.client.gui.@graphics@;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(net.minecraft.client.@hudTarget@.class)
public abstract class HudMixin {
    @ModifyVariable(method = "@hudMethod@", at = @At("STORE"), ordinal = 0)
    private @graphics@ elytraarc$render(@graphics@ graphics) {
        ElytraArcManager.render(graphics);
        return graphics;
    }
}
