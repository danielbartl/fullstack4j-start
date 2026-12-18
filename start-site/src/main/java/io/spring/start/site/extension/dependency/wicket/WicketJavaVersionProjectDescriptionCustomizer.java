/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.start.site.extension.dependency.wicket;

import java.util.Collection;

import io.spring.initializr.generator.language.Language;
import io.spring.initializr.generator.project.MutableProjectDescription;
import io.spring.initializr.generator.project.ProjectDescriptionCustomizer;
import io.spring.initializr.generator.project.ProjectDescriptionField;
import io.spring.initializr.generator.version.Version;
import io.spring.initializr.generator.version.VersionParser;
import io.spring.initializr.generator.version.VersionRange;
import io.spring.start.site.project.JavaVersionProjectDescriptionCustomizer;

/**
 * Fits the Java version of projects that depend on Apache Wicket, directly or through
 * fullstack4j, to the Wicket version they get. From Spring Boot 4.2 on, the Wicket Spring
 * Boot Starter brings Wicket 11, which needs Java 21, so an older version is raised to
 * 21. The fullstack4j starter needs Java 25, the first LTS release with the Markdown
 * Javadoc its specs are written in, so there an older version is raised to 25. Before
 * Spring Boot 4.2, Wicket is 10.11, which cannot create its {@code @SpringBean} proxies
 * on Java 26 or later, where ByteBuddy may no longer define classes through
 * {@code Unsafe}, so a newer version is lowered to 25.
 *
 * @author Daniel Bartl
 */
public class WicketJavaVersionProjectDescriptionCustomizer implements ProjectDescriptionCustomizer {

	private static final VersionRange WICKET_11 = VersionParser.DEFAULT.parseRange("4.2.0-M1");

	private static final int WICKET_11_MIN_JAVA_VERSION = 21;

	private static final int FULLSTACK4J_MIN_JAVA_VERSION = 25;

	private static final int WICKET_10_MAX_JAVA_VERSION = 25;

	@Override
	public int getOrder() {
		return JavaVersionProjectDescriptionCustomizer.ORDER + 10;
	}

	@Override
	public void customize(MutableProjectDescription description) {
		Collection<String> dependencyIds = description.getRequestedDependencies().keySet();
		if (!dependencyIds.contains("wicket") && !dependencyIds.contains("fullstack4j")) {
			return;
		}
		Integer javaGeneration = determineJavaGeneration(description.getLanguage().jvmVersion());
		if (javaGeneration == null) {
			return;
		}
		Version bootVersion = description.getPlatformVersion();
		if (bootVersion != null && WICKET_11.match(bootVersion)) {
			if (dependencyIds.contains("fullstack4j")) {
				if (javaGeneration < FULLSTACK4J_MIN_JAVA_VERSION) {
					changeJavaVersion(description, FULLSTACK4J_MIN_JAVA_VERSION,
							"as fullstack4j requires Java 25 or later.");
				}
			}
			else if (javaGeneration < WICKET_11_MIN_JAVA_VERSION) {
				changeJavaVersion(description, WICKET_11_MIN_JAVA_VERSION,
						"as Apache Wicket 11 requires Java 21 or later.");
			}
		}
		else if (javaGeneration > WICKET_10_MAX_JAVA_VERSION) {
			changeJavaVersion(description, WICKET_10_MAX_JAVA_VERSION,
					"as Apache Wicket 10.11 does not support Java 26 or later.");
		}
	}

	private void changeJavaVersion(MutableProjectDescription description, int javaVersion, String reason) {
		String version = String.valueOf(javaVersion);
		description.setLanguage(Language.forId(description.getLanguage().id(), version));
		description.getChanges()
			.add(ProjectDescriptionField.JVM_VERSION, "The JVM level was changed to '" + version + "' " + reason);
	}

	private Integer determineJavaGeneration(String javaVersion) {
		try {
			return Integer.parseInt(javaVersion);
		}
		catch (NumberFormatException ex) {
			return null;
		}
	}

}
