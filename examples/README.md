# JavaFX utility examples

These examples are copyable starting points, not a released library. Each source uses `package example;`; change the package declaration to suit your application. JavaFX methods should be called on the JavaFX Application Thread.

## NotificationCenter

Attach to a `StackPane` scene root and call `show(...)`. Call `close()` when the scene/view is disposed.

## BusyOverlay

Wrap existing content to block interaction while work is in progress:

```java
var busy = new BusyOverlay(existingContent);
root.getChildren().setAll(busy);
busy.setBusy(true, "Loading data…");
// when the operation completes:
busy.setBusy(false, null);
```

## EmptyStatePane

```java
var empty = new EmptyStatePane("No results", "Try changing your search.");
empty.setAction("Clear search", searchField::clear);
```

## WindowStateStore

```java
var store = new WindowStateStore(Preferences.userNodeForPackage(MyApp.class), "mainWindow");
store.restore(stage, 1000, 700);
stage.setOnHiding(event -> store.save(stage));
```

This stores window bounds and maximized state; it clamps restored position to a visible screen. Call `Preferences.flush()` at an application-controlled persistence point if you require an explicit flush.

## AtomicFiles (plain Java)

```java
AtomicFiles.write(Path.of("settings.json"), json.getBytes(StandardCharsets.UTF_8));
```

Uses a sibling temporary file and atomic move where supported. It falls back to a regular replacement move; it does not promise power-loss durability or preserve metadata.

## ActionRegistry

```java
var actions = new ActionRegistry();
var save = actions.add("save", "Save", this::saveDocument);
menu.getItems().add(save.menuItem());
toolbar.getItems().add(save.configure(new Button()));
save.setEnabled(documentIsDirty());
```

`configure` binds the button's disabled property and installs its action handler. Do not reuse a control that already has an action handler or a bound disabled property. Unbind properties if controls outlive the action or are reused.
