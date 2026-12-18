/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.start.site.extension.dependency.fullstack4j;

import java.util.HashMap;
import java.util.Map;

import io.spring.initializr.generator.project.ProjectDescription;
import io.spring.initializr.generator.spring.documentation.HelpDocument;
import io.spring.initializr.generator.spring.documentation.HelpDocumentCustomizer;

/**
 * Adds a fullstack4j section to {@code HELP.md}: what the generated root package is for,
 * and how to install the fullstack4j skill that builds business components into it.
 *
 * @author Daniel Bartl
 */
class Fullstack4jHelpDocumentCustomizer implements HelpDocumentCustomizer {

	private final ProjectDescription description;

	Fullstack4jHelpDocumentCustomizer(ProjectDescription description) {
		this.description = description;
	}

	@Override
	public void customize(HelpDocument document) {
		document.gettingStarted()
			.addAdditionalLink("https://github.com/danielbartl/fullstack4j-skill#readme", "The fullstack4j skill");
		boolean oat = this.description.getRequestedDependencies().containsKey("wicket-oat");
		boolean shadwick = this.description.getRequestedDependencies().containsKey("shadwick");
		Map<String, Object> model = new HashMap<>();
		model.put("persistence",
				Fullstack4jPersistence.of(this.description)
					.map((persistence) -> (persistence == Fullstack4jPersistence.MONGODB) ? "documents" : "entities")
					.orElse("data"));
		model.put("noPersistence", Fullstack4jPersistence.of(this.description).isEmpty());
		model.put("uiSkill", oat ? "wicket-oat" : (shadwick ? "shadwick" : null));
		model.put("bothUi", oat && shadwick);
		document.addSection("fullstack4j", model);
	}

}
