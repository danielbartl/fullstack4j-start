/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.start.site.extension.dependency.wicket;

import io.spring.initializr.web.project.ProjectRequest;
import io.spring.start.site.SupportedBootVersion;
import io.spring.start.site.extension.AbstractExtensionTests;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link WicketJavaVersionProjectDescriptionCustomizer}.
 *
 * @author Daniel Bartl
 */
class WicketJavaVersionProjectDescriptionCustomizerTests extends AbstractExtensionTests {

	private static final SupportedBootVersion WICKET_11 = SupportedBootVersion.V4_2;

	private static final SupportedBootVersion WICKET_10 = SupportedBootVersion.V4_1;

	@ParameterizedTest
	@ValueSource(strings = { "21", "25", "27" })
	void javaFrom21IsLeftAsIsWithWicket11(String jvmVersion) {
		ProjectRequest request = createProjectRequest(WICKET_11, "wicket");
		request.setJavaVersion(jvmVersion);
		assertThat(mavenPom(request)).hasProperty("java.version", jvmVersion);
	}

	@Test
	void javaBelow21IsRaisedTo21WithWicket11() {
		ProjectRequest request = createProjectRequest(WICKET_11, "wicket");
		request.setJavaVersion("17");
		assertThat(mavenPom(request)).hasProperty("java.version", "21");
		assertThat(helpDocument(request)).lines()
			.containsSubsequence("# Read Me First",
					"* The JVM level was changed to '21' as Apache Wicket 11 requires Java 21 or later.");
	}

	@ParameterizedTest
	@ValueSource(strings = { "17", "21" })
	void javaBelow25IsRaisedTo25WithFullstack4j(String jvmVersion) {
		ProjectRequest request = createProjectRequest(WICKET_11, "fullstack4j");
		request.setJavaVersion(jvmVersion);
		assertThat(mavenPom(request)).hasProperty("java.version", "25");
		assertThat(helpDocument(request)).lines()
			.containsSubsequence("# Read Me First",
					"* The JVM level was changed to '25' as fullstack4j requires Java 25 or later.");
	}

	@ParameterizedTest
	@ValueSource(strings = { "25", "27" })
	void javaFrom25IsLeftAsIsWithFullstack4j(String jvmVersion) {
		ProjectRequest request = createProjectRequest(WICKET_11, "fullstack4j");
		request.setJavaVersion(jvmVersion);
		assertThat(mavenPom(request)).hasProperty("java.version", jvmVersion);
	}

	@ParameterizedTest
	@ValueSource(strings = { "17", "21", "25" })
	void javaUpTo25IsLeftAsIsWithWicket10(String jvmVersion) {
		ProjectRequest request = createProjectRequest(WICKET_10, "wicket");
		request.setJavaVersion(jvmVersion);
		assertThat(mavenPom(request)).hasProperty("java.version", jvmVersion);
	}

	@Test
	void javaAbove25IsLoweredTo25WithWicket10() {
		ProjectRequest request = createProjectRequest(WICKET_10, "wicket");
		request.setJavaVersion("27");
		assertThat(mavenPom(request)).hasProperty("java.version", "25");
		assertThat(helpDocument(request)).lines()
			.containsSubsequence("# Read Me First",
					"* The JVM level was changed to '25' as Apache Wicket 10.11 does not support Java 26 or later.");
	}

	@Test
	void javaVersionIsLeftAsIsWithoutWicket() {
		ProjectRequest request = createProjectRequest(WICKET_11, "web");
		request.setJavaVersion("17");
		assertThat(mavenPom(request)).hasProperty("java.version", "17");
	}

}
