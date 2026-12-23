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

final class NativeActualTypealiasProject extends AbstractKmpProject {

  final GradleProject gradleProject

  NativeActualTypealiasProject() {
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
                commonMain.dependencies(implementation(':driver'))
              }
            }
          }
        }
      }
      .withSubproject('driver') { s ->
        s.sources = driverSources()
        s.withBuildScript { bs ->
          bs.plugins(kmpLibrary)
          bs.kotlinKmp { k ->
            k.jvm()
            k.iosArm64()
            k.sourceSets { sourceSets ->
              sourceSets.iosMain { iosMain ->
                iosMain.dependencies(api(':native'))
              }
            }
          }
        }
      }
      .withSubproject('native') { s ->
        s.sources = nativeSources()
        s.withBuildScript { bs ->
          bs.plugins(kmpLibrary)
          bs.kotlinKmp { k ->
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

            import driver.Driver

            class Consumer {
              fun consume(): Int = Driver().drive()
            }
          '''
        )
        .withSourceSet('commonMain')
        .build(),
    ]
  }

  private static List<Source> driverSources() {
    return [
      Source
        .kotlin(
          '''
            package driver

            expect class Driver() {
              fun drive(): Int
            }
          '''
        )
        .withPath('driver', 'Driver')
        .withSourceSet('commonMain')
        .build(),
      Source
        .kotlin(
          '''
            package driver

            import native.NativeDriver

            actual typealias Driver = NativeDriver

            fun nativeDriver(): NativeDriver = NativeDriver()
          '''
        )
        .withPath('driver', 'IosDriver')
        .withSourceSet('iosMain')
        .build(),
      Source
        .kotlin(
          '''
            package driver

            actual class Driver {
              actual fun drive(): Int = 1
            }
          '''
        )
        .withPath('driver', 'JvmDriver')
        .withSourceSet('jvmMain')
        .build(),
    ]
  }

  private static List<Source> nativeSources() {
    return [
      Source
        .kotlin(
          '''
            package native

            class NativeDriver {
              fun drive(): Int = 1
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

  final Set<ProjectAdvice> expectedBuildHealth = [
    emptyProjectAdviceFor(':consumer'),
    emptyProjectAdviceFor(':driver'),
    emptyProjectAdviceFor(':native'),
  ]
}
