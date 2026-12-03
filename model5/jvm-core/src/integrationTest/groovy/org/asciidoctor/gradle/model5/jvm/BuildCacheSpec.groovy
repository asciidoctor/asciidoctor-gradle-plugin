/*
 * Copyright 2013 - 2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.asciidoctor.gradle.model5.jvm

import org.asciidoctor.gradle.model5.jvm.testfixtures.AsciidoctorjHtmlIntegrationSpecification
import spock.lang.Issue

import static org.asciidoctor.gradle.model5.core.internal.publications.PublicationUtils.DEFAULT_PUBLICATION
import static org.gradle.testkit.runner.TaskOutcome.FROM_CACHE
import static org.gradle.testkit.runner.TaskOutcome.SUCCESS
import static org.gradle.testkit.runner.TaskOutcome.UP_TO_DATE

/**
 * Conversions with the build cache.
 *
 * @author Mattias Reichel
 *
 * @since 5.2.1
 */
@Issue('https://github.com/asciidoctor/asciidoctor-gradle-plugin/issues/837')
class BuildCacheSpec extends AsciidoctorjHtmlIntegrationSpecification {

    void setup() {
        writeHtmlBasedBuildFile()
        copyTestProject('normal')
    }

    void 'A conversion is taken from the build cache in a copy of the project in another directory'() {
        setup: 'an attribute with an absolute path inside the project, besides the default ones'
        configureSourceSetGroovy(DEFAULT_PUBLICATION, '''
        attributes {
            add('snippets', file('src/docs/snippets').absolutePath)
        }
        '''.stripIndent())
        addBuildCacheAndCopyProjectToAlternateArea()

        when: 'the conversion runs in the project'
        final result1 = getGradleRunnerWithBuildAndConfigCache(IS_GROOVY_DSL, [taskName]).build()

        then: 'its output is stored in the build cache'
        result1.task(":${taskName}").outcome == SUCCESS
        new File(outputDir, 'sample.html').exists()

        when: 'it runs again'
        final result2 = getGradleRunnerWithBuildAndConfigCache(IS_GROOVY_DSL, [taskName]).build()

        then: 'it is up to date'
        result2.task(":${taskName}").outcome == UP_TO_DATE

        when: 'it runs in the copy of the project'
        final result3 = getGradleRunnerWithBuildAndConfigCache(IS_GROOVY_DSL, [taskName])
            .withProjectDir(alternateProjectDir)
            .build()

        then: 'the output comes from the build cache'
        result3.task(":${taskName}").outcome == FROM_CACHE
        new File(alternateBuildDir, 'docs/asciidoc/html/sample.html').exists()
    }

    void 'A conversion with another JRuby version is not taken from the build cache'() {
        setup:
        addBuildCacheAndCopyProjectToAlternateArea()

        when: 'the conversion runs in the project'
        final result1 = getGradleRunnerWithBuildAndConfigCache(IS_GROOVY_DSL, [taskName]).build()

        then:
        result1.task(":${taskName}").outcome == SUCCESS

        when: 'it runs in the copy of the project, which uses another JRuby version'
        new File(alternateProjectDir, 'build.gradle') << '''
        asciidoc.toolchains.asciidoctorj.useJRuby('9.4.8.0')
        '''.stripIndent()
        final result2 = getGradleRunnerWithBuildAndConfigCache(IS_GROOVY_DSL, [taskName])
            .withProjectDir(alternateProjectDir)
            .build()

        then: 'the conversion runs again'
        result2.task(":${taskName}").outcome == SUCCESS
    }
}
