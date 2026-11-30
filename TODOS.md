# Master plan: JavaFX Companion Libraries

This file is the single execution plan for turning this research repository into one or more maintained, real Java libraries. It covers discovery, selection, implementation, verification, release, and long-term maintenance. Check off work only when the stated evidence exists; a prototype or idea is not a validated library.

## Project direction

- [ ] Keep this repository evidence-led: do not implement every idea in the README or commit to a suite of libraries up front.
- [ ] Select and deliver one narrow, useful library first. Re-evaluate the next candidate only after the first candidate reaches a documented release decision.
- [ ] Prefer a small, dependency-light Java core and optional JavaFX integration modules when that separation is useful.
- [ ] Prefer improving documentation or contributing to an existing project over creating a competing library.
- [ ] Treat names, package names, Maven coordinates, licenses, Java/OpenJFX baselines, and public API as provisional until their decision steps are complete.

## Phase 0 — Establish the workspace and constraints

- [ ] Confirm the intended relationship between this repository and `java-javafx-gui-exploration`: experiments and learning notes stay there; reusable implementation and release documentation live here.
- [ ] Inventory current branch, remotes, CI, repository conventions, and neighboring experiment directories before adding code.
- [ ] Decide whether the eventual project will be a single library repository or a small multi-module repository. Do not create empty modules for speculative ideas.
- [ ] Record owner/maintainer capacity, intended audience, expected support burden, and what would cause the project to be paused or archived.
- [ ] Pick an initial license only after confirming the author's intent and any prototype/source license obligations.

**Exit gate:** repository ownership, experiment handoff, and realistic maintenance capacity are understood.

## Phase 1 — Validate and choose the first library

### 1.1 Build the evidence base

- [ ] Record a dated baseline inventory of relevant projects, including ControlsFX, Ikonli, FormsFX, ValidatorFX, ReactFX, Flowless, AtlantaFX, and TestFX. Verify current maintenance, license, supported Java/JavaFX versions, JPMS behavior, dependencies, and actual scope from primary sources.
- [ ] For each serious candidate, complete `docs/research-brief-template.md` and use `docs/comparison-rubric.md`. Link sources and checked dates; label unknowns rather than guessing.
- [ ] Gather evidence of recurring user pain from real applications, issue discussions, experiments, or maintainers. Separate anecdote from demonstrated demand.
- [ ] Review the GUI Exploration repository's relevant experiment and validation notes. Record the exact revision inspected and limitations of the evidence.
- [ ] Compare the candidate with JDK, JavaFX, and established third-party options. Identify what users must do today and why the proposed alternative is materially better.

### 1.2 Candidate order for investigation (not implementation commitments)

Investigate one at a time; reorder only with written evidence.

1. **Lifecycle-safe subscriptions:** validate `SubscriptionScope` close ordering/idempotence, registration after close, exception handling, thread assumptions, listener/binding support, repeated disposal, and leak-sensitive behavior. Define whether this is a Java-only core, JavaFX adapter, or both.
2. **Async task/state composition:** validate failure/cancellation interactions and stale-result suppression; compare `Task`, `Service`, `CompletableFuture`, and existing libraries. Proceed only for a concrete composition gap.
3. **Typed preferences:** validate `PreferenceKey`/`TypedPreferences`, codecs, malformed values, defaults, invalid writes, isolated storage, storage failures, and migration needs; compare `Preferences`, `Properties`, and existing libraries.
4. **JavaFX testing helpers:** first establish reliable tests for pure-Java prototypes; prove the JavaFX startup/thread fixture and async completion behavior are deterministic in CI and document display/headless constraints.
5. **Forms/validation and accessibility checks:** compare existing libraries and standards; prototype control-independent results or actionable audits before designing JavaFX adapters.
6. **Large-data adapters, FXML/navigation, desktop integration, undo/redo, localization/theming:** investigate only after a concrete repeated problem and a measurable advantage are established.
7. **Window/workspace persistence, printing/export, WebView bridges, file watching, logging/diagnostics, crash/support bundles:** defer until demand and existing solutions are understood.
8. **Updates, authentication, offline synchronization, and other security-sensitive or broad features:** do not pursue without a concrete use case, threat model, and appropriate review.

### 1.3 Make a recorded decision

- [ ] For each investigated candidate, write a go / defer / reject decision in its research brief, including evidence, alternatives, scope, risks, maintenance cost, and next review trigger.
- [ ] Advance a candidate only if the brief demonstrates a recurring problem, meaningful gap, bounded API, testable benefit, and feasible maintenance plan.
- [ ] If no candidate passes, keep this repository as research and improve the evidence; do not create code for its own sake.

**Exit gate:** one candidate is selected in writing, with user/problem statement, non-goals, API sketch, competing-solution comparison, success criteria, and maintainer commitment.

## Phase 2 — Define the first library before coding

- [ ] Choose a working project/module name and Java package after checking naming collisions and likely publication coordinates.
- [ ] State the minimum JDK and OpenJFX versions based on user need and API availability; document the support window.
- [ ] Define module boundaries and dependency direction. Keep JavaFX optional where practical; do not pull JavaFX into a core module without a demonstrated need.
- [ ] Define public API, error behavior, threading, ordering, cancellation, ownership/disposal, and compatibility semantics explicitly.
- [ ] List non-goals and at least one realistic usage scenario. Show the API in a short example before implementing it.
- [ ] Decide build tooling and supported consumer paths. Provide Maven and Gradle consumption examples even if one tool builds the project.
- [ ] Define quality gates and measurable acceptance criteria for the first release (correctness, usability, compatibility, and performance where relevant).
- [ ] Review license, third-party notices, code of conduct/contribution expectations, and security reporting needs appropriate to the project.

**Exit gate:** an implementation brief is reviewed and its acceptance criteria can be tested.

## Phase 3 — Create the production repository structure

Do this only after Phase 2 passes. Keep the structure minimal and grow it in response to real modules.

- [ ] Add the selected build (Maven or Gradle), wrapper, reproducible build instructions, and clean checkout verification.
- [ ] Add standard source/test layout, module descriptors if JPMS is supported, and a minimal usage example.
- [ ] Add CI for supported JDK versions: compile, unit tests, formatting/lint checks if adopted, and package creation.
- [ ] Add `.gitignore`, license and notices, contribution guidance, issue templates, and security contact as appropriate.
- [ ] Add clear root documentation: purpose, supported versions, installation, quick start, module map, limitations, and links to API docs.
- [ ] Keep experiments and exploratory benchmarks out of production APIs; link back to their source and preserve relevant findings.

**Exit gate:** a clean clone can build and test with documented commands, and CI runs those same checks.

## Phase 4 — Implement in small, verified increments

- [ ] Write behavior-focused tests for the acceptance criteria before or alongside implementation.
- [ ] Implement the smallest useful vertical slice; avoid speculative extension points, framework abstractions, and unrelated companion features.
- [ ] Test ordinary behavior, boundary conditions, failure paths, repeated use, and resource cleanup. Add concurrency tests only where concurrency is part of the contract.
- [ ] Add JavaFX integration tests only for APIs that actually cross the JavaFX boundary; isolate toolkit startup and document display requirements.
- [ ] Ensure tests are deterministic: avoid arbitrary sleeps, uncontrolled global state, and timing assumptions; use controllable executors/time where applicable.
- [ ] Add leak-sensitive and lifecycle tests for listener/subscription/resource APIs.
- [ ] Measure performance, allocation, startup, or memory only where the feature can materially affect them; record reproducible methodology and baseline.
- [ ] Keep examples compiling in CI. Verify consumer use from both Maven and Gradle.
- [ ] Review API and module dependencies for accidental JavaFX, platform, or third-party coupling.
- [ ] Update documentation and the decision record when implementation findings change the original scope or assumptions.

**Exit gate:** acceptance criteria pass; public contract and limitations are documented; no known critical lifecycle, threading, or compatibility issue remains.

## Phase 5 — Release readiness and first release

- [ ] Confirm supported JDK/OpenJFX matrix, JPMS behavior, platform constraints, and tested build tools.
- [ ] Review public API for naming, nullability, exceptions, binary/source compatibility expectations, and accidental commitments.
- [ ] Generate and inspect Javadocs; ensure all public entry points have useful documentation.
- [ ] Run the full clean build, tests, examples, and packaging checks from a clean checkout.
- [ ] Verify publication coordinates, repository metadata, license/notice files, checksums/signing requirements, and release credentials without committing secrets.
- [ ] Write release notes, installation instructions, known limitations, versioning policy, and a support/issue process.
- [ ] Publish a release only when the maintainer can support it. Otherwise mark it experimental and do not imply production readiness.
- [ ] Tag the release and record exact artifact coordinates and verification steps.

**Exit gate:** a new user can find, install, understand, run, and report an issue against the library using only repository documentation.

## Phase 6 — Maintain, evaluate, and decide what comes next

- [ ] Triage issues and security reports; define response expectations that match maintainer capacity.
- [ ] Keep supported-JDK CI current and periodically verify dependencies, licenses, and publishing configuration.
- [ ] Follow semantic versioning or document another explicit compatibility policy; provide migration notes for breaking changes.
- [ ] Reassess actual use, feedback, defects, and maintenance cost after the first release. Do not infer adoption from downloads alone.
- [ ] Decide to continue, narrow, transfer, or archive the library; document the decision and communicate status.
- [ ] Only then return to Phase 1 for another candidate. Do not add a second library merely to populate the opportunity map.

## Cross-cutting quality checklist

Apply the relevant items throughout the project, not just at release:

- [ ] Narrow scope, explicit non-goals, and evidence for a gap over standard Java/JavaFX APIs and mature alternatives.
- [ ] Clear thread, callback, ordering, error, cancellation, and resource ownership contracts.
- [ ] Correct module/dependency boundaries, JPMS behavior where claimed, and documented minimum versions.
- [ ] Unit, integration, failure, lifecycle/leak, and relevant accessibility coverage.
- [ ] Deterministic CI and reproducible build/package steps on supported environments.
- [ ] Runnable examples and verified Maven and Gradle consumption.
- [ ] Accessible, current documentation; API docs and migration/versioning guidance.
- [ ] Realistic maintenance, security, release, and support plan.

## Code development backlog — current experimental modules

These tasks improve the prototypes for evaluation; they do **not** imply that either module has passed the selection gate or should be released. First run the existing build and record its result. Keep public APIs provisional until the behavior and candidate decision are documented.

### Shared build and repository work

- [x] Run `mvn test` with JDK 17+ compatibility, record tool versions and outcome, and fix existing build failures before adding features (JDK 21.0.13 / Maven 3.9.16; 19 tests pass after correcting child-POM parent paths).
- [ ] Add a concise contributor/developer note with build, test, and module-specific commands; ensure the README accurately describes implemented behavior and known limitations.
- [ ] Add CI for the supported JDK baseline that runs the same clean Maven verification; consider newer supported JDKs after the baseline is reliable.
- [ ] Configure Maven compiler and test plugins explicitly in the modules (or verify inherited configuration is effective); add a clean/package verification to catch packaging issues.
- [ ] Decide whether these modules need `module-info.java`; test the decision with real consumer compilation rather than claiming JPMS support by assumption.
- [ ] Add compiling usage examples for each module and exercise them from tests or a small example project.
- [ ] Review all public API, naming, exception behavior, null handling, and Javadocs before treating these prototypes as stable.

### Lifecycle module: `modules/lifecycle`

- [x] Specify the `SubscriptionScope` contract: ownership transfer, reverse-order cleanup, idempotence, close-after-close behavior, late registration, thread safety, and exception aggregation (see class Javadoc and tests; cleanup executes on the closing thread).
- [ ] Decide and document ordering for resources registered from inside a cleanup callback. Add a test that fixes the chosen behavior, including interaction with resources already pending cleanup.
- [x] Add tests for `Error` behavior and late-registered cleanup failure causes; cleanup continues after `Error`, then rethrows the original `Error`.
- [x] Add tests for null resources and verify late-registration failures preserve their cause.
- [x] Add concurrent tests for `own()` racing with `close()` and multiple simultaneous `close()` calls; verify every resource is closed exactly once using barrier-started workers, without timing-based sleeps.
- [ ] Decide whether `close()` should catch `Exception` only or also attempt cleanup after an `Error`; document the policy and test it. Avoid swallowing fatal VM errors.
- [ ] Evaluate whether a returned registration/`Subscription` handle is needed to release one resource early; add it only for a demonstrated use case and define behavior after scope closure.
- [ ] Evaluate a named callback registration helper or JavaFX-specific listener helpers only after documenting a real ergonomic gap; keep the core JavaFX-free unless evidence supports an adapter.
- [ ] Add a usage example showing a view/controller owning listeners or subscriptions without retaining the view after disposal.
- [ ] Review synchronization and callback reentrancy with the stated contract; document that cleanup callbacks run outside the scope lock and identify which thread runs them.

### Preferences module: `modules/preferences`

- [ ] Specify behavior for absent values, malformed persisted values, rejected values, codec failures, backend failures, and default values. Decide whether malformed reads silently fall back, expose diagnostics, or offer a strict read API.
- [x] Add tests for codec throwing and invalid defaults; reads fall back on runtime codec/validator failures, while invalid key defaults are rejected at construction.
- [x] Test decoded values rejected by the validator; reads return the key default (covered by `malformedAndRejectedStoredValuesReturnDefault`).
- [x] Add tests for null key/value, codec returning null, and validator throwing; reads fall back while write-time validator exceptions propagate.
- [x] Improve test isolation with unique preference nodes and `finally`-based cleanup; tests do not depend on preexisting user preference contents.
- [x] Define key identity/storage naming: the backing node identifies keys by name, so callers must avoid reusing a name with incompatible types or codecs (documented on `TypedPreferences`).
- [x] Add boolean, long, and enum codecs with round-trip and malformed-input tests; keep custom codec support and avoid an oversized catalog.
- [ ] Consider optional-value handling, schema/version migrations, and key renaming only after a concrete migration scenario is documented; do not silently change existing stored data.
- [ ] Decide whether `put` should flush automatically (currently it does not); document the durability and performance implications, and test explicit `flush()` behavior where practical.
- [ ] Document `Preferences` storage limits, platform/backend variability, security limitations (not for secrets), and behavior when reads/writes/flush fail.
- [ ] Add a usage example showing key declaration, validation, fallback behavior, and an explicit persistence/flush point.
- [ ] Compare this wrapper against direct JDK `Preferences`, `Properties`, and relevant maintained libraries; record what the typed facade materially improves before expanding its API.

### Prototype evaluation and completion criteria

- [ ] For each module, link a research brief and record go/defer/reject; implementation polish alone is not evidence of user demand.
- [ ] Turn the chosen module's documented contract into a focused acceptance test list; do not add speculative APIs before those tests pass.
- [ ] Verify artifacts and examples work for a downstream Maven consumer; verify Gradle consumption if it remains a project requirement.
- [ ] Reassess module names, package names, Maven coordinates, license, and support promises before any publication or compatibility commitment.

## Current status

- [x] Research-only status and hypothesis caveat are stated in `README.md`.
- [x] Research brief, comparison rubric, experiment handoff, and prototype validation documents exist.
- [x] Initial experimental Maven modules exist for lifecycle cleanup and typed preferences (`modules/lifecycle`, `modules/preferences`); this was an exploratory implementation, not evidence that either passed the selection gate.
- [x] Use JDK 21.0.13 and Maven 3.9.16, run `mvn test`, and fix build/test issues (19 tests pass; Java 17 release target).
- [ ] Complete Phase 1 comparison and decision work for these candidates; explicitly decide whether to retain, revise, or remove each module.
- [ ] No production library has been selected or declared ready for release.
