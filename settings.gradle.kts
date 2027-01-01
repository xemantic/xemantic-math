pluginManagement {
    includeBuild("build-logic")
}

rootProject.name = "xemantic-math"

include(
    ":xemantic-math-core",
    ":xemantic-math-noise",
    ":xemantic-math-test",
    ":xemantic-math-transform",
    ":xemantic-math-benchmarks",
)
