// Room 3 code generation for a shared module. The compiler has to be added per target; there is no "all targets".
plugins {
    id("idontknow.kmp.library")
    id("com.google.devtools.ksp")
    id("androidx.room3")
}

kotlin {
    compilerOptions {
        // Room's database constructor is an `expect object`, which Kotlin still warns about.
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
}

room3 {
    // Committed: migrations are generated from and tested against these files (kmp-conventions, Storage).
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    listOf("kspAndroid", "kspIosArm64", "kspIosSimulatorArm64", "kspJvm", "kspJvmTest").forEach { configuration ->
        add(configuration, catalogLibrary("room-compiler"))
    }
}
