plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
    kotlin("plugin.compose")
}

polyfrost {
    oneconfig()
    modJson {
        onlyOn("ornithe") { accessWidener() }
    }
}
