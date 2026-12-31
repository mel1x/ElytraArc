package mix.elytraarc;

import java.util.Locale;

public final class AirflowArcRenderer {
    private static final int LINE_RGB = 0xFFFFFF;

    @FunctionalInterface
    public interface PixelPlotter {
        void fill(int x1, int y1, int x2, int y2, int argb);
    }

    @FunctionalInterface
    public interface TextPlotter {
        void drawCentered(String text, int cx, int y, int argb);
    }

    private AirflowArcRenderer() {
    }

    public static void render(
            PixelPlotter pixels,
            TextPlotter text,
            int guiWidth,
            int guiHeight,
            ElytraArcConfig cfg,
            float fadeAlpha,
            float pitchErrorDeg,
            float currentPitchDeg,
            float targetPitchDeg,
            float speedMps,
            float flowPhase,
            boolean swoopMode,
            boolean swoopClimbing
    ) {
        if (fadeAlpha <= 0.002f) return;

        // Exact vanilla crosshair center pixel
        int cx = ((guiWidth - 15) / 2) + 7;
        int cy = ((guiHeight - 15) / 2) + 7;

        renderHorizonFlow(pixels, cx, cy, cfg, fadeAlpha, pitchErrorDeg, flowPhase);

        if (cfg.showMetrics && text != null && fadeAlpha > 0.05f) {
            int alpha = clampAlpha(fadeAlpha * (cfg.opacity / 100.0) * 0.85 * 255.0);
            if (alpha >= 8) {
                int labelY = cy + 16;
                String readout = swoopMode
                        ? (swoopClimbing ? "▲ " : "▼ ") + String.format(Locale.ROOT, "%+.0f° → %+.0f°", currentPitchDeg, targetPitchDeg)
                        : String.format(Locale.ROOT, "%+.1f° · %.0f m/s", currentPitchDeg, speedMps);
                text.drawCentered(readout, cx, labelY, (alpha << 24) | LINE_RGB);
            }
        }
    }

    public static void renderPreview(
            PixelPlotter pixels,
            double cx,
            double cy,
            ElytraArcConfig cfg,
            float pitchErrorDeg,
            float flowPhase
    ) {
        int icx = (int) Math.floor(cx);
        int icy = (int) Math.floor(cy);
        int crossColor = 0xE0FFFFFF;
        pixels.fill(icx - 4, icy, icx + 5, icy + 1, crossColor);
        pixels.fill(icx, icy - 4, icx + 1, icy, crossColor);
        pixels.fill(icx, icy + 1, icx + 1, icy + 5, crossColor);

        renderHorizonFlow(pixels, icx, icy, cfg, 1.0f, pitchErrorDeg, flowPhase);
    }

    private static void renderHorizonFlow(
            PixelPlotter pixels,
            int cx,
            int cy,
            ElytraArcConfig cfg,
            float fadeAlpha,
            float pitchErrorDeg,
            float flowPhase
    ) {
        // Vertical offset relative to crosshair: positive pitchError = diving (optimal is ABOVE -> -y)
        double maxOffset = 46.0;
        double offsetY = -Math.max(-maxOffset, Math.min(maxOffset, pitchErrorDeg * 1.35));
        int y = cy + (int) Math.round(offsetY);

        int gap = 8;
        int len = Math.max(12, Math.min(48, cfg.arcRadius + 2));
        int thickness = cfg.lineThickness >= 1.8f ? 2 : 1;

        double opacityScale = fadeAlpha * (cfg.opacity / 100.0);
        double peakAlpha = 235.0 * opacityScale;
        double shadowPeak = 85.0 * opacityScale;

        for (int i = 0; i < len; i++) {
            double t = len <= 1 ? 0.0 : i / (double) (len - 1);
            double fade = Math.pow(1.0 - t, 1.35);

            double shimmer = cfg.airflowAnimation
                    ? (0.90 + 0.10 * Math.sin(t * 5.0 - flowPhase))
                    : 1.0;

            int a = clampAlpha(peakAlpha * fade * shimmer);
            if (a < 3) continue;

            int sa = clampAlpha(shadowPeak * fade);
            int lx = cx - gap - i;
            int rx = cx + gap + i;

            int lineCol = (a << 24) | LINE_RGB;
            if (sa >= 3) {
                int shCol = sa << 24;
                pixels.fill(lx, y + thickness, lx + 1, y + thickness + 1, shCol);
                pixels.fill(rx, y + thickness, rx + 1, y + thickness + 1, shCol);
            }

            pixels.fill(lx, y, lx + 1, y + thickness, lineCol);
            pixels.fill(rx, y, rx + 1, y + thickness, lineCol);
        }
    }

    private static int clampAlpha(double v) {
        if (v <= 0.0) return 0;
        if (v >= 255.0) return 255;
        return (int) Math.round(v);
    }
}
