/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.start.site.extension.dependency.jobrunr;

import io.spring.initializr.generator.condition.ConditionalOnRequestedDependency;
import io.spring.initializr.generator.spring.properties.ApplicationPropertiesCustomizer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for generation of projects that depend on JobRunr.
 *
 * @author Daniel Bartl
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnRequestedDependency("jobrunr")
class JobRunrProjectGenerationConfiguration {

	/**
	 * JobRunr ships with its background job server and dashboard switched off, so a new
	 * project would enqueue jobs that never run.
	 * @return the customizer that switches both on
	 */
	@Bean
	ApplicationPropertiesCustomizer jobRunrServerAndDashboardApplicationPropertiesCustomizer() {
		return (properties) -> {
			properties.add("jobrunr.background-job-server.enabled", true);
			properties.add("jobrunr.dashboard.enabled", true);
		};
	}

	/**
	 * JobRunr refuses to start against MongoDB unless the driver's UUID representation is
	 * set explicitly, which it is not by default since version 4 of the driver.
	 * @return the customizer that sets the UUID representation
	 */
	@Bean
	@ConditionalOnRequestedDependency("data-mongodb")
	ApplicationPropertiesCustomizer jobRunrMongoDbApplicationPropertiesCustomizer() {
		return (properties) -> properties.add("spring.mongodb.representation.uuid", "standard");
	}

}
