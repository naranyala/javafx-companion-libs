# TODOs: JavaFX Companion Libraries

This repository is a research and planning space, not yet an implemented library. Priorities below turn the opportunity map into a staged, evidence-led roadmap. Do not start a library implementation until its problem, existing alternatives, and maintenance scope are documented.

## P0 — Make the research actionable

- [x] Create a shared research-brief template covering user problem, target users, evidence of demand, competing projects, API sketch, module boundaries, JDK/OpenJFX support, test strategy, risks, license, and maintenance plan. See [docs/research-brief-template.md](docs/research-brief-template.md).
- [x] Create a lightweight comparison rubric for existing libraries: maintenance/activity, license, Java/JFX compatibility, JPMS support, dependencies, API scope, and adoption friction. See [docs/comparison-rubric.md](docs/comparison-rubric.md).
- [x] Add a `java-javafx-gui-exploration` experiment-to-library workflow: link experiments and findings here; keep tutorial material and prototypes in the exploration repository. See [docs/experiment-to-library.md](docs/experiment-to-library.md).
- [ ] Record a baseline inventory of relevant libraries (including ControlsFX, Ikonli, FormsFX, ValidatorFX, ReactFX, Flowless, AtlantaFX, and TestFX), verifying current status rather than treating the list as an endorsement.
- [x] State repository status prominently: ideas are hypotheses, no candidate has yet been validated or selected, and no production library is currently provided.

## P1 — Validate the closest opportunities

- [ ] **Async task/state composition:** Build and test the existing `05-async-task-lifecycle` experiment using the [prototype validation plan](docs/prototype-validation.md). Its README records baseline findings on cooperative cancellation, FX-thread handlers, and generation tokens; verify failure/cancellation interactions and compare `Task`, `Service`, `CompletableFuture`, and existing libraries for a concrete composition gap.
- [ ] **Lifecycle-safe subscriptions:** Test and refine the existing `06-controller-lifecycle` `SubscriptionScope` prototype against the [validation scenarios](docs/prototype-validation.md). Cover close ordering/idempotence, registration after close, exception aggregation, thread assumptions, JavaFX listeners/bindings, repeated view disposal, and leak-sensitive cases before considering extraction.
- [ ] **JavaFX testing helpers:** First establish tests for the current pure-Java prototypes and build the experiment projects. Then evaluate a small fixture for JavaFX startup/thread rules and async completion; document headless/display requirements and verify CI reliability before proposing a reusable module.
- [ ] For each experiment, capture observations, API alternatives, failure modes, and a go/no-go decision in a linked research brief.

## P2 — Explore other bounded, reusable gaps

- [ ] **Typed preferences:** Build and test the existing `07-typed-preferences` `PreferenceKey`/`TypedPreferences` prototype against the [validation scenarios](docs/prototype-validation.md). Cover codecs, malformed values, defaults, invalid writes, isolated persistence, storage failures, and migration needs; compare `Preferences`, `Properties`, and existing libraries before considering file persistence or JavaFX bindings.
- [ ] **Forms and validation:** Compare existing validation libraries and Bean Validation; prototype reusable validation rules, async checks, and control-independent error results.
- [ ] **Accessibility checks:** Define a small, actionable audit for accessible text, focus/keyboard behavior, and contrast; document what can and cannot be tested automatically.
- [ ] **Large-data adapters:** Benchmark filtering, paging, and incremental updates against JavaFX collections/controls; establish a measurable use case before designing abstractions.
- [ ] **FXML/navigation utilities:** Identify repeated pain beyond standard `FXMLLoader` usage; prototype only diagnostics or typed results that preserve standard JavaFX workflows.
- [ ] **Desktop integration:** Inventory platform support and fallback behavior for notifications, clipboard, tray, and file associations before considering a facade.
- [ ] **Undo/redo and command history:** Test grouped reversible commands and dirty-state tracking in a small editing experiment; compare with existing libraries.
- [ ] **Localization and theming:** Evaluate locale switching, typed message keys, design tokens, and CSS integration in a runnable experiment.

## P3 — Investigate only with concrete demand

- [ ] Assess window/workspace persistence, printing/export, WebView bridges, file watching/assets, logging/diagnostics, and crash/support bundles against existing mature solutions.
- [ ] Defer application updates, authentication, offline synchronization, and other security-sensitive or broad-scope ideas until there is a concrete user need, threat model, and expert review.
- [ ] Avoid building broad navigation, reactive, or UI frameworks where existing JavaFX APIs and mature libraries already solve the problem adequately.

## Cross-cutting quality gates (before publishing any library)

- [ ] Define a narrow scope and explicit non-goals; demonstrate a real gap over JDK/JavaFX APIs and existing projects.
- [ ] Provide runnable Maven and Gradle examples and verify adoption in both build systems.
- [ ] Choose and document minimum JDK/OpenJFX versions, JPMS module names, dependency direction, licensing, and compatibility policy.
- [ ] Specify threading, callback execution, ordering, errors, cancellation, and resource ownership semantics.
- [ ] Add unit, integration, lifecycle/leak, and relevant accessibility tests; use deterministic time where applicable.
- [ ] Measure performance/startup/memory where the feature can affect them; test supported operating systems and document platform limitations.
- [ ] Publish API docs, migration/versioning policy, examples, and a maintenance/release plan.

## Decision rule

A candidate advances from research to implementation only when its brief identifies a recurring user problem, evidence of demand, a meaningful gap after comparison, a bounded API, a testable benefit, and a realistic maintenance plan. Otherwise, record the findings and defer or reject it.
