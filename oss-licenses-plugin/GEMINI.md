# Gemini Developer Guide: OSS Licenses Plugin

This document provides essential information for AI agents and developers working on the `oss-licenses-plugin` and its integration tests.

## Integration Test Harness Architecture

The project uses a **Twin Wrapper** architecture to test the plugin across fundamentally incompatible Gradle and AGP versions while sharing the same application source code.

### Directory Structure
*   `oss-licenses-plugin/integration-app/`: The **Modern** build environment.
    *   **Gradle:** 9.4.0
    *   **AGP:** 9.0.0
    *   **SDK:** 36
    *   **Target:** Current stable/bleeding-edge versions.
*   `oss-licenses-plugin/integration-app/legacy/`: The **Legacy** build environment.
    *   **Gradle:** 8.0
    *   **AGP:** 8.0.0
    *   **SDK:** 33
    *   **Target:** Minimum supported baselines.
*   `oss-licenses-plugin/integration-app/app/`: The **Shared Source Code**.
    *   Contains the actual Android application and Robolectric tests used by both environments.

### Running Tests Standalone

#### Modern Build
```bash
cd oss-licenses-plugin/integration-app
./gradlew clean :app:test
```

#### Legacy Build
Note: Requires JDK 17. You can install it via:
- **Linux:** `sudo apt-get install openjdk-17-jdk`
- **macOS:** `brew install openjdk@17`
- **Any Platform:** [SDKMAN!](https://sdkman.io/) is recommended: `sdk install java 17.0.10-tem`

Run with your local JDK 17 path:
```bash
cd oss-licenses-plugin/integration-app/legacy
JAVA_HOME=/path/to/your/jdk17 ./gradlew clean :app:testReleaseUnitTest
```

### Local Repository Injection
The integration apps are configured to automatically pick up the locally built plugin if it has been published to the project's internal repository.
1.  **Publish:** `cd oss-licenses-plugin && ./gradlew publish`
2.  **Usage:** The apps' `settings.gradle.kts` look for `../build/repo` (modern) or `../../build/repo` (legacy).
3.  **Library Override:** To test with a local version of the `play-services-oss-licenses` runtime library, pass the `libraryRepoPath` property:
    `./gradlew :app:test -PlibraryRepoPath=/path/to/your/m2repo`

### Test Separation (V1 vs V2)
Because the legacy environment uses older library versions that lack the Compose-based V2 Activity, tests are split:
*   `OssLicensesV1IntegrationTest.kt`: Standard Espresso tests for the original activity.
*   `OssLicensesV2IntegrationTest.kt`: Compose tests for the V2 activity.
*   **Exclusion Logic:** `app/build.gradle.kts` contains a `tasks.withType<KotlinCompile>` block that excludes the V2 test from the build if the `excludeV2Test=true` property is set (defined in `legacy/gradle.properties`).

## Known Issues & baselines
*   **V2 Title Bug:** There is a known bug in the library where the activity title is not correctly set via Intent extras. The `OssLicensesV2IntegrationTest` contains a **non-blocking** assertion that documents this failure.
*   **Implicit Dependency Bug:** A bug was identified where the cleanup task lacked a declared dependency on the generation tasks. This was fixed by adding `mustRunAfter` constraints in `OssLicensesPlugin.groovy`.
*   **Issue 358:** High-signal tests in the integration app are designed to reproduce reports of missing licenses. Currently, resource loading is passing across the established baselines.

## Future TDD
When a fix for the V2 Title bug is provided via a local repository, use the `libraryRepoPath` flag to point the integration app to it and verify that the "NON-BLOCKING FAILURE" in the logs disappears.
