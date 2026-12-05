package example;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.Objects;

/** Reusable no-content / no-results presentation. Use on the FX thread. */
public final class EmptyStatePane extends VBox {
    private final Label titleLabel = new Label();
    private final Label detailLabel = new Label();
    private final Button actionButton = new Button();

    public EmptyStatePane(String title, String details) {
        setAlignment(Pos.CENTER);
        setSpacing(10);
        setStyle("-fx-padding: 28;");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        detailLabel.setWrapText(true);
        detailLabel.setMaxWidth(440);
        detailLabel.setAlignment(Pos.CENTER);
        actionButton.setVisible(false);
        actionButton.setManaged(false);
        getChildren().addAll(titleLabel, detailLabel, actionButton);
        setText(title, details);
    }

    public void setText(String title, String details) {
        titleLabel.setText(Objects.requireNonNull(title, "title"));
        detailLabel.setText(details == null ? "" : details);
        setAccessibleText(title + (details == null || details.isBlank() ? "" : ". " + details));
    }

    /** Shows an optional caller-provided action; pass null to hide it. */
    public void setAction(String caption, Runnable action) {
        if (caption == null || action == null) {
            actionButton.setOnAction(null);
            actionButton.setVisible(false);
            actionButton.setManaged(false);
            return;
        }
        actionButton.setText(caption);
        actionButton.setOnAction(event -> action.run());
        actionButton.setVisible(true);
        actionButton.setManaged(true);
    }

    /** Replaces the standard text with custom JavaFX content if desired. */
    public static VBox centered(Node content) {
        VBox pane = new VBox(content);
        pane.setAlignment(Pos.CENTER);
        pane.setStyle("-fx-padding: 28;");
        return pane;
    }
}
