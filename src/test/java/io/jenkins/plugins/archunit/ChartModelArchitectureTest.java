package io.jenkins.plugins.archunit;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.plantuml.rules.PlantUmlArchCondition.Configuration.consideringOnlyDependenciesInAnyPackage;
import static com.tngtech.archunit.library.plantuml.rules.PlantUmlArchCondition.adhereToPlantUmlDiagram;

import com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import java.net.URL;

/**
 * Checks the architecture of the chart model, which must not depend on Jenkins.
 *
 * @author Ullrich Hafner
 */
@SuppressWarnings("hideutilityclassconstructor")
@AnalyzeClasses(packages = "edu.hm.hafner.echarts", importOptions = DoNotIncludeTests.class)
class ChartModelArchitectureTest {
    private static final URL PACKAGE_DESIGN = ChartModelArchitectureTest.class.getResource("/chart-model-design.puml");

    @ArchTest
    static final ArchRule ADHERES_TO_PACKAGE_DESIGN = classes()
            .should(adhereToPlantUmlDiagram(
                    PACKAGE_DESIGN, consideringOnlyDependenciesInAnyPackage("edu.hm.hafner.echarts")));

    @ArchTest
    static final ArchRule NO_JENKINS_DEPENDENCIES = noClasses()
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("hudson..", "jenkins..", "io.jenkins..", "org.jenkinsci..", "org.kohsuke..");
}
