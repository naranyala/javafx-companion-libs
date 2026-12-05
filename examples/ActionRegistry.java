package example;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.MenuItem;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/** Shares enabled state and execution across menu items and buttons. Use on the FX thread. */
public final class ActionRegistry {
    private final Map<String, Action> actions = new LinkedHashMap<>();

    public Action add(String id, String label, Runnable command) {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(command, "command");
        if (id.isBlank()) throw new IllegalArgumentException("id must not be blank");
        Action action = new Action(label, command);
        if (actions.putIfAbsent(id, action) != null) {
            throw new IllegalArgumentException("Action already registered: " + id);
        }
        return action;
    }

    public Action get(String id) {
        Action action = actions.get(Objects.requireNonNull(id, "id"));
        if (action == null) throw new IllegalArgumentException("Unknown action: " + id);
        return action;
    }

    public final class Action {
        private final String label;
        private final Runnable command;
        private final BooleanProperty disabled = new SimpleBooleanProperty(false);

        private Action(String label, Runnable command) {
            this.label = label;
            this.command = command;
        }

        public void setEnabled(boolean enabled) { disabled.set(!enabled); }
        public boolean isEnabled() { return !disabled.get(); }
        public BooleanProperty disabledProperty() { return disabled; }

        public void run() {
            if (isEnabled()) command.run();
        }

        public MenuItem menuItem() {
            MenuItem item = new MenuItem(label);
            item.disableProperty().bind(disabled);
            item.setOnAction(event -> run());
            return item;
        }

        public <T extends ButtonBase> T configure(T button) {
            button.setText(label);
            button.disableProperty().bind(disabled);
            button.setOnAction(event -> run());
            return button;
        }
    }
}
