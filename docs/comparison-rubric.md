# Existing-solution comparison rubric

Use this rubric before proposing a new companion library. Compare the candidate against Java/JDK and JavaFX APIs as well as third-party projects. Record source links and the date checked; unknown is a valid result. Scores guide discussion and are not proof that a project is good or bad.

## Evaluation dimensions

| Dimension | Questions |
|---|---|
| Problem coverage | Does it solve the specific workflow, including edge cases, or only a neighboring problem? |
| Maintenance | Is there recent release/activity, issue response, and a credible compatibility policy? Check repository and release history. |
| License | Is the license explicit and compatible with intended use? Verify the actual license text. |
| JDK / JavaFX compatibility | Which versions are tested? Is it tied to an old JavaFX/JDK release? |
| JPMS | Is there a usable module name? Are dependencies and reflective access documented? |
| Dependency and footprint | What transitive dependencies, startup/memory costs, and platform requirements are introduced? |
| API and semantics | Are threading, errors, cancellation, ownership, and compatibility clearly specified? |
| Adoption friction | Are Maven/Gradle examples, documentation, migration guidance, and runnable samples available? |
| Tests and quality | Are correctness, lifecycle, platform, accessibility, and performance claims tested? |
| Extensibility / lock-in | Can it interoperate with standard JDK/JavaFX types, or does it impose a framework/ecosystem? |

## Optional scoring

Score each dimension 0–3: `0` unknown/not assessed, `1` weak, `2` adequate, `3` strong. Do not total scores blindly: license incompatibility or an unmet core requirement can disqualify a solution regardless of score. Include short evidence for every nonzero rating.

## Comparison record

| Candidate solution | Coverage | Maintenance | License | Versions / JPMS | Dependencies | Adoption | Evidence / checked date |
|---|---:|---:|---|---|---|---:|---|
| JDK / JavaFX baseline | | | | | | | |
| | | | | | | |

## Decision prompts

- Is the uncovered need real and recurring, or can guidance/examples address it?
- Can an existing project be extended or improved instead of creating another library?
- Is a JavaFX-free core useful, or would it add needless module complexity?
- What concrete test or benchmark would show the proposed solution is better?
- Who maintains it, and what happens if that capacity disappears?
