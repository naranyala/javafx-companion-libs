# Experiment-to-library workflow

Use [JavaFX GUI Exploration](https://github.com/naranyala/java-javafx-gui-exploration) to investigate JavaFX behavior and user workflows. Use this repository for reusable-library research and API decisions. An experiment is evidence, not an automatic reason to create a library.

## Workflow

1. **Spot recurring friction.** Record who encounters it, how often, current workarounds, and evidence (issues, forum threads, or developer interviews).
2. **Create a focused experiment** in the exploration repository using its conventions. Keep it self-contained and answer one main question.
3. **Establish a baseline.** Demonstrate standard JDK/JavaFX APIs and compare existing libraries. Record versions, behavior, and limitations; avoid assumptions based only on names or README claims.
4. **Record findings.** Copy the [research brief template](research-brief-template.md) into a candidate brief or fill it in as a linked issue. Use the [comparison rubric](comparison-rubric.md).
5. **Decide explicitly.** Proceed, gather evidence, defer, or reject. Prefer documentation or an upstream contribution when that resolves the problem.
6. **Prototype narrowly.** If evidence supports it, define scope, non-goals, semantics, module boundaries, compatibility, and tests before implementation.
7. **Promote only after validation.** Test Maven and Gradle adoption, lifecycle/thread correctness, supported platforms, and maintenance feasibility. A successful prototype still does not imply a production release.

## Suggested handoff record

Link both repositories and capture:

- Problem statement and target workflow.
- Exploration folder/commit and reproduction steps.
- JDK, OpenJFX, OS, and build tool versions.
- Standard API and third-party alternatives tested.
- Findings, limitations, and unresolved questions.
- Go/no-go decision and next action.

Keep learning material and GUI-specific prototypes in the exploration repository. Keep this repository focused on cross-project research, reusable APIs, comparison evidence, and eventual library implementations.
