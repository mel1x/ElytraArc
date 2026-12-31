package mix.elytraarc.mixin;

import mix.elytraarc.ElytraArcManager;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.Minecraft.class)
public abstract class ClientMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void elytraarc$tick(CallbackInfo ci) {
        ElytraArcManager.tick(Minecraft.getInstance());
    }
}
