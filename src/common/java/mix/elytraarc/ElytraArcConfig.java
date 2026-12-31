package mix.elytraarc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ElytraArcConfig {
    public static final ElytraArcConfig INSTANCE = new ElytraArcConfig();

    public static final boolean DEF_ENABLED = true;
    public static final FlightMode DEF_FLIGHT_MODE = FlightMode.STEADY;
    public static final boolean DEF_DYNAMIC_SPEED_ASSIST = true;
    public static final int DEF_ARC_RADIUS = 22;
    public static final float DEF_LINE_THICKNESS = 1.2f;
    public static final int DEF_OPACITY = 85;
    public static final boolean DEF_AIRFLOW_ANIMATION = true;
    public static final boolean DEF_SHOW_IN_THIRD_PERSON = false;
    public static final boolean DEF_SHOW_METRICS = false;

    private static final Logger LOGGER = LoggerFactory.getLogger("elytraarc");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("elytraarc.json");

    public enum FlightMode {
        STEADY,
        SWOOP
    }

    public boolean enabled = DEF_ENABLED;
    public FlightMode flightMode = DEF_FLIGHT_MODE;
    public boolean dynamicSpeedAssist = DEF_DYNAMIC_SPEED_ASSIST;
    public int arcRadius = DEF_ARC_RADIUS;
    public float lineThickness = DEF_LINE_THICKNESS;
    public int opacity = DEF_OPACITY;
    public boolean airflowAnimation = DEF_AIRFLOW_ANIMATION;
    public boolean showInThirdPerson = DEF_SHOW_IN_THIRD_PERSON;
    public boolean showMetrics = DEF_SHOW_METRICS;

    public void load() {
        if (!Files.exists(PATH)) {
            save();
            return;
        }

        try (Reader reader = Files.newBufferedReader(PATH)) {
            ElytraArcConfig loaded = GSON.fromJson(reader, ElytraArcConfig.class);
            if (loaded != null) {
                copyFrom(loaded);
            }
        } catch (Exception exception) {
            LOGGER.warn("Failed to load config from {}", PATH, exception);
        }
        clamp();
    }

    public void save() {
        clamp();
        try {
            Files.createDirectories(PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(PATH)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException exception) {
            LOGGER.warn("Failed to save config to {}", PATH, exception);
        }
    }

    public void clamp() {
        if (flightMode == null) {
            flightMode = DEF_FLIGHT_MODE;
        }
        arcRadius = Math.max(14, Math.min(44, arcRadius));
        lineThickness = Math.max(0.8f, Math.min(2.5f, lineThickness));
        lineThickness = Math.round(lineThickness * 10.0f) / 10.0f;
        opacity = Math.max(20, Math.min(100, opacity));
    }

    private void copyFrom(ElytraArcConfig other) {
        enabled = other.enabled;
        flightMode = other.flightMode != null ? other.flightMode : DEF_FLIGHT_MODE;
        dynamicSpeedAssist = other.dynamicSpeedAssist;
        arcRadius = other.arcRadius;
        lineThickness = other.lineThickness;
        opacity = other.opacity;
        airflowAnimation = other.airflowAnimation;
        showInThirdPerson = other.showInThirdPerson;
        showMetrics = other.showMetrics;
    }
}
