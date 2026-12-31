package mix.elytraarc;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.@graphics@;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public final class ElytraArcManager {
    private static final ElytraArcController CONTROLLER = new ElytraArcController();

    private ElytraArcManager() {
    }

    public static void tick(Minecraft mc) {
        if (mc.level == null || mc.player == null) {
            CONTROLLER.reset();
            return;
        }
        ElytraArcKeys.ensureCreated();
        if (mc.@screen@ != null) {
            return;
        }

        ElytraArcConfig cfg = ElytraArcConfig.INSTANCE;
        boolean changed = false;
        while (ElytraArcKeys.toggle.consumeClick()) {
            cfg.enabled = !cfg.enabled;
            if (!cfg.enabled) {
                CONTROLLER.reset();
            }
            changed = true;
        }
        while (ElytraArcKeys.mode.consumeClick()) {
            cfg.flightMode = cfg.flightMode == ElytraArcConfig.FlightMode.STEADY
                    ? ElytraArcConfig.FlightMode.SWOOP
                    : ElytraArcConfig.FlightMode.STEADY;
            changed = true;
        }
        if (changed) {
            cfg.save();
        }
        if (ElytraArcKeys.config.consumeClick()) {
            mc.@gui@setScreen(new ElytraArcScreen(null));
        }
    }

    public static void render(@graphics@ g) {
        Minecraft mc = Minecraft.getInstance();
        ElytraArcConfig cfg = ElytraArcConfig.INSTANCE;
        if (!cfg.enabled || mc.level == null || mc.player == null) {
            CONTROLLER.reset();
            return;
        }
        if (mc.@screen@ != null || @hudHidden@) {
            return;
        }
        if (!cfg.showInThirdPerson && !mc.options.getCameraType().isFirstPerson()) {
            return;
        }

        boolean gliding = mc.player.isFallFlying();
        boolean holdingFireworks = mc.player.getMainHandItem().is(Items.FIREWORK_ROCKET)
                || mc.player.getOffhandItem().is(Items.FIREWORK_ROCKET);
        boolean inWater = mc.player.isUnderWater() || mc.player.isInWater();
        float pitch = mc.player.getXRot();
        Vec3 vel = mc.player.getDeltaMovement();
        CONTROLLER.updateFrame(gliding, holdingFireworks || inWater, pitch, vel.x, vel.y, vel.z, cfg);
        if (CONTROLLER.fadeAlpha() <= 0.002f) {
            return;
        }

        AirflowArcRenderer.render(
                g::fill,
                (s, x, y, c) -> g.@text@(mc.font, s, x, y, c),
                g.guiWidth(),
                g.guiHeight(),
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

    public static void reset() {
        CONTROLLER.reset();
    }
}
