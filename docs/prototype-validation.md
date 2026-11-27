# Prototype validation plan

This plan turns the current `05`–`07` GUI Exploration prototypes into evidence that can inform decisions here. They remain experiments in the other repository; do not copy their classes into a production library before build/test verification and comparison with existing solutions.

## Gate 0: reproducibility

For each experiment, record the repository commit, JDK/OpenJFX/Maven versions, operating system, exact commands, and output. Build all three standalone Maven projects. Add them to CI only after local commands and dependency resolution are known. Keep GUI rendering checks distinct from pure-Java unit tests.

**Exit:** a clean checkout can build each experiment in a documented environment, or a precise blocker is recorded.

## `05-async-task-lifecycle`

Current documented baseline: JavaFX `Task` delivers state changes/terminal handlers on the FX thread; cancellation is cooperative; generation tokens can suppress obsolete results.

| Scenario | Verify | Evidence / decision |
|---|---|---|
| Success | Value, progress, and terminal handler behavior | Confirm UI updates occur on FX thread |
| Failure | Exception availability and terminal state handling | No swallowed or duplicated error reporting |
| Cancellation | Cancellation before start, during interruptible work, and during cooperative work | Document interruption and `isCancelled()` behavior |
| Superseded request | Older operation finishes after a newer one | Older result cannot overwrite current UI state when policy requires latest-wins |
| Thread ownership | Worker and callbacks | State explicitly which code runs on worker vs FX thread |
| Executor lifecycle | App/view shutdown with work in flight | Define who shuts down executor and what happens to pending work |
| Alternatives | Same use case using `Task`, `Service`, and `CompletableFuture` | Identify a specific composition gap, if any; otherwise recommend built-ins |

Do not add retries, timeouts, or a general reactive layer unless the experiment demonstrates a repeated use case and semantics that existing APIs do not handle cleanly.

## `06-controller-lifecycle` / `SubscriptionScope`

Current prototype owns `AutoCloseable` values, closes in reverse registration order, and aggregates close failures. Validate these semantics before proposing a general lifecycle utility.

| Scenario | Verify |
|---|---|
| Normal close | Every resource closes exactly once in reverse ownership order |
| Idempotence | Repeated `close()` does not close resources again |
| Late registration | Owning a resource after closure immediately disposes it; specify how disposal failure is reported |
| Multiple failures | Remaining resources still close and failures are observable/suppressed consistently |
| Reentrant cleanup | A resource registers or closes resources during its own `close()`; behavior is defined and does not corrupt ordering |
| Concurrency | Concurrent `own`/`close` calls have documented semantics; avoid holding a lock around arbitrary external cleanup if that creates blocking/deadlock risk |
| JavaFX ownership | Listener removal, binding unbind, event-handler removal, and task cancellation adapters are correct and type-safe |
| View recreation | Repeatedly create/dispose views and verify old listeners no longer fire; use weak references/heap tooling only where reliable |

Compare plain `AutoCloseable`, explicit JavaFX `removeListener`/`unbind`, and existing lifecycle/disposable utilities. A cleanup stack may be adequate; avoid a framework or JavaFX dependency in the core unless needed.

## `07-typed-preferences`

Current prototype models keys with name/default/codec/validator and reads/writes strings through JDK `Preferences`. It falls back on malformed or invalid stored values. The current sample is not evidence that migrations or reliable persistence are solved.

| Scenario | Verify |
|---|---|
| Defaults | Missing key returns the declared default |
| Codec round-trip | Supported types encode/decode expected values, including boundary cases |
| Malformed storage | Decode errors and values rejected by validation follow a documented policy |
| Writes | Invalid values are rejected and storage exceptions are surfaced predictably |
| Key validity | Blank names, duplicate names, and incompatible key definitions have explicit behavior |
| Persistence | Use a unique temporary/user node; verify flush/restart behavior and clean up test state |
| Storage limits/failures | Handle `Preferences` size limits, security restrictions, backing-store failures, and `flush()` semantics |
| Schema evolution | Determine whether migrations/versioning are required by actual users; do not add them speculatively |
| Backend comparison | Compare JDK `Preferences` with `Properties`/file-backed storage and established configuration libraries |
| UI integration | If useful, add optional JavaFX binding without making storage core depend on JavaFX |

Avoid silently masking all storage/decode errors if callers need to diagnose corrupt or unavailable preferences; measure this tradeoff with concrete UX requirements.

## Decision record per candidate

For each candidate, complete a [research brief](research-brief-template.md) with:

- Experiment commit and reproducible test results.
- Existing API/library comparisons using the [rubric](comparison-rubric.md), with source links and checked dates.
- User need and evidence beyond the prototype author's own use.
- Identified gap, smallest API that closes it, and explicit non-goals.
- Decision: library prototype, documentation/example only, upstream contribution, defer, or reject.

Passing these checks validates the experiment, not the need for a published library. Library implementation still has to pass the quality gates in [`TODOS.md`](../TODOS.md).
