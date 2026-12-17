/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.start.site.extension.dependency.fullstack4j;

import io.spring.initializr.generator.condition.ConditionalOnLanguage;
import io.spring.initializr.generator.condition.ConditionalOnRequestedDependency;
import io.spring.initializr.generator.io.IndentingWriterFactory;
import io.spring.initializr.generator.io.template.MustacheTemplateRenderer;
import io.spring.initializr.generator.language.ClassName;
import io.spring.initializr.generator.language.TypeDeclaration;
import io.spring.initializr.generator.language.groovy.GroovyLanguage;
import io.spring.initializr.generator.language.java.JavaLanguage;
import io.spring.initializr.generator.language.kotlin.KotlinLanguage;
import io.spring.initializr.generator.project.ProjectDescription;
import io.spring.initializr.generator.project.ProjectGenerationConfiguration;
import io.spring.initializr.generator.spring.code.TestApplicationTypeCustomizer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;

/**
 * Configuration for generation of projects that depend on the fullstack4j Spring Boot
 * Starter. They get its test starter, the dependencies of their persistence add-on, and,
 * in Java, the root package the fullstack4j skill builds business components into. With a
 * persistence add-on, their tests and {@code Test<Application>} run its database from
 * Testcontainers.
 *
 * @author Daniel Bartl
 */
@ProjectGenerationConfiguration
@ConditionalOnRequestedDependency("fullstack4j")
class Fullstack4jProjectGenerationConfiguration {

	private static final ClassName IMPORT = ClassName.of("org.springframework.context.annotation.Import");

	@Bean
	Fullstack4jBuildCustomizer fullstack4jBuildCustomizer(ProjectDescription description) {
		return new Fullstack4jBuildCustomizer(Fullstack4jPersistence.of(description));
	}

	@Bean
	Fullstack4jHelpDocumentCustomizer fullstack4jHelpDocumentCustomizer(ProjectDescription description) {
		return new Fullstack4jHelpDocumentCustomizer(description);
	}

	@Bean
	@ConditionalOnLanguage(JavaLanguage.ID)
	Fullstack4jSkeletonProjectContributor fullstack4jSkeletonProjectContributor(ProjectDescription description,
			MustacheTemplateRenderer templateRenderer) {
		return new Fullstack4jSkeletonProjectContributor(description, templateRenderer);
	}

	@Bean
	@Conditional(OnPersistenceAddOnCondition.class)
	TestApplicationTypeCustomizer<TypeDeclaration> importPersistenceConfigurationTestApplicationTypeCustomizer(
			ProjectDescription description) {
		return (typeDeclaration) -> Fullstack4jPersistence.of(description)
			.ifPresent((persistence) -> typeDeclaration.annotations()
				.addSingle(IMPORT, (annotation) -> annotation.set("value", persistence.configuration())));
	}

	@Bean
	@ConditionalOnLanguage(JavaLanguage.ID)
	@Conditional(OnPersistenceAddOnCondition.class)
	Fullstack4jTestApplicationCodeProjectContributor.Java javaFullstack4jTestApplicationCodeProjectContributor(
			IndentingWriterFactory indentingWriterFactory, ProjectDescription description) {
		return new Fullstack4jTestApplicationCodeProjectContributor.Java(indentingWriterFactory, description);
	}

	@Bean
	@ConditionalOnLanguage(KotlinLanguage.ID)
	@Conditional(OnPersistenceAddOnCondition.class)
	Fullstack4jTestApplicationCodeProjectContributor.Kotlin kotlinFullstack4jTestApplicationCodeProjectContributor(
			IndentingWriterFactory indentingWriterFactory, ProjectDescription description) {
		return new Fullstack4jTestApplicationCodeProjectContributor.Kotlin(indentingWriterFactory, description);
	}

	@Bean
	@ConditionalOnLanguage(GroovyLanguage.ID)
	@Conditional(OnPersistenceAddOnCondition.class)
	Fullstack4jTestApplicationCodeProjectContributor.Groovy groovyFullstack4jTestApplicationCodeProjectContributor(
			IndentingWriterFactory indentingWriterFactory, ProjectDescription description) {
		return new Fullstack4jTestApplicationCodeProjectContributor.Groovy(indentingWriterFactory, description);
	}

}
