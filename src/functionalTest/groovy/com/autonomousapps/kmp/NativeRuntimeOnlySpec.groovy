// Copyright (c) 2026. Tony Robalik.
// SPDX-License-Identifier: Apache-2.0
package com.autonomousapps.kmp

import com.autonomousapps.kmp.projects.NativeRuntimeOnlyProject

import static com.autonomousapps.utils.Runner.build
import static com.google.common.truth.Truth.assertThat

final class NativeRuntimeOnlySpec extends AbstractKmpSpec {

  def "does not fail when a native source set has a transitive service loader and an unused dependency (#gradleVersion)"() {
    given:
    def project = new NativeRuntimeOnlyProject()
    gradleProject = project.gradleProject

    when:
    build(gradleVersion, gradleProject.rootDir, ':buildHealth')

    then:
    assertThat(project.actualConsumerAdvice()).isEqualTo(project.expectedConsumerAdvice)

    where:
    gradleVersion << gradleVersions()
  }
}
