package example;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.Objects;

/**
 * Small in-app notification/toast overlay for JavaFX 17+.
 *
 * Attach it to a StackPane that is the root (or overlay layer) of a scene:
 * <pre>
 * var notifications = new NotificationCenter(rootStackPane);
 * notifications.show("Saved successfully");
 * notifications.show("Could not connect", NotificationCenter.Level.ERROR, Duration.seconds(6));
 * </pre>
 * All methods must be called on the JavaFX Application Thread.
 */
public final class NotificationCenter implements AutoCloseable {
    public enum Level { INFO, SUCCESS, WARNING, ERROR }

    private final StackPane host;
    private final VBox items = new VBox(8);
    private boolean closed;

    public NotificationCenter(StackPane host) {
        this.host = Objects.requireNonNull(host, "host");
        requireFxThread();
        items.setAlignment(Pos.TOP_RIGHT);
        items.setPadding(new Insets(16));
        items.setPickOnBounds(false);
        items.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        StackPane.setAlignment(items, Pos.TOP_RIGHT);
        host.getChildren().add(items);
    }

    public void show(String message) {
        show(message, Level.INFO, Duration.seconds(4));
    }

    public void show(String message, Level level, Duration duration) {
        requireFxThread();
        if (closed) throw new IllegalStateException("NotificationCenter is closed");
        Objects.requireNonNull(message, "message");
        Objects.requireNonNull(level, "level");
        Objects.requireNonNull(duration, "duration");
        if (duration.lessThan(Duration.ZERO)) throw new IllegalArgumentException("duration must not be negative");

        Label text = new Label(message);
        text.setWrapText(true);
        text.setMaxWidth(340);
        text.setStyle("-fx-text-fill: white; -fx-font-size: 13px;");
        text.setAccessibleText(message);

        Button dismiss = new Button("×");
        dismiss.setAccessibleText("Dismiss notification");
        dismiss.setFocusTraversable(true);
        dismiss.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 16px; -fx-cursor: hand;");

        HBox card = new HBox(12, text, dismiss);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(10, 12, 10, 14));
        card.setMaxWidth(390);
        card.setStyle("-fx-background-color: " + color(level) + "; -fx-background-radius: 6;"
                + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 10, 0, 0, 3);");
        card.setAccessibleRole(javafx.scene.AccessibleRole.ALERT);
        card.setAccessibleText(level.name().toLowerCase() + ": " + message);

        items.getChildren().add(card);
        dismiss.setOnAction(event -> remove(card));

        if (!duration.isIndefinite() && !duration.isUnknown()) {
            PauseTransition timer = new PauseTransition(duration);
            timer.setOnFinished(event -> remove(card));
            card.setOnMouseEntered(event -> timer.pause());
            card.setOnMouseExited(event -> timer.play());
            timer.play();
        }
    }

    private void remove(Node node) {
        if (!items.getChildren().contains(node)) return;
        FadeTransition fade = new FadeTransition(Duration.millis(180), node);
        fade.setToValue(0);
        fade.setOnFinished(event -> items.getChildren().remove(node));
        fade.play();
    }

    private static String color(Level level) {
        return switch (level) {
            case INFO -> "#34495e";
            case SUCCESS -> "#247a48";
            case WARNING -> "#9a6700";
            case ERROR -> "#b42318";
        };
    }

    @Override
    public void close() {
        requireFxThread();
        if (closed) return;
        closed = true;
        host.getChildren().remove(items);
    }

    private static void requireFxThread() {
        if (!javafx.application.Platform.isFxApplicationThread()) {
            throw new IllegalStateException("Call NotificationCenter on the JavaFX Application Thread");
        }
    }
}
