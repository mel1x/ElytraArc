package mix.elytraarc.mixin;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import mix.elytraarc.ElytraArcKeys;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public class OptionsMixin {
    @Mutable
    @Shadow
    public KeyMapping[] keyMappings;

    @Inject(method = "load", at = @At("HEAD"))
    private void elytraarc$onLoad(CallbackInfo ci) {
        elytraarc$ensureKeyMappings();
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void elytraarc$onInitTail(Minecraft client, File optionsFile, CallbackInfo ci) {
        elytraarc$ensureKeyMappings();
    }

    private void elytraarc$ensureKeyMappings() {
        if (this.keyMappings == null) {
            return;
        }
        KeyMapping[] extras = ElytraArcKeys.all();
        List<KeyMapping> merged = new ArrayList<>(Arrays.asList(this.keyMappings));
        boolean changed = false;
        for (KeyMapping extra : extras) {
            boolean found = false;
            for (KeyMapping existing : merged) {
                if (existing == extra) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                merged.add(extra);
                changed = true;
            }
        }
        if (changed) {
            this.keyMappings = merged.toArray(new KeyMapping[0]);
        }
    }
}
