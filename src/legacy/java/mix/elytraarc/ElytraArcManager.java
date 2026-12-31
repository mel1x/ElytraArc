package mix.elytraarc;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;

public final class ElytraArcManager {
    private static final ElytraArcController CONTROLLER = new ElytraArcController();

    private ElytraArcManager() {
    }

    public static void tick(MinecraftClient client, KeyBinding toggleKey, KeyBinding modeKey, KeyBinding configKey) {
        if (client.world == null || client.player == null) {
            CONTROLLER.reset();
            return;
        }
        if (client.currentScreen != null) {
            return;
        }

        ElytraArcConfig cfg = ElytraArcConfig.INSTANCE;
        boolean changed = false;
        while (toggleKey != null && toggleKey.wasPressed()) {
            cfg.enabled = !cfg.enabled;
            if (!cfg.enabled) {
                CONTROLLER.reset();
            }
            changed = true;
        }
        while (modeKey != null && modeKey.wasPressed()) {
            cfg.flightMode = cfg.flightMode == ElytraArcConfig.FlightMode.STEADY
                    ? ElytraArcConfig.FlightMode.SWOOP
                    : ElytraArcConfig.FlightMode.STEADY;
            changed = true;
        }
        if (changed) {
            cfg.save();
        }
        if (configKey != null && configKey.wasPressed()) {
            client.setScreen(new ElytraArcScreen(null));
        }
    }

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        ElytraArcConfig cfg = ElytraArcConfig.INSTANCE;
        if (!cfg.enabled || client.world == null || client.player == null) {
            CONTROLLER.reset();
            return;
        }
        if (client.currentScreen != null || client.options.hudHidden) {
            return;
        }
        if (!cfg.showInThirdPerson && !client.options.getPerspective().isFirstPerson()) {
            return;
        }

        boolean gliding = client.player.@glidingCall@;
        boolean holdingFireworks = client.player.getMainHandStack().isOf(Items.FIREWORK_ROCKET)
                || client.player.getOffHandStack().isOf(Items.FIREWORK_ROCKET);
        boolean inWater = client.player.isSubmergedInWater() || client.player.isTouchingWater();
        float pitch = client.player.getPitch();
        Vec3d vel = client.player.getVelocity();
        CONTROLLER.updateFrame(gliding, holdingFireworks || inWater, pitch, vel.x, vel.y, vel.z, cfg);
        if (CONTROLLER.fadeAlpha() <= 0.002f) {
            return;
        }

        AirflowArcRenderer.render(
                context::fill,
                (s, x, y, c) -> context.drawCenteredTextWithShadow(client.textRenderer, s, x, y, c),
                context.getScaledWindowWidth(),
                context.getScaledWindowHeight(),
                cfg,
                CONTROLLER.fadeAlpha(),
                CONTROLLER.pitchError(),
                CONTROLLER.currentPitch(),
                CONTROLLER.targetPitch(),
                CONTROLLER.speedMps(),
                CONTROLLER.flowPhase(),
                cfg.flightMode == ElytraArcConfig.FlightMode.SWOOP,
                CONTROLLER.isSwoopClimbing()
        );
    }

    public static void reset(MinecraftClient client) {
        CONTROLLER.reset();
    }
}
