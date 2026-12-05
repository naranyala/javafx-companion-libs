# JavaFX Companion Libraries: Research & Ideas

A curated space for researching small, focused Java libraries that make JavaFX applications easier to build, ship, and maintain. The strongest opportunities complement JavaFX rather than replace its UI toolkit: solve recurring application-level problems with APIs that are idiomatic, modular, testable, and usable without JavaFX where practical.

> **Current status:** early experimental code now exists for lifecycle cleanup and typed preferences under `modules/`. These are unvalidated prototypes, not production libraries; demand, API scope, and alternatives still need review.

## Start here

- **Want the prioritized work plan?** Read [TODOS.md](TODOS.md), including priority levels, cross-cutting quality gates, and the decision rule for starting implementation.
- **Want to evaluate an idea?** Use the [research brief template](docs/research-brief-template.md) and [existing-solution comparison rubric](docs/comparison-rubric.md).
- **Have an experiment in mind?** Follow the [experiment-to-library workflow](docs/experiment-to-library.md) and link evidence from [JavaFX GUI Exploration](https://github.com/naranyala/java-javafx-gui-exploration).
- **Want inspiration?** Browse the [use-case landscape](#use-case-landscape), [opportunity map](#opportunity-map), [reactivity exploration](#reactivity-library-exploration), and [additional ideas](#additional-library-ideas-to-explore).

## Contents

- [Use-case landscape](#use-case-landscape)
- [Opportunity map](#opportunity-map)
- [Heavy-lifting library opportunities](#heavy-lifting-library-opportunities)
- [Reactivity library exploration](#reactivity-library-exploration)
- [Ideas inspired by other desktop GUI ecosystems](#ideas-inspired-by-other-desktop-gui-ecosystems)
- [Research priorities](#research-priorities)
- [Additional library ideas](#additional-library-ideas-to-explore)
- [Good first-project candidates](#good-first-project-candidates)
- [How companion libraries should work with the Java Standard Library](#how-companion-libraries-should-work-with-the-java-standard-library)
- [Design principles](#design-principles)
- [Connection to JavaFX GUI Exploration](#connection-to-java-javafx-gui-exploration)
- [Status and roadmap](#status-and-roadmap)
- [Supporting documents](#supporting-documents)
- [Library taxonomy](docs/library-taxonomy.md)

## Repository map

| Path | What it contains | Status / intended use |
|---|---|---|
| `README.md` | Problem domains, library hypotheses, design principles, JDK interoperability guidance, and relationship to the GUI exploration repo | Main research overview; candidate implementations remain experimental |
| [`TODOS.md`](TODOS.md) | End-to-end plan for research, selection, implementation, release, and maintenance | Master roadmap; checkboxes track evidence and delivery gates |
| [`docs/library-taxonomy.md`](docs/library-taxonomy.md) | Division of Java-only utilities, JavaFX adapters, GUI components, and platform integrations, with candidate ideas | Use to classify candidates; not a commitment to implement every category |
| [`examples/`](examples/) | Copyable JavaFX utilities and a plain-Java atomic file helper | Standalone examples, not a published or build-verified library; see [`examples/README.md`](examples/README.md) |
| `pom.xml` | Maven reactor for the experimental library modules | Java 17 target; run `mvn test` when Maven is available |
| `modules/lifecycle/` | Java-only `SubscriptionScope` for owning and closing `AutoCloseable` resources, with tests | Experimental; lifecycle semantics and concurrency contract need further review |
| `modules/preferences/` | `PreferenceKey<T>` codecs/validators and `TypedPreferences` over JDK `Preferences`, with tests | Experimental; malformed-read policy, storage behavior, and alternatives need further review |
| [`docs/research-brief-template.md`](docs/research-brief-template.md) | Reusable brief for problem evidence, alternatives, API, modules, risks, and decision | Use for each candidate before implementation |
| [`docs/comparison-rubric.md`](docs/comparison-rubric.md) | Criteria for comparing JDK/JavaFX and third-party solutions | Use to record sources, checked dates, and unknowns; not a blind scorecard |
| [`docs/experiment-to-library.md`](docs/experiment-to-library.md) | Handoff from a focused learning experiment to reusable-library research | Experiments live in the linked GUI Exploration repository; library research lives here |
| [`docs/gui-exploration-analysis.md`](docs/gui-exploration-analysis.md) | Dated scan of the other repository's current experiments, prototypes, gaps, and evidence limits | Snapshot of revision `f41c896`; rescan when that repository changes materially |
| [`docs/prototype-validation.md`](docs/prototype-validation.md) | Reproducibility gate and scenario-by-scenario validation plans for async, lifecycle, and preferences prototypes | Use before treating prototype observations as research evidence |

## What the code currently offers

The Maven modules below contain JavaFX-independent prototype utilities. The separate [`examples/`](examples/) directory contains copyable JavaFX GUI utilities and a plain-Java file helper; these examples are not Maven modules or a released library. All current code is experimental and has not been fully build-verified.

### Lifecycle cleanup (`modules/lifecycle`)

`dev.javafxcompanion.lifecycle.SubscriptionScope` owns `AutoCloseable` resources. Calling `close()` marks the scope closed, closes each registration once in reverse registration order, and attempts remaining cleanups if one throws an `Exception`; failures are attached as suppressed exceptions to a `RuntimeException`. A resource registered after closure is closed immediately. Cleanup callbacks run outside the scope lock. `own` returns the same resource for convenient assignment.

```java
var scope = new SubscriptionScope();
AutoCloseable subscription = scope.own(registerListener());
// When the view/controller is disposed:
scope.close();
```

The API does not yet provide JavaFX-specific listener helpers, early removal handles, or a defined guarantee that cleanup runs on the JavaFX Application Thread. The exact reentrant/concurrent cleanup contract remains under review.

### Typed preferences (`modules/preferences`)

`dev.javafxcompanion.preferences.PreferenceKey<T>` defines a named preference with a non-null default, codec, and validator. Factories are currently provided for strings, integers, booleans, longs, and enums; callers can supply a custom codec. `TypedPreferences` wraps a caller-supplied `java.util.prefs.Preferences` node and provides `get`, `put`, `remove`, and explicit `flush` operations. Missing, malformed, null-decoded, or validator-rejected stored values return the key default. Invalid values passed to `put` are rejected; backend failures follow JDK behavior. Instances do not own or close the supplied node.

```java
var theme = PreferenceKey.stringKey("theme", "system");
var fontSize = PreferenceKey.integerKey("fontSize", 14, size -> size >= 8 && size <= 72);
var settings = new TypedPreferences(Preferences.userNodeForPackage(MyApp.class));

settings.put(theme, "dark");
settings.put(fontSize, 16);
settings.flush(); // Explicit; may perform blocking storage work.
String currentTheme = settings.get(theme);
```

Preferences are stored as plain strings and are **not suitable for secrets**. There is no migration system, JavaFX property binding, automatic flush, or diagnostic/strict API for malformed stored values. Current built-in codecs and the read fallback policy are intentionally limited and may change.

### Copyable GUI and JDK examples (`examples/`)

These standalone examples use JavaFX 17+ where applicable; each Java source currently declares `package example;`. Change the package to match your application. See [`examples/README.md`](examples/README.md) for usage and limitations.

| Example | What it does |
|---|---|
| [`NotificationCenter.java`](examples/NotificationCenter.java) | In-app notifications with severity, timeout, hover pause, and dismissal |
| [`BusyOverlay.java`](examples/BusyOverlay.java) | Blocking progress overlay around existing content |
| [`EmptyStatePane.java`](examples/EmptyStatePane.java) | Empty/no-results view with optional caller action |
| [`ActionRegistry.java`](examples/ActionRegistry.java) | Shares an action and enabled state across menu items and buttons |
| [`WindowStateStore.java`](examples/WindowStateStore.java) | Persists/restores stage bounds and maximized state using JDK `Preferences` |
| [`AtomicFiles.java`](examples/AtomicFiles.java) | Plain-Java temporary-file replacement with atomic-move fallback |

JavaFX examples must be used on the JavaFX Application Thread. `AtomicFiles` is Java-only and does not promise power-loss durability or metadata preservation. These examples have not been compile-checked in the current environment and should be reviewed/tested before production use.

### Build and test

With JDK 17+ and Maven installed, run the full reactor tests from the repository root:

```sh
mvn test
```

The repository does not currently provide a released artifact or a JavaFX integration module. Check [`TODOS.md`](TODOS.md) for code-development tasks, validation gates, and candidate-selection status before relying on these APIs.

## Scope and how to use this repository

This repository is a **research catalog plus early experimental implementations**, not a JavaFX tutorial or application framework. Use the landscape and opportunity tables to find candidate problems; treat all ideas and current modules as hypotheses until validated. A named workflow or project is not evidence by itself that developers need another library.

The intended flow is to collect demand evidence, explore behavior in a small reproducible experiment, compare JavaFX/JDK primitives and existing projects, write down a decision, and implement only a narrow gap that has a measurable benefit and a plausible maintainer. Prefer improving documentation or contributing upstream when that is the simpler solution. See the [workflow](docs/experiment-to-library.md) and [roadmap](TODOS.md) for operational steps.

## Use-case landscape

JavaFX companion libraries can support many kinds of desktop software, not only traditional forms and dashboards. Treat these as a discovery checklist; the list is illustrative, not exhaustive.

| Domain / application type | Representative needs and workflows |
|---|---|
| **Developer tools and IDEs** | Dockable workspaces, command palettes, syntax editing, project/file watching, logs, terminal or WebView integration |
| **Data, analytics, and administration** | Large virtualized tables, filtering, charts, exports, streaming updates, audit views |
| **Creative and productivity apps** | Rich text, undo/redo, document tabs, keyboard shortcuts, autosave, asset management |
| **Scientific and engineering tools** | High-rate visualization, units and precision, instrument connectivity, reproducible data export |
| **Business and line-of-business apps** | Forms, validation, workflows, permissions, printing, localization, offline operation |
| **Education and accessibility-focused apps** | Guided learning, accessible controls, keyboard navigation, localized content, progress tracking |
| **Media and communication apps** | Media controls, notifications, playlists, device discovery, background transfers |
| **Kiosk, point-of-sale, and public terminals** | Full-screen operation, touch-friendly input, resilience, timed sessions, restricted navigation |
| **File and asset management** | Directory browsing, previews, drag/drop, metadata, batch operations, file watching |
| **Monitoring and operations consoles** | Live status, alerting, dashboards, filtering, resilient reconnects, support bundles |
| **Multi-document and multi-window apps** | Window/workspace persistence, recovery, display-aware geometry, shared application state |
| **Hybrid desktop apps** | JavaFX/WebView bridges, embedded web content, safe messaging, resource loading |

## Opportunity map

| Idea | What it provides | Example use cases | Potential differentiator |
|---|---|---|---|
| **FX Task & State Toolkit** | Structured background tasks, cancellation, progress, retries, and safe UI-thread result delivery | Imports, searches, uploads, long-running calculations | Compose tasks and expose observable state without forcing a large framework |
| **Settings & Preferences** | Typed, validated settings with defaults, migrations, and persistence adapters | Themes, editor preferences, desktop app configuration | JavaFX property bindings as an optional integration module; file-backed core |
| **Table/Tree Data Toolkit** | Sorting, filtering, paging, grouping, and observable data adapters | Admin consoles, dashboards, large datasets | Avoid loading all records; clean adapter APIs for remote data |
| **Forms & Validation** | Reusable field validation, async checks, error presentation, and form submission | Registration, configuration screens, data-entry tools | Pluggable validation core with optional JavaFX controls/bindings |
| **Navigation & Dialog Patterns** | Typed route/navigation model, dialog results, lifecycle hooks | Multi-screen desktop apps, wizard flows | Lightweight and compatible with existing FXML or programmatic views |
| **FXML Utilities** | Type-safe controller loading, dependency injection hooks, better errors | Modular FXML applications, testable controllers | Keep FXMLLoader compatibility; improve diagnostics rather than hide it |
| **Desktop Integration** | Cross-platform open/save, clipboard, notifications, tray, file associations | Productivity apps and launchers | Small capability-based APIs with graceful platform fallbacks |
| **Theming & Design Tokens** | Theme palettes, CSS variables, runtime theme switching, accessibility checks | Branded apps, dark mode, high-contrast modes | Design tokens shared between Java and CSS; avoid proprietary styling DSLs |
| **Charts & Visualization Helpers** | Data adapters, streaming updates, annotations, export | Monitoring, scientific and financial tools | Focus on practical data plumbing and performance around built-in charts |
| **Testing Utilities** | Test fixtures for JavaFX thread, controls, snapshots, and asynchronous UI | CI, regression tests, component libraries | Deterministic headless-friendly tests; clear limits where a display is required |
| **Logging & Diagnostics UI** | Log viewer, filtering, thread/task diagnostics, crash reports | Support tools, internal operations apps | Adapter-based integration with common logging APIs; avoid coupling to one backend |
| **Accessibility Helpers** | Keyboard navigation, accessible text audits, contrast checks, focus tools | Public-sector, education, enterprise software | Actionable checks and semantic helper APIs, not just documentation |

## Heavy-lifting library opportunities

JavaFX supplies the UI toolkit; companion libraries can take on the engineering work around the UI. The goal is to handle difficult, repetitive application concerns while leaving developers in control of their Java code and JavaFX views. These are opportunity hypotheses, not commitments to build every item.

| Opportunity | Heavy lifting it could handle | Example | Scope and cautions |
|---|---|---|---|
| **Reliable background jobs** | Cancellation, progress, retries, timeouts, concurrency limits, composing work, and delivering results on the JavaFX Application Thread | Import a large file without freezing the UI | Compare `Task`, `Service`, `CompletableFuture`, and existing libraries first. Specify cancellation and executor ownership; avoid a general workflow framework unless demand supports it. |
| **Preferences and configuration** | Typed settings, validation, defaults, persistence, and eventually schema upgrades | Preserve user settings across application versions | Start with a small backend-neutral or JDK `Preferences` facade. Define malformed-value and storage-failure behavior; keep JavaFX bindings optional. |
| **Lifecycle and resource management** | Deterministic cleanup of listeners, subscriptions, tasks, and other resources as views close | Avoid stale listeners after repeatedly opening and closing a screen | Define close ordering, idempotence, late registration, errors, and threading. Keep the core independent of JavaFX when possible. |
| **Large-data pipelines for tables and trees** | Incremental loading, filtering, sorting, paging, grouping, and remote data access | Browse a large record set without loading every row into memory | Benchmark against JavaFX collections and virtualization. Make data-source and cancellation semantics explicit; do not duplicate built-in control behavior without evidence. |
| **Resilient file workflows** | Background reads/writes, atomic saves, backups, recovery, file watching, and safe replacement | Protect a document from partial writes or application crashes | File-system guarantees vary by OS and provider. Document durability limits and test failure/recovery paths. |
| **Application update and packaging support** | Version checks, staged downloads, artifact verification, restart handoff, and platform packaging integration | Deliver a verified update to a desktop installation | High security and platform-maintenance burden. Require a threat model, signature strategy, and strong demand before implementation. |
| **Diagnostics and support bundles** | Collect logs, environment details, sanitized configuration, and crash context | Give users a useful, privacy-conscious bug-report bundle | Privacy must be designed in: explicit consent, redaction, preview, and no secret collection by default. |
| **Platform integration** | Consistent access to notifications, system tray, clipboard, file associations, and OS-specific fallbacks | Add desktop behavior without scattering platform-specific code | Capability-based APIs should expose unsupported operations and fallbacks honestly; avoid promising identical behavior on every OS. |
| **Undo/redo and command history** | Reversible operations, grouped changes, history limits, and dirty-state tracking | Support editing in a diagram or document application | Model command ownership, memory retention, and failure/rollback behavior. Keep the core UI-independent if feasible. |
| **Crash recovery and document autosave** | Checkpoints, recovery journals, safe autosave, and restore workflows | Restore a document after a crash or unexpected shutdown | Define durability guarantees, file locking, corruption handling, and recovery UX; test interrupted writes and disk-full failures. |
| **Long-running data workflows** | Resumable imports/exports, validation pipelines, checkpoints, and progress reporting | Resume a large data import after interruption | Define idempotency, partial results, error reporting, and cancellation; avoid duplicating job orchestration without a proven gap. |
| **Offline-first synchronization** | Local change tracking, conflict detection, retry, and reconciliation | Continue editing while disconnected, then sync changes | Broad and domain-dependent; requires a concrete use case, clear consistency model, threat model, and careful conflict semantics. |
| **Search and indexing** | Incremental indexing, query APIs, cancellation, and update tracking | Search local files or a large application dataset quickly | Compare platform search services and existing indexers; account for stale data, resource usage, and privacy. |
| **Application observability** | Structured diagnostics for UI freezes, background jobs, startup, and responsiveness | Identify slow startup or blocked UI work in production | Minimize overhead and sensitive data; define opt-in collection, redaction, and export formats. |
| **Secure local storage** | Access to platform credential stores and protected sensitive settings | Store tokens or credentials without plaintext configuration files | Security-sensitive and OS-specific; use established platform facilities, define threat model and failure behavior, and never invent cryptography. |
| **Accessibility testing** | Actionable audits for keyboard navigation, focus order, accessible labels, and contrast | Catch inaccessible controls before release | Clearly distinguish automated checks from manual evaluation; avoid claiming that a scan proves conformance. |

### Choosing a first heavy-lifting problem

A useful first library solves one painful, repeated problem; it does not try to become a general desktop application framework. Before implementation, identify who has the problem, how often it occurs, what Java/JavaFX or existing libraries already provide, and what measurable benefit a small library would add. Prefer a narrow API with a Java-only core and optional JavaFX adapters when that split makes sense.

The repository already has early experimental code for lifecycle cleanup and typed preferences in `modules/`. Those modules are starting points for investigation—not proof of demand, validated gaps, or release-ready solutions. The roadmap in [`TODOS.md`](TODOS.md) requires testing and comparison before deciding whether to retain or expand them. Other opportunities—especially updates, secure storage, offline synchronization, file recovery, and platform integration—have significant security, data-integrity, or compatibility costs and should not be pursued without concrete use cases and appropriate review.

## Reactivity library exploration

Explore a focused Java reactivity library for advanced, composable state and event flows that integrate naturally with JavaFX. The goal should be to complement JavaFX properties and bindings—not replace them—and to make asynchronous and high-volume UI state predictable.

### Use cases to investigate

- **Derived state:** composable transformations across multiple properties, with clear dependency tracking and disposal.
- **Event streams:** filtering, mapping, merging, buffering, debouncing, throttling, and sampling user or application events.
- **Async workflows:** cancellation, switching to the latest request, retry/backoff, timeouts, and stale-result suppression.
- **Backpressure and batching:** coalescing high-frequency updates (for example, telemetry or search input) so rendering does not overwhelm the UI thread.
- **State machines:** explicit modeling of loading, success, empty, and failure states, including transitions and invariants.
- **Lifecycle-aware subscriptions:** automatic cleanup tied to a view, controller, or scope to prevent leaks.
- **Thread scheduling:** explicit boundaries for background execution and JavaFX Application Thread delivery.
- **Diagnostics and testing:** inspectable stream graphs, deterministic virtual-time tests, and clear error propagation.

### Exploration questions

1. Which use cases are awkward with JavaFX `ObservableValue`, `Bindings`, and `javafx.concurrent` today?
2. Should the core be JavaFX-independent, with a separate adapter module for properties and UI-thread scheduling?
3. Which semantics are essential: cold versus hot streams, replay, ordering, error handling, cancellation, and subscription ownership?
4. How can the API remain small and approachable while supporting advanced operators?
5. What benchmarks and leak/thread-safety tests demonstrate value over existing reactive libraries and JavaFX primitives?

Compare established options such as **ReactFX**, **RxJava**, **Reactor**, and **Kotlin Flow** (where relevant) before designing new abstractions. Investigate their current maintenance, licensing, JavaFX integration, and API tradeoffs; avoid reimplementing mature operators without a demonstrated gap. A plausible differentiator is a small Java-first core with explicit JavaFX adapters, lifecycle scopes, and deterministic UI-oriented testing.

## Ideas inspired by other desktop GUI ecosystems

Borrow successful workflows and interaction patterns from other toolkits, while adapting them to JavaFX conventions rather than copying APIs wholesale. Inspiration includes Qt, GTK, Electron, web component frameworks, .NET desktop UI, and native macOS/Windows applications.

| Inspired pattern | JavaFX companion library opportunity | Example use cases |
|---|---|---|
| **Command palette** (editor/IDE apps) | Searchable, keyboard-first action registry with shortcuts, context, and fuzzy matching | Discover commands in complex apps |
| **Docking and workspace layout** (IDE/Qt apps) | Dockable panes, splitters, tab groups, save/restore layouts | IDEs, data tools, creative software |
| **Virtualized lists and grids** (web/native toolkits) | Efficient item rendering, variable-height rows, selection and accessibility support | Large logs, catalogs, file browsers |
| **Declarative state-driven UI** (React/SwiftUI) | Small helpers for state-to-view updates and lifecycle-safe effects | Dynamic forms and dashboards; avoid a full competing UI framework |
| **Rich text editing** (web editors) | Extensible document model, formatting spans, undo, search, and accessible keyboard handling | Notes, code, mail, document apps |
| **Notification/toast center** (desktop environments) | Queueing, priorities, actions, timeout policies, and accessible announcements | Background jobs and alerts |
| **Onboarding and contextual help** | Guided tours, spotlight overlays, anchor tracking, and help links | First-run experience and complex workflows |
| **Application menus and shortcuts** | Declarative action/shortcut registry mapped to menus, toolbars, and key bindings | Consistent commands across UI surfaces |
| **Window/workspace management** | Multi-window coordination, geometry persistence, display/DPI changes, restore policy | Multi-document and multi-monitor apps |
| **System theme and appearance integration** | Detect OS appearance where possible, map design tokens, handle runtime changes | Dark mode and native-feeling apps |
| **WebView bridge toolkit** (Electron-style integration) | Safer typed Java/JavaScript messaging, origin policies, lifecycle and error handling | Hybrid apps and embedded web content |
| **Native file-picker enhancements** | Recent locations, bookmarks, filters, previews, and capability-aware fallback UX | Asset tools and project-based applications |

These ideas vary in platform support and scope. Prototype on all target operating systems, preserve keyboard and accessibility behavior, and keep OS-specific integrations behind optional modules. Do not assume a feature common in one toolkit has a stable equivalent in JavaFX or every desktop platform.

## Research priorities

1. **Validate pain before building.** Review JavaFX issue trackers, forums, Stack Overflow questions, and existing libraries; interview application developers about repeated work and maintenance costs.
2. **Map existing solutions.** Check Maven Central and GitHub for projects such as ControlsFX, Ikonli, FormsFX, ValidatorFX, ReactFX, Flowless, AtlantaFX, TestFX, and framework-level offerings. Compare activity, supported Java/JFX versions, licensing, API scope, and open gaps. These are starting points, not endorsements or an exhaustive survey.
3. **Prefer narrow, composable libraries.** A small well-maintained module is easier to adopt than a new application framework. Provide a JavaFX-free core when it has a meaningful use outside the UI.
4. **Test adoption friction.** Publish a minimal example, document JPMS/module-path use, and verify compatibility with Maven/Gradle and current LTS JDKs.
5. **Measure quality.** Track startup impact, memory use, UI-thread safety, accessibility, testability, API stability, and behavior on Windows, macOS, and Linux.

## Additional library ideas to explore

These are further hypotheses to validate against developer needs and existing projects:

| Idea | Potential scope | JDK / JavaFX connection |
|---|---|---|
| **Undo/redo and command history** | Reversible commands, grouped edits, history limits, dirty-state tracking | Plain Java command model; adapters for JavaFX controls and properties |
| **File-watching workspace services** | Watch directories, debounce/coalesce changes, handle rescans and shutdown | `WatchService`, `Path`, executors; observable JavaFX event adapter |
| **Application lifecycle and shutdown** | Startup phases, resource ownership, coordinated shutdown, save prompts | `AutoCloseable`, executors, JavaFX `Application` lifecycle |
| **Localization workflow tools** | Typed message keys, locale switching, missing-key reports, formatting | `ResourceBundle`, `Locale`, `MessageFormat`; observable locale bindings |
| **Drag-and-drop / clipboard helpers** | Typed transfer payloads and reusable import/export handlers | JavaFX `Dragboard` and clipboard APIs, with serialization boundaries |
| **Printing and document export** | Page layout, previews, export pipelines, print job progress | JavaFX printing plus standard streams and file APIs |
| **Embedded database / repository adapters** | Observable query results, paging, transactions, background updates | JDBC and `DataSource`; optional JavaFX observable adapters |
| **Application update and release utilities** | Version checks, signed artifact verification, staged update UX | `HttpClient`, cryptographic APIs, filesystem; security requires careful design |
| **Resource and asset pipeline** | Load/cache images, fonts, icons; DPI-aware variants and diagnostics | `URL`, classloader/module resources, JavaFX image APIs |
| **Crash reporting and support bundles** | Redacted diagnostics, logs, environment details, exportable support package | Logging adapters, `System` metadata, ZIP and file APIs; privacy by default |
| **Accessibility inspection tooling** | Runtime UI audits, keyboard/focus checks, report generation | JavaFX accessibility properties and scene graph inspection |
| **Offline-first synchronization helpers** | Conflict policies, queued operations, retry and connectivity state | `CompletionStage`, `HttpClient`, persistence adapters; substantial scope |

For each idea, first identify a specific recurring workflow and compare existing libraries or framework features. Prefer bounded tools with measurable benefits (such as undo/redo, lifecycle management, or file watching) over broad frameworks. Treat security-sensitive ideas—especially updates, authentication, and synchronization—as requiring threat modeling and expert review.

## Good first-project candidates

- **Typed preferences with migrations:** broadly useful, relatively bounded, and can be designed with a plain-Java core plus JavaFX bindings.
- **Observable async task composition:** addresses a common correctness problem; scope carefully to avoid duplicating `javafx.concurrent` or becoming a general reactive framework.
- **Large-data table adapters:** valuable for real applications, but requires benchmarks and a clear strategy for remote paging and updates.
- **Accessibility and testing helpers:** high impact and underserved, although platform and CI behavior need careful validation.

## How companion libraries should work with the Java Standard Library

Treat the JDK as the foundation, not something to replace. Each library should build on familiar Java APIs, adapt them cleanly to JavaFX, and add value only where the JDK leaves a meaningful application-level gap.

| Library idea | JDK APIs to build on | Appropriate added value |
|---|---|---|
| **Reactivity** | `java.util.concurrent.Flow`, `CompletionStage` / `CompletableFuture`, `Executor`, JavaFX `ObservableValue` and bindings | JavaFX-aware adapters, lifecycle-scoped subscriptions, UI-thread scheduling, state/event operators, and deterministic tests. Avoid creating a competing executor or future abstraction without a clear benefit. |
| **Settings** | `java.util.prefs.Preferences`, `Properties`, `java.util.Properties`, `Path` / `Files` | Typed schemas, validation, versioned migrations, atomic file persistence, and optional JavaFX property binding. Keep storage replaceable. |
| **Tasks and async work** | `ExecutorService`, `Future`, `CompletableFuture`, `javafx.concurrent.Task` / `Service` | Structured cancellation, progress composition, lifecycle ownership, and safe UI delivery. Interoperate with rather than obscure these APIs. |
| **Tables and data adapters** | `List`, `Comparator`, `Predicate`, `Stream`, collection interfaces; JavaFX observable collections | Lazy paging, remote-data integration, incremental updates, and observable adapters. Do not imply that streams themselves are persistent or reactive. |
| **Forms and validation** | `Predicate`, `Function`, `Optional`, annotations, Bean Validation (external standard) | Composable field/form validation, async validation, and JavaFX presentation adapters. Keep rules reusable outside controls. |
| **Navigation / FXML** | `FXMLLoader`, reflection, JPMS, `ServiceLoader`, resource APIs | Typed results, lifecycle conventions, dependency hooks, and actionable diagnostics while preserving standard FXML workflows. |
| **Desktop integration** | `Desktop`, `SystemTray` where supported, `Path` / `Files`, `Locale`, `ResourceBundle` | Consistent cross-platform facade, capability detection, fallbacks, and JavaFX-friendly UX. Document platform limits. |
| **Testing / diagnostics** | JUnit and standard logging APIs (external tools), `java.time.Clock`, concurrency primitives | JavaFX-thread fixtures, virtual time, snapshots, and adapters for common logging backends. Keep production dependencies optional. |

### Interoperability rules of thumb

- Accept and return standard types (`Path`, `Duration`, `Executor`, `CompletionStage`, collections) at sensible API boundaries; provide adapters rather than forcing a new ecosystem.
- Preserve standard semantics. For example, document whether callbacks may run inline, which executor is used, and how exceptions and cancellation propagate.
- Avoid wrapping every JDK type. A wrapper is justified only when it adds a capability or prevents a common correctness problem.
- Separate modules by dependency direction: a plain-Java core where useful, then optional JavaFX adapters. Do not make core consumers depend on JavaFX unnecessarily.
- State minimum JDK and OpenJFX versions, JPMS module names, and any external API compatibility guarantees.

## Design principles

- Keep JavaFX integration explicit and optional where feasible.
- Respect the JavaFX Application Thread; make threading and cancellation semantics clear.
- Support modular Java (JPMS) and avoid unnecessary transitive dependencies.
- Provide accessible defaults, keyboard behavior, and localization hooks.
- Document compatibility against specific JDK and OpenJFX versions.
- Include runnable examples, tests, migration guidance, and a clear license.

## Connection to `java-javafx-gui-exploration`

The [JavaFX GUI Exploration](https://github.com/naranyala/java-javafx-gui-exploration) repository is a natural validation ground for ideas in this research. It provides runnable Maven/Gradle starters, focused experiments, and a JavaFX 21 / JDK 21 baseline; this repository can turn lessons from those experiments into small, reusable companion libraries. The relationship is complementary: exploration is for learning and proving a workflow, while a companion library is for packaging a validated, documented capability for reuse.

| Exploration repository capability or planned work | Related opportunity here | How to validate the opportunity |
|---|---|---|
| FXML, controller wiring, and starter conventions | FXML utilities, navigation, lifecycle conventions | Build a focused experiment comparing plain `FXMLLoader` patterns, then extract only repeated, demonstrably awkward code. |
| Observable binding and starter `Task` demo; experiment `05-async-task-lifecycle` documents cooperative cancellation, FX-thread handlers, and stale-result generation tokens | Async task/state toolkit and reactivity adapters | Build and test the experiment, then compare `Task`, `Service`, and `CompletableFuture` on specific failure/cancellation/composition cases. The current findings favor existing APIs unless a concrete gap is demonstrated. |
| Experiment `06-controller-lifecycle` includes a `SubscriptionScope` cleanup prototype | Lifecycle-safe subscriptions and resource ownership | Test close ordering/idempotence, registration after close, failures, thread assumptions, repeated view disposal, and leak behavior before considering extraction. |
| Experiment `07-typed-preferences` includes typed keys and a JDK `Preferences` facade | Settings and preferences | Test codecs, invalid/malformed values, isolated persistence, failures, and migrations; compare `Preferences`, `Properties`, and existing libraries before proposing a reusable module. |
| Starter accessibility guidance plus planned JavaFX test setup | Testing utilities and accessibility helpers | Verify the experiment builds; add pure-Java tests first, then evaluate JavaFX-thread/display fixtures and platform-specific accessibility checks. |
| Maven/Gradle starters and starter-only CI | JPMS/build compatibility and adoption checks | The starters do not establish that experiment prototypes build or that a library is adoptable in both tools. Add experiment CI and test candidate consumption in both build systems when justified. |

A useful workflow is: **identify a recurring friction in an exploration → make a minimal experiment that demonstrates it → compare existing solutions → extract a narrowly scoped library only if the gap remains**. Keep experiments in the exploration repository and library implementation/API decisions here; link between them rather than duplicating tutorial material. The current concrete probes are async task lifecycle, controller cleanup, and typed preferences. Their code is exploratory and not yet build-verified or production-ready; see the [latest repository analysis](docs/gui-exploration-analysis.md) for findings and the [prototype validation plan](docs/prototype-validation.md) for concrete scenarios, evidence requirements, and decision gates.

## Status and roadmap

This repository is a research backlog with initial experimental implementations of lifecycle cleanup and typed preferences. They are not validated gaps or production-ready libraries, and the ideas above remain hypotheses. The actionable roadmap and quality gates are in [TODOS.md](TODOS.md). Research work can use the [brief template](docs/research-brief-template.md), [comparison rubric](docs/comparison-rubric.md), and [experiment-to-library workflow](docs/experiment-to-library.md).

The intended pipeline is: identify recurring friction → validate it with a focused experiment in [`java-javafx-gui-exploration`](https://github.com/naranyala/java-javafx-gui-exploration) → compare existing solutions → document a research brief and go/no-go decision → implement only a bounded, evidenced gap. Keep experiments and learning notes in the exploration repository; keep library research, API decisions, and reusable implementations here.

Before selecting a project, confirm demand, existing alternatives, compatibility constraints, scope, measurable benefit, test strategy, and a realistic maintenance plan. Prefer the closest validated candidates—async task/state composition, lifecycle-safe subscriptions, and JavaFX testing helpers—over broad new frameworks, but treat them as candidates rather than decisions.

## Supporting documents

- [Prioritized TODOs and quality gates](TODOS.md)
- [Research brief template](docs/research-brief-template.md)
- [Existing-solution comparison rubric](docs/comparison-rubric.md)
- [Experiment-to-library workflow](docs/experiment-to-library.md)
- [Latest GUI Exploration repository analysis](docs/gui-exploration-analysis.md)
- [Prototype validation plan](docs/prototype-validation.md)
- [Library taxonomy and candidate map](docs/library-taxonomy.md)
- [Copyable JavaFX/JDK examples](examples/README.md)
- [JavaFX GUI Exploration](https://github.com/naranyala/java-javafx-gui-exploration) — learning experiments and GUI-specific prototypes
