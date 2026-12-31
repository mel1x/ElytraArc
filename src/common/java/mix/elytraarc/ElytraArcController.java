package mix.elytraarc;

public final class ElytraArcController {
    // Vanilla cruise peaks around 0..+0.5 deg; negative pitch triggers upward-lift drag.
    private static final float CRUISE_PITCH_DEG = 0.5f;
    private static final float SWOOP_DIVE_PITCH_DEG = 38.0f;
    private static final float SWOOP_CLIMB_PITCH_DEG = -38.0f;

    private static final double TWO_PI_WRAP = Math.PI * 2.0 * 100.0;

    private long lastNanos;
    private float fadeAlpha;
    private float smoothedPitch;
    private float smoothedTargetPitch = CRUISE_PITCH_DEG;
    private float smoothedSpeedMps;
    private float flowPhase;
    private boolean swoopClimbing;

    public void reset() {
        lastNanos = 0L;
        fadeAlpha = 0.0f;
        smoothedPitch = 0.0f;
        smoothedTargetPitch = CRUISE_PITCH_DEG;
        smoothedSpeedMps = 0.0f;
        flowPhase = 0.0f;
        swoopClimbing = false;
    }

    public void updateFrame(boolean gliding, boolean holdingFireworks, float pitchDeg, double vx, double vy, double vz) {
        updateFrame(gliding, holdingFireworks, pitchDeg, vx, vy, vz, ElytraArcConfig.INSTANCE);
    }

    public void updateFrame(boolean gliding, boolean holdingFireworks, float pitchDeg, double vx, double vy, double vz, ElytraArcConfig cfg) {
        long now = System.nanoTime();
        double dt = lastNanos == 0L ? (1.0 / 60.0) : (now - lastNanos) * 1e-9;
        lastNanos = now;
        if (dt < 0.0) dt = 0.0;
        if (dt > 0.1) dt = 0.1;

        updateStep(dt, gliding, holdingFireworks, pitchDeg, vx, vy, vz, cfg);
    }

    public void updateStep(double dt, boolean gliding, boolean holdingFireworks, float pitchDeg, double vx, double vy, double vz, ElytraArcConfig cfg) {
        if (dt < 0.0) dt = 0.0;
        if (dt > 0.1) dt = 0.1;

        boolean shouldShow = gliding && !holdingFireworks;
        float fadeTarget = shouldShow ? 1.0f : 0.0f;
        double fadeTau = shouldShow ? 0.10 : 0.12;
        float fadeFactor = (float) (1.0 - Math.exp(-dt / fadeTau));
        boolean wasHidden = fadeAlpha <= 0.001f;

        if (!gliding) {
            swoopClimbing = false;
            fadeAlpha += (fadeTarget - fadeAlpha) * fadeFactor;
            if (fadeAlpha < 0.002f) {
                fadeAlpha = 0.0f;
            }
            return;
        }

        double horizSpeed = Math.hypot(vx, vz);
        double totalSpeed = Math.sqrt(vx * vx + vy * vy + vz * vz);
        float targetPitch = computeTargetPitch(cfg, horizSpeed, totalSpeed, vy);
        float speedMps = (float) (horizSpeed * 20.0);

        if (wasHidden && shouldShow) {
            smoothedPitch = pitchDeg;
            smoothedTargetPitch = targetPitch;
            smoothedSpeedMps = speedMps;
        } else {
            float pitchFactor = (float) (1.0 - Math.exp(-dt / 0.040));
            double targetTau = cfg.flightMode == ElytraArcConfig.FlightMode.SWOOP ? 0.18 : 0.14;
            float targetFactor = (float) (1.0 - Math.exp(-dt / targetTau));
            float speedFactor = (float) (1.0 - Math.exp(-dt / 0.12));

            smoothedPitch += (pitchDeg - smoothedPitch) * pitchFactor;
            smoothedTargetPitch += (targetPitch - smoothedTargetPitch) * targetFactor;
            smoothedSpeedMps += (speedMps - smoothedSpeedMps) * speedFactor;
        }

        double nextPhase = flowPhase + dt * (2.6 + Math.min(60.0, smoothedSpeedMps) * 0.14);
        if (nextPhase >= TWO_PI_WRAP) {
            nextPhase %= TWO_PI_WRAP;
        }
        flowPhase = (float) nextPhase;

        fadeAlpha += (fadeTarget - fadeAlpha) * fadeFactor;
        if (shouldShow && fadeAlpha > 0.998f) {
            fadeAlpha = 1.0f;
        } else if (!shouldShow && fadeAlpha < 0.002f) {
            fadeAlpha = 0.0f;
        }
    }

    private float computeTargetPitch(ElytraArcConfig cfg, double horizSpeed, double totalSpeed, double vy) {
        if (cfg.flightMode == ElytraArcConfig.FlightMode.SWOOP) {
            if (!swoopClimbing && (horizSpeed >= 2.15 || totalSpeed >= 2.25)) {
                swoopClimbing = true;
            } else if (swoopClimbing && (horizSpeed <= 0.62 || (vy < 0.02 && horizSpeed <= 0.78))) {
                swoopClimbing = false;
            }
            return swoopClimbing ? SWOOP_CLIMB_PITCH_DEG : SWOOP_DIVE_PITCH_DEG;
        }

        swoopClimbing = false;
        float target = CRUISE_PITCH_DEG;
        if (cfg.dynamicSpeedAssist) {
            if (horizSpeed < 1.30) {
                double t = clamp((1.30 - horizSpeed) / 0.90, 0.0, 1.0);
                target += (float) (15.5 * Math.pow(t, 1.3));
            } else if (horizSpeed > 1.72) {
                double t = clamp((horizSpeed - 1.72) / 0.95, 0.0, 1.0);
                target -= (float) (22.5 * Math.pow(t, 1.15));
            }
        }
        return target;
    }

    public float fadeAlpha() {
        return fadeAlpha;
    }

    public float pitchError() {
        return smoothedPitch - smoothedTargetPitch;
    }

    public float currentPitch() {
        return smoothedPitch;
    }

    public float targetPitch() {
        return smoothedTargetPitch;
    }

    public float speedMps() {
        return smoothedSpeedMps;
    }

    public float flowPhase() {
        return flowPhase;
    }

    public boolean isSwoopClimbing() {
        return swoopClimbing;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
