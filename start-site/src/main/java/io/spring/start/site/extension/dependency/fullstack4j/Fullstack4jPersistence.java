/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.start.site.extension.dependency.fullstack4j;

import java.util.Arrays;
import java.util.Optional;

import io.spring.initializr.generator.language.ClassName;
import io.spring.initializr.generator.project.ProjectDescription;

/**
 * The persistence add-ons of the fullstack4j starter: the Spring Data dependency that
 * selects one, and what comes with it. Each brings Spring Modulith's event publication
 * registry for its store, a Testcontainers module, and the test starter's configuration
 * that runs the database in Docker.
 *
 * @author Daniel Bartl
 */
enum Fullstack4jPersistence {

	/**
	 * MongoDB, run as a replica set, which Spring Modulith's transactions need.
	 */
	MONGODB("data-mongodb", "mongodb", "mongodb", "MongoDbReplicaSetConfiguration", "MongoDB"),

	/**
	 * JPA on PostgreSQL.
	 */
	JPA("data-jpa", "jpa", "postgresql", "PostgreSqlConfiguration", "JPA on PostgreSQL");

	private static final String TEST_PACKAGE = "dev.jbaby.fullstack4j.springboot.test";

	private final String dependencyId;

	private final String modulithStore;

	private final String testcontainersModule;

	private final String configurationName;

	private final String displayName;

	Fullstack4jPersistence(String dependencyId, String modulithStore, String testcontainersModule,
			String configurationName, String displayName) {
		this.dependencyId = dependencyId;
		this.modulithStore = modulithStore;
		this.testcontainersModule = testcontainersModule;
		this.configurationName = configurationName;
		this.displayName = displayName;
	}

	/**
	 * Return the add-on the project asked for, MongoDB first if it asked for both.
	 * @param description the description of the project
	 * @return the persistence add-on, or empty if the project has none
	 */
	static Optional<Fullstack4jPersistence> of(ProjectDescription description) {
		return Arrays.stream(values())
			.filter((persistence) -> description.getRequestedDependencies().containsKey(persistence.dependencyId))
			.findFirst();
	}

	String modulithStore() {
		return this.modulithStore;
	}

	String testcontainersModule() {
		return this.testcontainersModule;
	}

	ClassName configuration() {
		return ClassName.of(TEST_PACKAGE + "." + this.configurationName);
	}

	String configurationName() {
		return this.configurationName;
	}

	String displayName() {
		return this.displayName;
	}

}
