/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.start.site.extension.dependency.fullstack4j;

import java.util.List;

import io.spring.initializr.generator.project.MutableProjectDescription;
import io.spring.initializr.generator.project.ProjectDescriptionCustomizer;

/**
 * Removes the dependencies that the fullstack4j starters replace from projects that
 * depend on them: Apache Wicket and Spring Modulith come with the starter, at the
 * versions it was built with, and the test starter runs the database in Docker. Left in,
 * Testcontainers would add a MongoDB container that is not a replica set. Spring Data
 * MongoDB and Spring Data JPA stay: they select the persistence add-on.
 *
 * @author Daniel Bartl
 */
public class Fullstack4jProjectDescriptionCustomizer implements ProjectDescriptionCustomizer {

	private static final List<String> REPLACED_DEPENDENCIES = List.of("wicket", "modulith", "testcontainers");

	@Override
	public void customize(MutableProjectDescription description) {
		if (description.getRequestedDependencies().containsKey("fullstack4j")) {
			REPLACED_DEPENDENCIES.forEach(description::removeDependency);
		}
	}

}
