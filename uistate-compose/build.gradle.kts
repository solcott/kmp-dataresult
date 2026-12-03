plugins {
  id("kmp-library")
  id("kmp-published")
  // Applied by id with no version: the root buildscript classpath decides which compose compiler
  // plugin this gets, because AGP 9 would otherwise supply an older pinned one.
  id("org.jetbrains.kotlin.plugin.compose")
}

kotlin {
  // Matches the other modules' target set -- the androidx Compose runtime publishes macosArm64 too.
  // See the note in `kmp-library` for why it isn't in the shared set.
  macosArm64()

  sourceSets {
    // `api` throughout: ContentState and MutableState are in the signatures, Flow<Outcome<T>> is
    // the parameter, and `retain` is what callers are relying on for retention.
    commonMain.dependencies {
      // Declared here even though uistate re-exports it, because Outcome is in this module's own
      // signatures (the Flow<Outcome<T>> parameter).
      api(project(":dataresult"))
      api(project(":uistate"))
      api(libs.composeRuntime)
      api(libs.composeRuntimeRetain)
      api(libs.kotlinx.coroutines.core)
    }

    // Every test runs on every target, web included. The composables run under Molecule's
    // `RecompositionMode.Immediate`, whose clock is common code. It needs Molecule 2.3.0 on js and
    // wasmJs: 2.2.0 read `window.performance` for frame times, which throws under Node.
    commonTest.dependencies {
      implementation(libs.kotlinx.coroutines.test)
      implementation(libs.molecule.runtime)
      implementation(libs.turbine)
    }
  }
}
