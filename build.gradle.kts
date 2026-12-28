// Shared setup lives in the convention plugins in build-logic; each module applies the ones it needs.
plugins {
    // Loads build-logic and the plugins it brings once, for all modules. Without this, modules that apply different
    // plugins get separate copies of the Kotlin plugin, and the build fails on its shared iOS service.
    id("idontknow.kmp.library") apply false
}
