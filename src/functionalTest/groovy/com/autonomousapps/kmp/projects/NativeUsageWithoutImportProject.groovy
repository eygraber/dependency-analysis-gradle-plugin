// Copyright (c) 2026. Tony Robalik.
// SPDX-License-Identifier: Apache-2.0
package com.autonomousapps.kmp.projects

import com.autonomousapps.kit.GradleProject
import com.autonomousapps.kit.Source
import com.autonomousapps.model.Advice
import com.autonomousapps.model.ProjectAdvice

import static com.autonomousapps.AdviceHelper.*
import static com.autonomousapps.kit.gradle.Dependency.implementation

final class NativeUsageWithoutImportProject extends AbstractKmpProject {

  final GradleProject gradleProject

  NativeUsageWithoutImportProject() {
    super(KOTLIN_VERSION)
    this.gradleProject = build()
  }

  private GradleProject build() {
    return newGradleProjectBuilder(GradleProject.DslKind.KOTLIN)
      .withRootProject { r ->
        r.withBuildScript { bs ->
          bs.plugins(plugins.dependencyAnalysis, plugins.kotlinMultiplatformNoApply)
        }
      }
      .withSubproject('consumer') { s ->
        s.sources = consumerSources()
        s.withBuildScript { bs ->
          bs.plugins(kmpLibrary)
          bs.kotlinKmp { k ->
            k.jvm()
            k.iosArm64()
            k.sourceSets { sourceSets ->
              sourceSets.commonMain { commonMain ->
                commonMain.dependencies(implementation(':producer'))
              }
            }
          }
        }
      }
      .withSubproject('producer') { s ->
        s.sources = producerSources()
        s.withBuildScript { bs ->
          bs.plugins(kmpLibrary)
          bs.kotlinKmp { k ->
            k.jvm()
            k.iosArm64()
          }
        }
      }
      .write()
  }

  private static List<Source> consumerSources() {
    return [
      Source
        .kotlin(
          '''
            package producer

            class IosConsumer {
              fun consume(): Int = Producer().produce()
            }
          '''
        )
        .withSourceSet('iosMain')
        .build(),
      Source
        .kotlin(
          '''
            package consumer

            import producer.Producer

            class JvmConsumer {
              fun consume(): Int = Producer().produce()
            }
          '''
        )
        .withSourceSet('jvmMain')
        .build(),
    ]
  }

  private static List<Source> producerSources() {
    return [
      Source
        .kotlin(
          '''
            package producer

            class Producer {
              fun produce(): Int = 1
            }
          '''
        )
        .withSourceSet('commonMain')
        .build(),
    ]
  }

  Set<ProjectAdvice> actualBuildHealth() {
    return actualProjectAdvice(gradleProject)
  }

  private final Set<Advice> consumerAdvice = [
    Advice.ofChange(projectCoordinates(':producer'), 'commonMainImplementation', 'iosMainImplementation'),
    Advice.ofAdd(projectCoordinates(':producer'), 'jvmMainImplementation'),
  ]

  final Set<ProjectAdvice> expectedBuildHealth = [
    projectAdviceForDependencies(':consumer', consumerAdvice),
    emptyProjectAdviceFor(':producer'),
  ]
}
