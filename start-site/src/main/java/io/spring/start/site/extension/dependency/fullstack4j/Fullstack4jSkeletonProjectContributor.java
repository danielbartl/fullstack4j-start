/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.start.site.extension.dependency.fullstack4j;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import io.spring.initializr.generator.io.template.MustacheTemplateRenderer;
import io.spring.initializr.generator.language.SourceStructure;
import io.spring.initializr.generator.project.ProjectDescription;
import io.spring.initializr.generator.project.contributor.ProjectContributor;

import org.springframework.util.StringUtils;

/**
 * Contributes the root package of a fullstack4j application, which the fullstack4j skill
 * builds business components into: {@code WicketApplication}, which installs the UI
 * add-on and mounts no page itself, a {@code StartPage}, the system doc in the root
 * {@code package-info.java}, and the tests every fullstack4j project runs:
 * {@code ArchitectureTests}, {@code SpecTraceabilityTests} and {@code StartPageTests}.
 * The two test classes are the skill's assets, with the project's package and application
 * class filled in.
 *
 * @author Daniel Bartl
 */
class Fullstack4jSkeletonProjectContributor implements ProjectContributor {

	private static final String TEMPLATES = "fullstack4j/";

	private final ProjectDescription description;

	private final MustacheTemplateRenderer templateRenderer;

	Fullstack4jSkeletonProjectContributor(ProjectDescription description, MustacheTemplateRenderer templateRenderer) {
		this.description = description;
		this.templateRenderer = templateRenderer;
	}

	@Override
	public void contribute(Path projectRoot) throws IOException {
		Map<String, Object> model = model();
		String packageName = this.description.getPackageName();
		SourceStructure main = this.description.getBuildSystem()
			.getMainSource(projectRoot, this.description.getLanguage());
		SourceStructure test = this.description.getBuildSystem()
			.getTestSource(projectRoot, this.description.getLanguage());
		write(main.createSourceFile(packageName, "WicketApplication"), "WicketApplication.java", model);
		write(main.createSourceFile(packageName, "StartPage"), "StartPage.java", model);
		write(main.createSourceFile(packageName, "package-info"), "package-info.java", model);
		write(main.createResourceFile(packageName.replace('.', '/'), "StartPage.html"), "StartPage.html", model);
		write(test.createSourceFile(packageName, "ArchitectureTests"), "ArchitectureTests.java", model);
		write(test.createSourceFile(packageName, "SpecTraceabilityTests"), "SpecTraceabilityTests.java", model);
		write(test.createSourceFile(packageName, "StartPageTests"), "StartPageTests.java", model);
	}

	private Map<String, Object> model() {
		Map<String, Object> model = new HashMap<>();
		model.put("packageName", this.description.getPackageName());
		model.put("applicationName", this.description.getApplicationName());
		model.put("title", StringUtils.capitalize(title()));
		boolean oat = this.description.getRequestedDependencies().containsKey("wicket-oat");
		boolean shadwick = !oat && this.description.getRequestedDependencies().containsKey("shadwick");
		model.put("oat", oat);
		model.put("shadwick", shadwick);
		model.put("ui", oat || shadwick);
		StringBuilder stack = new StringBuilder("fullstack4j");
		Fullstack4jPersistence.of(this.description).ifPresent((persistence) -> {
			model.put("configuration", persistence.configurationName());
			stack.append(" · ").append(persistence.displayName());
		});
		if (oat) {
			stack.append(" · Wicket Oat");
		}
		if (shadwick) {
			stack.append(" · Shadwick");
		}
		model.put("stack", stack.toString());
		return model;
	}

	private String title() {
		String name = this.description.getName();
		return StringUtils.hasText(name) ? name : this.description.getArtifactId();
	}

	private void write(Path file, String template, Map<String, Object> model) throws IOException {
		Files.writeString(file, this.templateRenderer.render(TEMPLATES + template, model));
	}

}
