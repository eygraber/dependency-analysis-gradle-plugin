// Copyright (c) 2026. Tony Robalik.
// SPDX-License-Identifier: Apache-2.0
package com.autonomousapps.kmp

import com.autonomousapps.kmp.projects.NativeCompilerPluginProject

import static com.autonomousapps.utils.Runner.build
import static com.google.common.truth.Truth.assertThat

final class NativeCompilerPluginSpec extends AbstractKmpSpec {

  def "a dependency that only compiler plugin code uses in iosMain is used (#gradleVersion)"() {
    given:
    def project = new NativeCompilerPluginProject()
    gradleProject = project.gradleProject

    when:
    build(gradleVersion, gradleProject.rootDir, ':buildHealth')

    then:
    assertThat(project.actualBuildHealth()).containsExactlyElementsIn(project.expectedBuildHealth)

    where:
    gradleVersion << [GRADLE_LATEST]
  }
}
