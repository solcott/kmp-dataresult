---
paths:
  - "*/src/*Test/**"
---

# Tests

- Use `kotlin.test`, `runTest`, Turbine, Molecule (`moleculeFlow(RecompositionMode.Immediate)`) and
  Circuit's `presenterTestOf`.
- Every test goes in `commonTest`, Molecule and `presenterTestOf` ones included. They run on js and
  wasmJs too, but only on Molecule >= 2.3.0: 2.2.0 read `window.performance`, which throws under
  Node. That error looked like a missing frame clock, but the clock was never the problem.
- `uistate-circuit`'s wasmJs test tasks are disabled: circuit-test's Compose UI imports
  `skiko.mjs`, which isn't packaged for the test. Its js runner covers the web.
- `:<module>:jvmTest --tests '<fqcn>'` is the fastest runner. Browser test tasks
  (`jsBrowserTest`, `wasmJsBrowserTest`) need Chrome; the Node ones don't.
