// Copyright (c) 2026. Tony Robalik.
// SPDX-License-Identifier: Apache-2.0
package com.autonomousapps.kmp

import com.autonomousapps.kmp.projects.NativeAbiWithoutImportProject

import static com.autonomousapps.utils.Runner.build
import static com.google.common.truth.Truth.assertThat

final class NativeAbiWithoutImportSpec extends AbstractKmpSpec {

  def "does not add a commonMain api dependency to iosArm64Main when the ABI uses it without an import (#gradleVersion)"() {
    given:
    def project = new NativeAbiWithoutImportProject()
    gradleProject = project.gradleProject

    when:
    build(gradleVersion, gradleProject.rootDir, ':buildHealth')

    then:
    assertThat(project.actualBuildHealth()).containsExactlyElementsIn(project.expectedBuildHealth)

    where:
    gradleVersion << gradleVersions()
  }
}
