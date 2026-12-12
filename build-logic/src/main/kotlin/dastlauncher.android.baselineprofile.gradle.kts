// Generates and merges the Baseline Profile. The plugin lives on this build's classpath, so modules apply it through
// this wrapper rather than by its own id.
plugins {
    id("androidx.baselineprofile")
}
