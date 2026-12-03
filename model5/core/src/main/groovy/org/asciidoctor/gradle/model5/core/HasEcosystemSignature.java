/**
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
package org.asciidoctor.gradle.model5.core;

import java.io.File;
import java.util.Collections;

/**
 * A way of presenting a signature of toolchains so that it can be used as oparet of a task's up-to-date validations.
 *
 * @author Schalk W. Cronjé
 * @author Mattias Reichel
 *
 * @since 5.1
 */
public interface HasEcosystemSignature {
    /**
     * An arbitrary string that the launcher makes up from its runnable ecosystem.
     * This included packages, classpaths etc.
     *
     * <p>
     *     {@link org.asciidoctor.gradle.model5.core.tasks.AsciidoctorTask} instances may use this as part of
     *     up-to-date checks.
     * </p>
     *
     * @return Signature string
     */
    String getEcosystemSignature();

    /**
     * The classpath of the runnable ecosystem, for a launcher that runs on the JVM.
     *
     * <p>
     *     {@link org.asciidoctor.gradle.model5.core.tasks.AsciidoctorTask} instances track it as a classpath input,
     *     so that a change to a JAR, such as another JRuby version, runs the conversion again.
     * </p>
     *
     * @return Classpath. Empty by default.
     *
     * @since 5.2.1
     */
    default Iterable<File> getEcosystemClasspath() {
        return Collections.emptyList();
    }
}
