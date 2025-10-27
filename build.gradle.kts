// ✅ 루트 build.gradle.kts (C:\Projects\PatrolManager_v82\build.gradle.kts)

plugins {
    id("com.android.application") version "8.7.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.25" apply false
}

task<Delete>("clean") {
    delete(rootProject.buildDir)
}
