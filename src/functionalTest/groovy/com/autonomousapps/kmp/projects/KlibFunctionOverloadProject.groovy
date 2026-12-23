// Copyright (c) 2026. Tony Robalik.
// SPDX-License-Identifier: Apache-2.0
package com.autonomousapps.kmp.projects

import com.autonomousapps.kit.GradleProject
import com.autonomousapps.kit.Source
import com.autonomousapps.model.ProjectAdvice

import static com.autonomousapps.AdviceHelper.actualProjectAdvice
import static com.autonomousapps.AdviceHelper.emptyProjectAdviceFor
import static com.autonomousapps.kit.gradle.Dependency.api
import static com.autonomousapps.kit.gradle.Dependency.implementation

final class KlibFunctionOverloadProject extends AbstractKmpProject {

  final GradleProject gradleProject

  KlibFunctionOverloadProject() {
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
                commonMain.dependencies(implementation(':declared'))
              }
            }
          }
        }
      }
      .withSubproject('declared') { s ->
        s.sources = declaredSources()
        s.withBuildScript { bs ->
          bs.plugins(kmpLibrary)
          bs.kotlinKmp { k ->
            k.jvm()
            k.iosArm64()
            k.sourceSets { sourceSets ->
              sourceSets.commonMain { commonMain ->
                commonMain.dependencies(api(':transitive'))
              }
            }
          }
        }
      }
      .withSubproject('transitive') { s ->
        s.sources = transitiveSources()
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
            package consumer

            import producer.produce

            class Consumer {
              fun consume(): Int = produce("value")
            }
          '''
        )
        .withSourceSet('commonMain')
        .build(),
    ]
  }

  private static List<Source> declaredSources() {
    return [
      Source
        .kotlin(
          '''
            package producer

            import transitive.Transitive

            fun produce(value: String): Int = value.length

            fun produce(value: Transitive): Int = produce(value.value)
          '''
        )
        .withPath('producer', 'Declared')
        .withSourceSet('commonMain')
        .build(),
    ]
  }

  private static List<Source> transitiveSources() {
    return [
      Source
        .kotlin(
          '''
            package transitive

            class Transitive(val value: Int)
          '''
        )
        .withPath('transitive', 'Transitive')
        .withSourceSet('commonMain')
        .build(),
      Source
        .kotlin(
          '''
            package producer

            fun produce(value: Int): Int = value
          '''
        )
        .withPath('producer', 'TransitiveProduce')
        .withSourceSet('commonMain')
        .build(),
    ]
  }

  Set<ProjectAdvice> actualBuildHealth() {
    return actualProjectAdvice(gradleProject)
  }

  final Set<ProjectAdvice> expectedBuildHealth = [
    emptyProjectAdviceFor(':consumer'),
    emptyProjectAdviceFor(':declared'),
    emptyProjectAdviceFor(':transitive'),
  ]
}
