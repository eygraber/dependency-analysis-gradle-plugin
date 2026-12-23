// Copyright (c) 2026. Tony Robalik.
// SPDX-License-Identifier: Apache-2.0
package com.autonomousapps.kmp.projects

import com.autonomousapps.kit.GradleProject
import com.autonomousapps.kit.Source
import com.autonomousapps.kit.SourceType
import com.autonomousapps.model.ProjectAdvice

import static com.autonomousapps.AdviceHelper.actualProjectAdvice
import static com.autonomousapps.AdviceHelper.emptyProjectAdviceFor
import static com.autonomousapps.kit.gradle.Dependency.api
import static com.autonomousapps.kit.gradle.Dependency.implementation

final class ExpectActualProject extends AbstractKmpProject {

  final GradleProject gradleProject

  ExpectActualProject(agpVersion) {
    super(KOTLIN_VERSION, agpVersion as String)
    this.gradleProject = build()
  }

  private GradleProject build() {
    return newGradleProjectBuilder()
      .withAndroidKmpLibProject('consumer') { s ->
        s.sources = consumerSources()
        s.withBuildScript { bs ->
          bs.plugins = androidKmpLibrary
          bs.kotlinKmp { k ->
            k.jvm()
            k.androidLibrary { a ->
              a.namespace = 'dagp.consumer'
              a.compileSdk = 33
              a.minSdk = 24
            }
            k.sourceSets { sourceSets ->
              sourceSets.androidMain { androidMain ->
                androidMain.dependencies(
                  api(':exposed'),
                  implementation(':producer'),
                )
              }
            }
          }
        }
      }
      .withAndroidKmpLibProject('exposed') { s ->
        s.sources = exposedSources()
        s.withBuildScript { bs ->
          bs.plugins = androidKmpLibrary
          bs.kotlinKmp { k ->
            k.jvm()
            k.androidLibrary { a ->
              a.namespace = 'dagp.exposed'
              a.compileSdk = 33
              a.minSdk = 24
            }
          }
        }
      }
      .withAndroidKmpLibProject('producer') { s ->
        s.sources = producerSources()
        s.withBuildScript { bs ->
          bs.plugins = androidKmpLibrary
          bs.kotlinKmp { k ->
            k.jvm()
            k.androidLibrary { a ->
              a.namespace = 'dagp.producer'
              a.compileSdk = 33
              a.minSdk = 24
            }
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

            expect class Consumer() {
              fun consume(): Int
            }
          '''
        )
        .withSourceSet('commonMain')
        .build(),
      new Source(
        SourceType.KOTLIN,
        'Consumer.android',
        'consumer',
        '''
          package consumer

          import exposed.Exposed
          import producer.Producer

          actual class Consumer {
            val exposed: Exposed = Exposed()

            actual fun consume(): Int = Producer().produce()
          }
        '''.stripIndent(),
        'androidMain',
      ),
      new Source(
        SourceType.KOTLIN,
        'Consumer.jvm',
        'consumer',
        '''
          package consumer

          actual class Consumer {
            actual fun consume(): Int = 1
          }
        '''.stripIndent(),
        'jvmMain',
      ),
    ]
  }

  private static List<Source> exposedSources() {
    return [
      Source
        .kotlin(
          '''
            package exposed

            class Exposed
          '''
        )
        .withSourceSet('commonMain')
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

  final Set<ProjectAdvice> expectedBuildHealth = [
    emptyProjectAdviceFor(':consumer'),
    emptyProjectAdviceFor(':exposed'),
    emptyProjectAdviceFor(':producer'),
  ]
}
