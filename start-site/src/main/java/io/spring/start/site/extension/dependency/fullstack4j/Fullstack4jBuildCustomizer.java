/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.start.site.extension.dependency.fullstack4j;

import java.util.Optional;

import io.spring.initializr.generator.buildsystem.Build;
import io.spring.initializr.generator.buildsystem.Dependency;
import io.spring.initializr.generator.buildsystem.DependencyContainer;
import io.spring.initializr.generator.buildsystem.DependencyScope;
import io.spring.initializr.generator.spring.build.BuildCustomizer;

/**
 * A {@link BuildCustomizer} for projects that depend on the fullstack4j starter. It adds
 * the test starter and, with a persistence add-on, Spring Modulith's event publication
 * registry for its store and the Testcontainers module for its database. JPA projects get
 * the PostgreSQL driver if they didn't pick it. Every dependency is left without a
 * version: the fullstack4j BOM and Spring Boot manage them.
 *
 * @author Daniel Bartl
 */
class Fullstack4jBuildCustomizer implements BuildCustomizer<Build> {

	private final Optional<Fullstack4jPersistence> persistence;

	Fullstack4jBuildCustomizer(Optional<Fullstack4jPersistence> persistence) {
		this.persistence = persistence;
	}

	@Override
	public void customize(Build build) {
		DependencyContainer dependencies = build.dependencies();
		dependencies.add("fullstack4j-test",
				Dependency.withCoordinates("dev.jbaby", "fullstack4j-spring-boot-starter-test")
					.scope(DependencyScope.TEST_COMPILE));
		this.persistence.ifPresent((persistence) -> {
			dependencies.add("modulith-starter-" + persistence.modulithStore(), Dependency.withCoordinates(
					"org.springframework.modulith", "spring-modulith-starter-" + persistence.modulithStore()));
			dependencies.add("testcontainers-" + persistence.testcontainersModule(),
					Dependency
						.withCoordinates("org.testcontainers", "testcontainers-" + persistence.testcontainersModule())
						.scope(DependencyScope.TEST_COMPILE));
			if (persistence == Fullstack4jPersistence.JPA && !dependencies.has("postgresql")) {
				dependencies.add("postgresql",
						Dependency.withCoordinates("org.postgresql", "postgresql").scope(DependencyScope.RUNTIME));
			}
		});
	}

}
