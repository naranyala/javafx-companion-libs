package example;

import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.util.List;
import java.util.Objects;
import java.util.prefs.Preferences;

/** Saves/restores basic JavaFX window bounds using JDK Preferences. Call on FX thread. */
public final class WindowStateStore {
    private final Preferences preferences;
    private final String prefix;

    public WindowStateStore(Preferences preferences, String keyPrefix) {
        this.preferences = Objects.requireNonNull(preferences, "preferences");
        if (keyPrefix == null || keyPrefix.isBlank()) throw new IllegalArgumentException("keyPrefix must not be blank");
        this.prefix = keyPrefix + ".";
    }

    /** Restore saved geometry, clamping it to a currently available screen. */
    public void restore(Stage stage, double defaultWidth, double defaultHeight) {
        requireFxThread();
        Objects.requireNonNull(stage, "stage");
        double width = positive("width", defaultWidth);
        double height = positive("height", defaultHeight);
        double x = preferences.getDouble(prefix + "x", Double.NaN);
        double y = preferences.getDouble(prefix + "y", Double.NaN);
        stage.setWidth(width);
        stage.setHeight(height);
        if (Double.isFinite(x) && Double.isFinite(y)) {
            Rectangle2D screen = screenFor(x, y, width, height);
            stage.setX(clamp(x, screen.getMinX(), screen.getMaxX() - width));
            stage.setY(clamp(y, screen.getMinY(), screen.getMaxY() - height));
        }
        stage.setMaximized(preferences.getBoolean(prefix + "maximized", false));
    }

    /** Save normal (non-maximized) bounds so maximization does not overwrite them. */
    public void save(Stage stage) {
        requireFxThread();
        Objects.requireNonNull(stage, "stage");
        if (!stage.isMaximized() && !stage.isIconified()) {
            preferences.putDouble(prefix + "x", stage.getX());
            preferences.putDouble(prefix + "y", stage.getY());
            preferences.putDouble(prefix + "width", stage.getWidth());
            preferences.putDouble(prefix + "height", stage.getHeight());
        }
        preferences.putBoolean(prefix + "maximized", stage.isMaximized());
    }

    private double positive(String key, double fallback) {
        double value = preferences.getDouble(prefix + key, fallback);
        return Double.isFinite(value) && value > 0 ? value : fallback;
    }

    private static Rectangle2D screenFor(double x, double y, double width, double height) {
        List<Screen> screens = Screen.getScreensForRectangle(x, y, width, height);
        return (screens.isEmpty() ? Screen.getPrimary() : screens.get(0)).getVisualBounds();
    }

    private static double clamp(double value, double min, double max) {
        return max < min ? min : Math.max(min, Math.min(value, max));
    }

    private static void requireFxThread() {
        if (!javafx.application.Platform.isFxApplicationThread()) {
            throw new IllegalStateException("Call WindowStateStore on the JavaFX Application Thread");
        }
    }
}
