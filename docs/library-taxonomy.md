# Companion-library taxonomy

Organize companion libraries around **gaps in the JDK and JavaFX**, not around a promise to build a full application framework. JavaFX already provides controls, layouts, properties/bindings, FXML, animation, charts, media, printing, and background `Task`/`Service` APIs. The JDK already provides collections, concurrency, preferences, files, logging interfaces, localization, and desktop APIs. A companion library should add practical application-level behavior where these primitives leave repetitive work—not repackage them without a clear benefit.

## 1. Java-only application utilities

Reusable logic that works without starting JavaFX. Prefer standard JDK types at API boundaries and keep JavaFX dependencies out of this layer.

| Area | JDK foundation | Potential missing layer | Current status |
|---|---|---|---|
| Resource/lifecycle ownership | `AutoCloseable` | Scope cleanup, ownership conventions, deterministic disposal | Prototype: `modules/lifecycle` (`SubscriptionScope`) |
| Typed settings | `Preferences`, `Properties`, `Path` | Typed keys, validation, defaults, migrations, selectable persistence | Prototype: `modules/preferences`; currently wraps `Preferences` only |
| Async workflows | `Executor`, `Future`, `CompletionStage` | Cancellation/composition policies, progress/state conventions, stale-result handling | Research only; compare JavaFX `Task`/`Service` and existing libraries first |
| File/document reliability | `Path`, `Files`, `FileChannel` | Atomic-save patterns, backup/recovery, safe workflows | Research only; platform and durability limits matter |
| Commands/history | Functional interfaces, collections | Undo/redo, grouped edits, bounded history | Research only |
| Validation/localization | `Predicate`, `Function`, `ResourceBundle` | Composable rules, typed messages, locale switching | Research only; compare established solutions/standards |

**Rule:** these utilities should remain useful in command-line or server-side Java where practical. JavaFX-specific conveniences belong in a separate integration layer.

## 2. JavaFX integration adapters

Small modules that connect reusable Java-only logic to JavaFX without replacing its APIs.

| Area | JavaFX foundation | Potential missing layer |
|---|---|---|
| Lifecycle adapters | Observable listeners, bindings, event handlers | Helpers that register/remove listeners and bindings with an ownership scope |
| Async/UI bridge | `Task`, `Service`, properties, FX Application Thread | Explicit, testable delivery/state adapters where standard behavior is awkward |
| Preferences binding | Properties/bindings | Optional bidirectional settings bindings and lifecycle-safe unbinding |
| Validation adapters | Controls and properties | Present core validation results on controls accessibly and consistently |
| Testing adapters | JavaFX toolkit and controls | Deterministic FX-thread fixtures and async UI test helpers, with headless/display limits stated |

Only create an adapter module when it solves a concrete JavaFX-specific problem. Avoid pulling OpenJFX into the Java-only core just for convenience.

## 3. Reusable GUI components and interaction patterns

These are actual UI features built on top of JavaFX controls/scene graph—not utility libraries. They should fill a demonstrated gap, preserve accessibility and keyboard behavior, and coexist with ordinary JavaFX code/FXML.

| Area | JavaFX built-in baseline | Possible companion contribution |
|---|---|---|
| Forms | Controls, properties, validation-related APIs | Form coordination, cross-field/async validation, error summaries |
| Tables/trees | `TableView`, `TreeView`, observable collections | Remote paging/incremental data adapters for proven large-data needs |
| Navigation/dialogs | `TabPane`, `Dialog`, `FXMLLoader` | Typed navigation/results and lifecycle conventions |
| Workspace/windowing | `Stage`, `SplitPane`, controls | Docking, workspace persistence, multi-window restoration |
| Commands/shortcuts | Menus, buttons, accelerators | Shared action registry used consistently by menus, toolbars, and shortcuts |
| Theming/accessibility | CSS, skins, accessibility properties | Design tokens, theme switching, actionable accessibility audits |
| Diagnostics/support UI | Standard controls | Log viewer, task monitor, privacy-conscious support-bundle UI |

**GUI status in this repository:** none of these components is implemented. The table is a candidate map, not a commitment. Prefer existing projects such as ControlsFX or domain-specific libraries when they already meet the need.

## 4. Concrete GUI utility candidates to explore

These are reusable JavaFX-facing utilities (not a new widget toolkit). Rank is a research order, not an implementation promise. Each needs a small prototype and comparison with existing libraries before becoming a module.

| Candidate | Pain it targets | Built-in baseline / boundary | Good first scope |
|---|---|---|---|
| **Notification center** | Repeated transient success/warning/error messages with inconsistent timing and accessibility | JavaFX has controls and `Popup`, but no application-level notification queue/policy | Queue, severity, timeout, dismiss action, pause-on-hover, accessible announcement; one overlay per owner `Window` |
| **Busy/empty/error state wrapper** | Every screen reinvents loading, no-results, and recoverable-error presentation | Controls can display these states, but no standard state model or reusable presentation pattern | Small state model and container that switches content/overlay; keep retry action caller-supplied |
| **Action/shortcut registry** | Same command is separately wired to menu, toolbar, context menu, and key shortcut | `MenuItem`, buttons, and accelerators exist, but no shared app-wide command model | Action ID, label, enabled/visible state, shortcut, and adapters to menu/button; avoid building a full command framework |
| **Accessible form error summary** | Field-level errors are easy to miss and focus/keyboard handling is inconsistent | Controls expose focus/accessibility properties; validation libraries may cover rules | Summary list linked to fields, focus first invalid field, announce changes; keep validation rules outside UI layer |
| **Window geometry/workspace persistence** | Apps repeatedly save window size, position, and split-pane/divider state | `Stage`, `Screen`, and `Preferences` exist, but no robust restore policy | Save/restore bounds and maximize state; clamp to available screens and handle stale/off-screen geometry |
| **Typed clipboard/drag-and-drop helpers** | Transfer handlers duplicate format checks, parsing, and error handling | `Clipboard`, `Dragboard`, and `DataFormat` are provided | Typed codecs plus safe import/export helpers; no hidden serialization or arbitrary object deserialization |
| **Context-help/coach marks** | First-use guidance is custom and often inaccessible or fragile under layout changes | JavaFX can draw overlays and tooltips, but has no guided-tour workflow | Anchored step sequence, next/skip/close, keyboard navigation, resize-aware placement, accessible text |
| **Focus/navigation diagnostics** | Keyboard traversal and focus traps are difficult to inspect in complex screens | JavaFX has focus traversal and accessibility support, but no general audit/report tool | Development-only scene inspector for focus owner, traversal order, missing accessible text; report warnings, don't claim conformance |
| **Reusable confirmation/decision flows** | Apps implement inconsistent destructive-action, unsaved-change, and retry prompts | `Dialog`/`Alert` exist and should remain the rendering mechanism | Typed result helpers and consistent button/result mapping; do not replace or skin standard dialogs unnecessarily |

### Suggested first experiments

1. **Notification center**: prototype ownership per `Window`, queueing, dismissals, keyboard access, and screen-reader behavior. Check ControlsFX notifications and other maintained components before designing an API.
2. **Busy/empty/error state wrapper**: test whether a small composable container reduces repeated view code without hiding normal JavaFX layout/control behavior.
3. **Action/shortcut registry**: start with one action surfaced as a menu item and button; prove state synchronization and cleanup before supporting global routing.

Avoid starting with docking/workspaces, rich text editors, or a generic navigation framework: they are broad products with substantial interaction, accessibility, and maintenance surface. A small utility should compose with JavaFX and be removable without rewriting the application.

## 5. Platform and ecosystem integrations

Keep OS- or framework-specific behavior optional and capability-based: notifications, system tray, file associations, credential stores, update flows, WebView bridges, and native pickers. These areas have compatibility, security, or maintenance costs; pursue only with a concrete use case and explicit fallback/security behavior.

## Selection filters

For every candidate, answer:

1. What does the JDK or JavaFX already provide, and what exact repeated burden remains?
2. Is this a Java-only utility, a JavaFX adapter, a GUI component, or a platform integration? Keep those boundaries visible.
3. Is there a maintained library that already solves it adequately?
4. Can a small module demonstrate a measurable advantage without becoming a framework?
5. Can it be tested, documented, and maintained for the supported JDK/JavaFX/platform matrix?

Do not create empty modules for categories. Investigate and validate one candidate at a time, following the roadmap in [`TODOS.md`](../TODOS.md).
