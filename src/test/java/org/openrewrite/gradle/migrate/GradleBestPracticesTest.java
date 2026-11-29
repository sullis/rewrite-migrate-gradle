/*
 * Copyright 2026 the original author or authors.
 * <p>
 * Licensed under the Moderne Source Available License (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * https://docs.moderne.io/licensing/moderne-source-available-license
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.openrewrite.gradle.migrate;

import org.junit.jupiter.api.Test;
import org.openrewrite.DocumentExample;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

import static org.openrewrite.properties.Assertions.properties;

/// The recipes in the bundle have their own tests. These cover what the composite itself decides: that it runs the
/// recipes it lists together, and that it leaves out the ones its YAML comments out.
class GradleBestPracticesTest implements RewriteTest {

    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipeFromResources("org.openrewrite.gradle.migrate.GradleBestPractices");
    }

    @DocumentExample("The bundle pins the daemon's file encoding alongside the practices it already applies")
    @Test
    void appliesRecipesFromTheBundle() {
        rewriteRun(
          properties(
            """
              org.gradle.jvmargs=-Xmx2g
              """,
            """
              org.gradle.jvmargs=-Xmx2g -Dfile.encoding=UTF-8
              """,
            spec -> spec.path("gradle.properties")
          )
        );
    }

    /// `EnableGradleConfigurationCache` is commented out of the bundle: enabling the cache surfaces violations that
    /// have to be fixed by hand, which a recipe cannot do.
    @Test
    void doesNotEnableConfigurationCache() {
        rewriteRun(
          properties(
            """
              org.gradle.jvmargs=-Xmx2g -Dfile.encoding=UTF-8
              """,
            spec -> spec.path("gradle.properties")
          )
        );
    }
}
