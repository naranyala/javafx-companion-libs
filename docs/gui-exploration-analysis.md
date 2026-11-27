# Analysis: JavaFX GUI Exploration

**Repository scanned:** [naranyala/java-javafx-gui-exploration](https://github.com/naranyala/java-javafx-gui-exploration)  
**Revision scanned:** `f41c896633b43990a2c8bf71513b172fe426c68a` (`main`, 2026-11-27)  
**Purpose:** identify current evidence and actionable links to this companion-library research. This is a repository-content review, not independent build or runtime verification.

## Current state observed

The exploration repository has moved beyond the initial starter-only state:

- It now contains standalone Maven experiments `05-async-task-lifecycle`, `06-controller-lifecycle`, and `07-typed-preferences`, alongside starter projects.
- Its README explicitly says the experiments are early baselines/prototypes, not build-verified in the current environment, and not production-ready.
- `05-async-task-lifecycle` documents JavaFX `Task` behavior, cooperative cancellation, terminal FX-thread handlers, and generation tokens for stale results. Its proposed failure/cancellation interactions are still described as things to try; the documented result should not be mistaken for a full implementation/test matrix.
- `06-controller-lifecycle` includes a small `SubscriptionScope` prototype. It owns `AutoCloseable` resources, closes in reverse registration order, and reports close failures. The README discusses listener and binding ownership, but repeated-view/leak behavior and suitability as a reusable abstraction remain unvalidated.
- `07-typed-preferences` includes `PreferenceKey` and `TypedPreferences` over JDK `Preferences`, with defaults, codecs, validation, and malformed-value fallback. Its README still identifies migration, storage failures, synchronization, restart behavior, and comparison with `Properties` as open concerns.
- CI builds only the Maven and Gradle starters. It does not build these experiment projects or test their prototypes.
- Accessibility guidance and starter FXML checks exist, but screen-reader/focus behavior remains platform-specific and manually unverified.
- The backlog now links to this repository's experiment-to-library workflow, creating an explicit cross-repository handoff.

## Updated opportunity assessment

### Strongest evidence / next validation

1. **Typed preferences** has the most concrete exploratory API already: a typed key and JDK-backed store. Validate malformed/default behavior, backend limits, persistence failure semantics, migrations, testability with an isolated `Preferences` node, and whether `Properties` or a file backend is actually required. Compare established configuration libraries before proposing a library.
2. **Lifecycle cleanup** has a useful minimal `AutoCloseable` scope prototype and a clear JavaFX ownership problem. Before adopting it, test close idempotence, registration-after-close behavior, exceptions, thread-safety expectations, JavaFX listener adapters, bindings, repeated view creation/disposal, and leak observability. A general abstraction may not be needed if conventions or targeted helpers suffice.
3. **Async task lifecycle** has useful baseline findings that caution against unnecessary framework work: `Task` already delivers state/terminal handlers on the FX thread, cancellation is cooperative, and stale-result suppression may need a generation token. Next compare `Task`/`Service`/`CompletableFuture` for concrete composition cases and test cancellation/failure paths. Do not infer a task library gap from the starter demo alone.

### Additional repository-wide gaps relevant to this research

- Experiments 05–07 are explicitly unverified and excluded from CI; reproducible build and test evidence is the immediate prerequisite for treating them as results.
- The current experiments are Maven-only; starter parity does not establish Gradle adoption for any proposed library.
- No automated tests are listed for `SubscriptionScope` or typed preferences, and no verified leak test or headless JavaFX test strategy exists.
- The current prototypes live inside copied starter applications and package names. Extraction, API compatibility, licensing, JPMS boundaries, published coordinates, and maintenance ownership have not been decided.
- The current research ideas (tables, forms, accessibility tooling, desktop integration, etc.) have no direct prototype evidence in this scanned repo. Keep these lower priority until there is a specific user problem and a focused experiment.

## Recommended handoff

- Build and test experiments 05–07, record actual commands and outcomes in the exploration repository's findings, and fix any issues before using them as evidence.
- Add assertions/tests first for pure-Java behavior: lifecycle cleanup ordering/failures and typed key serialization/default/invalid-value behavior. Keep JavaFX UI tests separate until their display/CI requirements are established.
- For each promising topic, complete a research brief here using [`research-brief-template.md`](research-brief-template.md), including a dated comparison with existing alternatives.
- Treat the three prototypes as experiments, not production library implementations. Decide separately whether each warrants a library, documentation guidance, or no further work.

## Sources reviewed

- Exploration [`README.md`](https://github.com/naranyala/java-javafx-gui-exploration/blob/main/README.md), [`TODOS.md`](https://github.com/naranyala/java-javafx-gui-exploration/blob/main/TODOS.md), [`docs/findings.md`](https://github.com/naranyala/java-javafx-gui-exploration/blob/main/docs/findings.md), and [`docs/conventions.md`](https://github.com/naranyala/java-javafx-gui-exploration/blob/main/docs/conventions.md).
- Experiment briefs for [05 async lifecycle](https://github.com/naranyala/java-javafx-gui-exploration/blob/main/explorations/05-async-task-lifecycle/README.md), [06 controller lifecycle](https://github.com/naranyala/java-javafx-gui-exploration/blob/main/explorations/06-controller-lifecycle/README.md), and [07 typed preferences](https://github.com/naranyala/java-javafx-gui-exploration/blob/main/explorations/07-typed-preferences/README.md), plus `SubscriptionScope`, `PreferenceKey`, and `TypedPreferences` sources.
