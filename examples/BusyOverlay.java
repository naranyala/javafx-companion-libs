package example;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.StackPane;

import java.util.Objects;

/** A blocking progress overlay for a JavaFX content node. Use on the FX thread. */
public final class BusyOverlay extends StackPane {
    private final StackPane overlay = new StackPane();
    private final Label message = new Label();

    public BusyOverlay(Node content) {
        Objects.requireNonNull(content, "content");
        ProgressIndicator progress = new ProgressIndicator();
        progress.setMaxSize(42, 42);
        StackPane card = new StackPane(new javafx.scene.layout.VBox(10, progress, message));
        javafx.scene.layout.VBox box = (javafx.scene.layout.VBox) card.getChildren().get(0);
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-padding: 18; -fx-background-color: white; -fx-background-radius: 8;"
                + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 12, 0, 0, 3);");
        overlay.getChildren().add(card);
        overlay.setAlignment(Pos.CENTER);
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.28);");
        overlay.setVisible(false);
        overlay.setManaged(false);
        overlay.setAccessibleRole(javafx.scene.AccessibleRole.PROGRESS_INDICATOR);
        getChildren().addAll(content, overlay);
    }

    public void setBusy(boolean busy, String statusMessage) {
        if (!javafx.application.Platform.isFxApplicationThread()) {
            throw new IllegalStateException("Call setBusy on the JavaFX Application Thread");
        }
        message.setText(statusMessage == null ? "" : statusMessage);
        overlay.setVisible(busy);
        overlay.setManaged(busy);
        overlay.setMouseTransparent(!busy);
        setAccessibleText(busy ? message.getText() : null);
    }

    public boolean isBusy() {
        return overlay.isVisible();
    }
}
