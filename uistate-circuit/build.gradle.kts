plugins {
  id("kmp-library")
  id("kmp-published")
  // Applied by id with no version: the root buildscript classpath decides which compose compiler
  // plugin this gets, because AGP 9 would otherwise supply an older pinned one.
  id("org.jetbrains.kotlin.plugin.compose")
}

kotlin {
  // Matches the other modules' target set -- circuit-retained publishes macosArm64 too. See the
  // note in `kmp-library` for why it isn't in the shared set.
  macosArm64()

  sourceSets {
    commonMain.dependencies {
      // `api` throughout: ContentState (uistate) is the return type, Flow<Outcome<T>> (dataresult)
      // the parameter, @Composable adds the Composer (composeRuntime), and produceRetainedState's
      // ProduceStateScope leaks through the inline machinery. dataresult, uistate and
      // composeRuntime also come through uistate-compose, but dependency analysis requires a
      // direct use to be declared directly.
      api(project(":dataresult"))
      api(project(":uistate"))
      // `uistate-compose` as well as `uistate`: it holds the fold both variants share.
      api(project(":uistate-compose"))
      api(libs.circuit.retained)
      api(libs.composeRuntime)
      api(libs.kotlinx.coroutines.core)

      // `implementation`: `@Stable` on Paging is read by this module's Compose compiler, and
      // consumers get its stability from the compiled class, not from the annotation. Declared
      // even though composeRuntime brings it, because dependency analysis requires a direct use
      // to be declared directly.
      implementation(libs.composeRuntimeAnnotations)
    }

    commonTest.dependencies {
      implementation(kotlin("test"))
      // The presenter under test returns a CircuitUiState, so the tests use circuit-runtime
      // directly. circuit-test brings it in only transitively.
      implementation(libs.circuit.runtime)
      implementation(libs.circuit.test)
      implementation(libs.kotlinx.coroutines.test)
      implementation(libs.turbine)
    }
  }
}

// `presenterTestOf` runs on Molecule, and circuit-test brings in 2.2.0. On js and wasmJs that
// version reads `window.performance` for frame times, which throws under Node, so raise it to
// 2.3.0. A constraint, not a dependency: the tests never call Molecule directly.
dependencies { constraints { add("commonTestImplementation", libs.molecule.runtime) } }

// The tests compile for wasmJs but its test bundle doesn't load. circuit-test brings in Compose UI,
// and on wasmJs that imports `skiko.mjs`, which this build doesn't unpack into the test package.
// Node fails with ERR_MODULE_NOT_FOUND before any test starts. js has no such import, and
// nothing here is wasm-specific, so js stands in for the web. (The frame clock was never the
// problem; see `kmp-library`.)
tasks.withType<org.jetbrains.kotlin.gradle.targets.js.testing.KotlinJsTest>().configureEach {
  if (name.startsWith("wasmJs")) enabled = false
}
