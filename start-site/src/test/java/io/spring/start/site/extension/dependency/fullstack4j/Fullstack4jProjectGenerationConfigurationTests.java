/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.start.site.extension.dependency.fullstack4j;

import io.spring.initializr.generator.test.project.ProjectStructure;
import io.spring.initializr.metadata.Dependency;
import io.spring.initializr.web.project.InvalidProjectRequestException;
import io.spring.initializr.web.project.ProjectRequest;
import io.spring.start.site.SupportedBootVersion;
import io.spring.start.site.extension.AbstractExtensionTests;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Tests for {@link Fullstack4jProjectGenerationConfiguration} and
 * {@link Fullstack4jProjectDescriptionCustomizer}.
 *
 * @author Daniel Bartl
 */
class Fullstack4jProjectGenerationConfigurationTests extends AbstractExtensionTests {

	private static final SupportedBootVersion BOOT_VERSION = SupportedBootVersion.V4_2;

	private static final String MAIN = "src/main/java/com/example/demo/";

	private static final String TEST = "src/test/java/com/example/demo/";

	@Test
	void startersComeWithoutVersionsFromTheBom() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "fullstack4j");
		assertThat(mavenPom(request)).hasBom("dev.jbaby", "fullstack4j-dependencies", "${fullstack4j.version}")
			.hasProperty("fullstack4j.version", "0.8.0")
			.hasBomsSize(1)
			.hasDependency("dev.jbaby", "fullstack4j-spring-boot-starter")
			.hasDependency("dev.jbaby", "fullstack4j-spring-boot-starter-test", null, "test")
			.hasDependency(Dependency.createSpringBootStarter("test", Dependency.SCOPE_TEST))
			.hasDependenciesSize(3)
			.doesNotHaveNode("/project/dependencies/dependency/version");
	}

	@Test
	void gradleBuildsImportTheBom() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "fullstack4j");
		assertThat(gradleBuild(request)).contains("set('fullstack4jVersion', \"0.8.0\")")
			.contains("mavenBom \"dev.jbaby:fullstack4j-dependencies:${fullstack4jVersion}\"")
			.contains("testImplementation 'dev.jbaby:fullstack4j-spring-boot-starter-test'");
	}

	@Test
	void fullstack4jNeedsSpringBoot42() {
		ProjectRequest request = createProjectRequest(SupportedBootVersion.V4_1, "fullstack4j");
		assertThatExceptionOfType(InvalidProjectRequestException.class).isThrownBy(() -> mavenPom(request));
	}

	@Test
	void dependenciesThatFullstack4jReplacesAreRemoved() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "fullstack4j", "wicket", "modulith",
				"testcontainers");
		assertThat(mavenPom(request)).doesNotHaveDependency("dev.jbaby", "wicket-spring-boot-starter")
			.doesNotHaveDependency("org.springframework.modulith", "spring-modulith-starter-core")
			.doesNotHaveBom("org.springframework.modulith", "spring-modulith-bom")
			.hasDependenciesSize(3);
		assertThat(generateProject(request)).doesNotContainFiles(TEST + "TestcontainersConfiguration.java");
	}

	@Test
	void otherDependenciesAreKept() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "fullstack4j", "actuator", "security");
		assertThat(mavenPom(request)).hasDependency(Dependency.createSpringBootStarter("actuator"))
			.hasDependency(Dependency.createSpringBootStarter("security"));
	}

	@Test
	void mongoDbAddOnBringsItsRegistryAndContainer() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "fullstack4j", "data-mongodb");
		assertThat(mavenPom(request)).hasDependency(Dependency.createSpringBootStarter("data-mongodb"))
			.hasDependency("org.springframework.modulith", "spring-modulith-starter-mongodb")
			.hasDependency("org.testcontainers", "testcontainers-mongodb", null, "test")
			.hasDependenciesSize(6)
			.hasBomsSize(1);
	}

	@Test
	void jpaAddOnBringsItsRegistryContainerAndDriver() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "fullstack4j", "data-jpa");
		assertThat(mavenPom(request)).hasDependency(Dependency.createSpringBootStarter("data-jpa"))
			.hasDependency("org.springframework.modulith", "spring-modulith-starter-jpa")
			.hasDependency("org.testcontainers", "testcontainers-postgresql", null, "test")
			.hasDependency("org.postgresql", "postgresql", null, "runtime")
			.hasDependenciesSize(7);
	}

	@Test
	void jpaAddOnKeepsThePostgreSqlDriverThatWasPicked() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "fullstack4j", "data-jpa", "postgresql");
		assertThat(mavenPom(request)).hasDependency("org.postgresql", "postgresql", null, "runtime")
			.hasDependenciesSize(7);
	}

	@Test
	void uiAddOnsComeWithoutVersionsFromTheBom() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "fullstack4j", "wicket-oat", "shadwick");
		assertThat(mavenPom(request)).hasDependency("dev.jbaby", "wicket-oat-core")
			.hasDependency("dev.jbaby", "shadwick")
			.hasBomsSize(1)
			.doesNotHaveNode("/project/dependencies/dependency/version");
	}

	@Test
	void wicketGetsTheWicket11StarterOnSpringBoot42() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "wicket", "data-mongodb");
		assertThat(mavenPom(request)).hasDependency("dev.jbaby", "wicket-spring-boot-starter", "0.4.0")
			.hasDependency(Dependency.createSpringBootStarter("data-mongodb"));
	}

	@Test
	void applicationTestsImportTheDatabaseOfTheAddOn() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "fullstack4j", "data-jpa");
		assertThat(generateProject(request)).textFile(TEST + "DemoApplicationTests.java")
			.isEqualToNormalizingNewlines("""
					package com.example.demo;

					import dev.jbaby.fullstack4j.springboot.test.PostgreSqlConfiguration;
					import org.junit.jupiter.api.Test;
					import org.springframework.boot.test.context.SpringBootTest;
					import org.springframework.context.annotation.Import;

					@Import(PostgreSqlConfiguration.class)
					@SpringBootTest
					class DemoApplicationTests {

						@Test
						void contextLoads() {
						}

					}
					""");
	}

	@Test
	void applicationTestsImportNothingWithoutAnAddOn() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "fullstack4j");
		assertThat(generateProject(request)).textFile(TEST + "DemoApplicationTests.java").doesNotContain("@Import");
	}

	@Test
	void testApplicationWithJavaIsContributed() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "fullstack4j", "data-mongodb");
		request.setLanguage("java");
		assertThat(generateProject(request)).textFile(TEST + "TestDemoApplication.java")
			.isEqualToNormalizingNewlines(
					"""
							package com.example.demo;

							import dev.jbaby.fullstack4j.springboot.test.MongoDbReplicaSetConfiguration;
							import org.springframework.boot.SpringApplication;

							public class TestDemoApplication {

								public static void main(String[] args) {
									SpringApplication.from(DemoApplication::main).with(MongoDbReplicaSetConfiguration.class).run(args);
								}

							}
							""");
	}

	@Test
	void testApplicationWithKotlinIsContributed() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "fullstack4j", "data-jpa");
		request.setLanguage("kotlin");
		assertThat(generateProject(request)).textFile("src/test/kotlin/com/example/demo/TestDemoApplication.kt")
			.isEqualToNormalizingNewlines("""
					package com.example.demo

					import dev.jbaby.fullstack4j.springboot.test.PostgreSqlConfiguration
					import org.springframework.boot.fromApplication
					import org.springframework.boot.with


					fun main(args: Array<String>) {
						fromApplication<DemoApplication>().with(PostgreSqlConfiguration::class).run(*args)
					}
					""");
	}

	@Test
	void testApplicationWithGroovyIsContributed() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "fullstack4j", "data-mongodb");
		request.setLanguage("groovy");
		assertThat(generateProject(request)).textFile("src/test/groovy/com/example/demo/TestDemoApplication.groovy")
			.isEqualToNormalizingNewlines("""
					package com.example.demo

					import dev.jbaby.fullstack4j.springboot.test.MongoDbReplicaSetConfiguration
					import org.springframework.boot.SpringApplication

					class TestDemoApplication {

						static void main(String[] args) {
							SpringApplication.from(DemoApplication::main).with(MongoDbReplicaSetConfiguration).run(args)
						}

					}
					""");
	}

	@Test
	void testApplicationIsNotContributedWithoutAnAddOn() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "fullstack4j");
		assertThat(generateProject(request)).doesNotContainFiles(TEST + "TestDemoApplication.java");
	}

	@Test
	void testApplicationIsNotContributedWithoutFullstack4j() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "wicket", "data-mongodb");
		assertThat(generateProject(request)).doesNotContainFiles(TEST + "TestDemoApplication.java");
	}

	@Test
	void wicketApplicationInstallsWicketOat() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "fullstack4j", "wicket-oat");
		assertThat(generateProject(request)).textFile(MAIN + "WicketApplication.java").isEqualToNormalizingNewlines("""
				package com.example.demo;

				import dev.jbaby.wicket.oat.WicketOats;
				import org.apache.wicket.Page;
				import org.apache.wicket.protocol.http.WebApplication;
				import org.springframework.stereotype.Component;

				/// Mounts no page itself: each component's boundary contributes a `WicketMounts`
				/// bean, so the root package depends on no component.
				@Component
				public class WicketApplication extends WebApplication {

				    @Override
				    public Class<? extends Page> getHomePage() {
				        return StartPage.class;
				    }

				    @Override
				    protected void init() {
				        super.init();
				        WicketOats.install(this);
				    }
				}
				""");
	}

	@Test
	void wicketApplicationInstallsShadwick() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "fullstack4j", "shadwick");
		assertThat(generateProject(request)).textFile(MAIN + "WicketApplication.java")
			.contains("import dev.jbaby.shadwick.Shadwick;")
			.contains("        Shadwick.install(this);")
			.doesNotContain("WicketOats");
	}

	@Test
	void wicketApplicationWithoutUiAddOnInstallsNothing() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "fullstack4j");
		assertThat(generateProject(request)).textFile(MAIN + "WicketApplication.java")
			.doesNotContain("init()")
			.doesNotContain("install");
	}

	@Test
	void rootPackageHoldsTheStartPageAndTheSystemDoc() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "fullstack4j", "data-mongodb", "wicket-oat");
		ProjectStructure project = generateProject(request);
		assertThat(project).containsFiles(MAIN + "StartPage.java",
				"src/main/resources/com/example/demo/StartPage.html");
		assertThat(project).textFile("src/main/resources/com/example/demo/StartPage.html")
			.contains("<title>Demo</title>");
		assertThat(project).textFile(MAIN + "package-info.java")
			.startsWith("/// # Demo\n")
			.contains("/// - fullstack4j · MongoDB · Wicket Oat · base package `com.example.demo`")
			.endsWith("package com.example.demo;\n");
	}

	@Test
	void testsCheckTheArchitectureAndTheSpecs() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "fullstack4j", "data-jpa");
		ProjectStructure project = generateProject(request);
		assertThat(project).textFile(TEST + "ArchitectureTests.java")
			.startsWith("package com.example.demo;\n")
			.contains("ApplicationModules.of(DemoApplication.class)")
			.contains("Fullstack4jRules.builder(DemoApplication.class)");
		assertThat(project).textFile(TEST + "SpecTraceabilityTests.java")
			.startsWith("package com.example.demo;\n")
			.contains("everyComponentMatchesItsSpec");
		assertThat(project).textFile(TEST + "StartPageTests.java")
			.contains("import dev.jbaby.fullstack4j.springboot.test.PostgreSqlConfiguration;")
			.contains("@WicketTest\n@Import(PostgreSqlConfiguration.class)\nclass StartPageTests {");
	}

	@Test
	void startPageTestsImportNothingWithoutAnAddOn() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "fullstack4j");
		assertThat(generateProject(request)).textFile(TEST + "StartPageTests.java")
			.doesNotContain("Import")
			.contains("@WicketTest\nclass StartPageTests {");
	}

	@Test
	void rootPackageIsJavaOnly() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "fullstack4j", "data-mongodb");
		request.setLanguage("kotlin");
		assertThat(generateProject(request)).doesNotContainFiles(
				"src/main/kotlin/com/example/demo/WicketApplication.kt", MAIN + "WicketApplication.java");
	}

	@Test
	void helpPointsToTheSkillAndTheUiSkill() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "fullstack4j", "data-mongodb", "shadwick");
		assertThat(helpDocument(request)).contains("### fullstack4j")
			.contains("claude plugin install fullstack4j@fullstack4j")
			.contains("claude plugin install shadwick@fullstack4j")
			.doesNotContain("no event publication registry")
			.contains("https://github.com/danielbartl/fullstack4j-skill#readme");
	}

	@Test
	void helpAsksForAPersistenceAddOn() {
		ProjectRequest request = createProjectRequest(BOOT_VERSION, "fullstack4j");
		assertThat(helpDocument(request)).contains("no event publication registry");
	}

}
