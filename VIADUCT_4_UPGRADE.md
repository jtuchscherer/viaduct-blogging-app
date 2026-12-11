# Viaduct 4.0 upgrade

Upgraded from 3.0.0 to **4.0.0-rc.1-SNAPSHOT** on December 4, 2026, to try the new
plugin architecture. Release candidates are published only to the Central snapshot
repository, so `settings.gradle.kts` adds it for both plugin and library resolution.
Drop it once 4.0.0 reaches Maven Central and the Plugin Portal.

## Build changes

- **Application plugin retired.** `com.airbnb.viaduct.application-gradle-plugin` is gone.
  Settings now declares the language bindings it needs:
  `com.airbnb.viaduct.kotlinapi` and `com.airbnb.viaduct.javaapi` (versioned in
  `pluginManagement`, `apply false` in `plugins`, enabled with `usePlugin(...)` inside
  `includeViaductApplication`). Both are needed because the app has Kotlin and Java modules.
- **Kotlin module plugin renamed** to `com.airbnb.viaduct.module-kotlin-gradle-plugin`
  (catalog alias `viaduct-module`). The Java module plugin keeps its ID.
- **Java GRT dependency.** The `viaductJavaGRTClasses` configuration no longer exists. GRT
  jars are ordinary `java-api`/`java-runtime` variants carrying the capability
  `com.airbnb.viaduct:java-grt`, so the root requests it with
  `project(":") { capabilities { requireCapability(...) } }`.

## Runtime API changes

- `Viaduct.execute` and `executeAsync` now return `ExecutionResult.Standard`;
  `ExecutionResult` is a sealed interface. `GuardedViaduct`, `SchemaRoutingExecutor` and the
  tests use `Standard`, and `GuardedViaduct` implements the new `reactiveExecute`
  (experimental) with the same complexity check.
- `Standard` adds `isDataPresent`. A rejected query reports `true`, matching the explicit
  `data: null` that `toSpecification()` already emitted.

## Not affected

`ViaductBuilder`, `SharedTenantModuleInjectorFactory`, `KoinTenantCodeInjector`, generated
resolver-base packages, `SchemaScopeInfo.fromResources()` and `SchemaFactory.fromResources()`
needed no changes.
