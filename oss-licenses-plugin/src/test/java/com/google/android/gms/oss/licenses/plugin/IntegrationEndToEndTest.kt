/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.android.gms.oss.licenses.plugin

import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * Robust E2E test that executes the standalone integration-app across the AGP version matrix.
 * It uses the "Twin Wrapper" architecture defined in integration-app/ directory.
 */
abstract class IntegrationEndToEndTest(private val agpVersion: String, private val gradleVersion: String) {

    @get:Rule
    val tempDirectory: TemporaryFolder = TemporaryFolder()

    private lateinit var projectDir: File
    private lateinit var integrationAppSourceDir: File

    @Before
    fun setup() {
        projectDir = tempDirectory.newFolder("integration-app")
        
        // Find the source integration app directory (now next to src)
        val currentDir = File(System.getProperty("user.dir"))
        integrationAppSourceDir = File(currentDir, "integration-app")
        
        if (!integrationAppSourceDir.exists()) {
            throw IllegalStateException("Integration app source not found at: ${integrationAppSourceDir.absolutePath}")
        }

        // Copy everything to the temporary directory
        integrationAppSourceDir.copyRecursively(projectDir, overwrite = true)
    }

    @Test
    fun testIntegrationAppTestsPass() {
        val agpMajorMinor = agpVersion.substringBeforeLast(".")
        val isLegacy = agpMajorMinor < "8.9"
        
        // Select the appropriate project directory based on the AGP version
        val buildDir = if (isLegacy) File(projectDir, "legacy") else projectDir
        
        val runner = GradleRunner.create()
            .withProjectDir(buildDir)
            .withGradleVersion(gradleVersion)
            .withArguments(":app:testReleaseUnitTest", "-s")

        // Standardize on JDK 21 for E2E runs to avoid JDK 24+ incompatibilities with older Gradle
        val jdk21Path = "/usr/lib/jvm/java-21-openjdk-amd64"
        if (File(jdk21Path).exists()) {
            val env = System.getenv().toMutableMap()
            env["JAVA_HOME"] = jdk21Path
            runner.withEnvironment(env)
        }

        val result = runner.build()
            
        Assert.assertEquals(TaskOutcome.SUCCESS, result.task(":app:testReleaseUnitTest")?.outcome)
    }
}

class IntegrationEndToEndTest_AGP80_G80 : IntegrationEndToEndTest("8.0.0", "8.0")
class IntegrationEndToEndTest_AGP82_G82 : IntegrationEndToEndTest("8.2.0", "8.2")
class IntegrationEndToEndTest_AGP87_G89 : IntegrationEndToEndTest("8.7.0", "8.9")
class IntegrationEndToEndTest_AGP810_G811 : IntegrationEndToEndTest("8.10.0", "8.11.1")
class IntegrationEndToEndTest_AGP812_G814 : IntegrationEndToEndTest("8.12.2", "8.14")
class IntegrationEndToEndTest_AGP90_G90 : IntegrationEndToEndTest("9.0.0-alpha03", "9.0.0")
class IntegrationEndToEndTest_AGP91_G931 : IntegrationEndToEndTest("9.1.0-alpha05", "9.3.1")
