pluginManagement {
    val viaductVersion: String by settings

    repositories {
        mavenLocal()
        // 4.0.0 release candidates are published to the Central snapshot repository only.
        maven("https://central.sonatype.com/repository/maven-snapshots/")
        mavenCentral()
        gradlePluginPortal()
    }

    plugins {
        id("com.airbnb.viaduct.settings-gradle-plugin") version viaductVersion
        id("com.airbnb.viaduct.kotlinapi") version viaductVersion
        id("com.airbnb.viaduct.javaapi") version viaductVersion
    }
}

buildscript {
    // This graph is separate from project plugin classpaths; both need the security patch.
    val buildToolJacksonVersion: String by settings
    val buildToolGuavaVersion: String by settings
    configurations.all {
        resolutionStrategy.force(
            "com.fasterxml.jackson:jackson-bom:$buildToolJacksonVersion",
            "com.google.guava:guava:$buildToolGuavaVersion",
        )
    }
}

plugins {
    id("com.airbnb.viaduct.settings-gradle-plugin")
    id("com.airbnb.viaduct.kotlinapi") apply false
    id("com.airbnb.viaduct.javaapi") apply false
}

rootProject.name = "viaduct-blogging-app"

// Plain Gradle modules — they carry no Viaduct resolvers, so they stay outside the topology.
include(":modules:ai")
include(":modules:shared")
include(":modules:analytics-persistence")

// The root project is both the application and a Viaduct module, so it appears twice below.
includeViaductApplication {
    usePlugin("com.airbnb.viaduct.kotlinapi")
    usePlugin("com.airbnb.viaduct.javaapi")
    project(":")
    modulePackagePrefix("org.tuchscherer.viadapp")

    includeModule {
        project(":")
        modulePackageSuffix("resolvers")
    }
    includeModule {
        project(":modules:analytics")
        modulePackageSuffix("analytics")
    }
    includeModule {
        project(":modules:checkedlist")
        modulePackageSuffix("checkedlist")
    }
}

dependencyResolutionManagement {
    repositories {
        mavenLocal()
        maven("https://central.sonatype.com/repository/maven-snapshots/")
        mavenCentral()
        gradlePluginPortal()
    }
    versionCatalogs {
        create("libs")
    }
}
