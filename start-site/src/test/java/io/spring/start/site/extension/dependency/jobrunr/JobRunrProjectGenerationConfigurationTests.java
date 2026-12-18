/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.start.site.extension.dependency.jobrunr;

import io.spring.initializr.web.project.ProjectRequest;
import io.spring.start.site.SupportedBootVersion;
import io.spring.start.site.extension.AbstractExtensionTests;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link JobRunrProjectGenerationConfiguration}.
 *
 * @author Daniel Bartl
 */
class JobRunrProjectGenerationConfigurationTests extends AbstractExtensionTests {

	// upstream offers JobRunr up to Spring Boot 4.1
	private static final SupportedBootVersion BOOT_VERSION = SupportedBootVersion.V4_1;

	@Test
	void backgroundJobServerAndDashboardAreEnabled() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "jobrunr", "data-jpa", "h2");
		assertThat(applicationProperties(request)).lines()
			.contains("jobrunr.background-job-server.enabled=true", "jobrunr.dashboard.enabled=true")
			.doesNotContain("spring.mongodb.representation.uuid=standard");
	}

	@Test
	void uuidRepresentationIsSetWithMongoDb() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "jobrunr", "data-mongodb");
		assertThat(applicationProperties(request)).lines().contains("spring.mongodb.representation.uuid=standard");
	}

	@Test
	void nothingIsAddedWithoutJobRunr() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "data-mongodb");
		assertThat(applicationProperties(request)).lines()
			.noneMatch((line) -> line.startsWith("jobrunr.") || line.startsWith("spring.mongodb.representation"));
	}

}
