// Copyright (c) 2026. Tony Robalik.
// SPDX-License-Identifier: Apache-2.0
package com.autonomousapps.kmp.projects

import com.autonomousapps.kit.GradleProject
import com.autonomousapps.kit.Source
import com.autonomousapps.kit.gradle.Plugin
import com.autonomousapps.model.ProjectAdvice

import static com.autonomousapps.AdviceHelper.*
import static com.autonomousapps.kit.gradle.Dependency.implementation

final class NativeCompilerPluginProject extends AbstractKmpProject {

  private static final Plugin METRO = new Plugin('dev.zacsweers.metro', '0.11.4')

  final GradleProject gradleProject

  NativeCompilerPluginProject() {
    super(KOTLIN_VERSION)
    this.gradleProject = build()
  }

  private GradleProject build() {
    return newGradleProjectBuilder(GradleProject.DslKind.KOTLIN)
      .withRootProject { r ->
        r.withBuildScript { bs ->
          bs.plugins(plugins.dependencyAnalysis, plugins.kotlinMultiplatformNoApply)
          bs.withKotlin('''
            dependencyAnalysis {
              issues {
                all {
                  onAny {
                    exclude("dev.zacsweers.metro:runtime")
                  }
                }
              }
            }
          ''')
        }
      }
      .withSubproject('consumer') { s ->
        s.sources = [graph('jvmMain'), graph('iosMain')]
        s.withBuildScript { bs ->
          bs.plugins = kmpLibrary + METRO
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
          bs.plugins = kmpLibrary + METRO
          bs.kotlinKmp { k ->
            k.jvm()
            k.iosArm64()
          }
        }
      }
      .write()
  }

  private static Source graph(String sourceSet) {
    return Source
      .kotlin(
        '''
          package consumer

          import dev.zacsweers.metro.AppScope
          import dev.zacsweers.metro.DependencyGraph

          @DependencyGraph(AppScope::class)
          internal interface AppGraph {
            val message: String
          }
        '''
      )
      .withPath('consumer', 'AppGraph')
      .withSourceSet(sourceSet)
      .build()
  }

  private static List<Source> producerSources() {
    return [
      Source
        .kotlin(
          '''
            package producer

            import dev.zacsweers.metro.AppScope
            import dev.zacsweers.metro.ContributesTo
            import dev.zacsweers.metro.Provides

            @ContributesTo(AppScope::class)
            interface MessageProviders {
              @Provides fun provideMessage(): String = "message"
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
    emptyProjectAdviceFor(':producer'),
  ]
}
