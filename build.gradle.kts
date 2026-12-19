plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
}

polyfrost {
    oneconfig()
    modJson {
        onlyOn("ornithe") { accessWidener() }
    }
}
