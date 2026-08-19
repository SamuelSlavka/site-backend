package com.backend.api.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class ModuleBoundaryTest {

    private final JavaClasses classes = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("com.backend.api");

    @Test
    void controllersShouldNotDependOnRepositories() {
        ArchRule rule = noClasses()
                .that().resideInAnyPackage("..wiki.controller..", "..smart.controller..", "..scheduled.controller..")
                .should().dependOnClassesThat().resideInAnyPackage("..repository..");

        rule.check(classes);
    }

    @Test
    void apiControllersShouldDependOnModuleApplicationLayer() {
        ArchRule rule = classes()
                .that().resideInAnyPackage("..wiki.controller..", "..smart.controller..", "..scheduled.controller..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "java..",
                        "javax..",
                        "jakarta..",
                        "org..",
                        "com.backend.api.modules..",
                        "com.backend.api.core..",
                        "com.backend.api.security..",
                        "com.backend.api.wiki.error..",
                        "com.backend.api.wiki.model..",
                        "com.backend.api.smart.model..",
                        "com.backend.api.smart.entity..",
                        "com.backend.api.scheduled.entity.."
                );

        rule.check(classes);
    }

    @Test
    void applicationLayerShouldNotDependOnControllersOrRepositories() {
        ArchRule rule = noClasses()
                .that().resideInAnyPackage("..modules..application..")
                .should().dependOnClassesThat().resideInAnyPackage("..controller..", "..repository..");

        rule.check(classes);
    }

    @Test
    void domainLayerShouldNotDependOnAdapters() {
        ArchRule rule = noClasses()
                .that().resideInAnyPackage("..modules..domain..")
                .should().dependOnClassesThat().resideInAnyPackage("..controller..", "..repository..", "..infrastructure..");

        rule.check(classes);
    }

    @Test
    void moduleApiLayerShouldNotDependOnRepositories() {
        ArchRule rule = noClasses()
                .that().resideInAnyPackage("..modules..api..")
                .should().dependOnClassesThat().resideInAnyPackage("..repository..");

        rule.check(classes);
    }

    @Test
    void infrastructureLayerShouldNotDependOnControllers() {
        ArchRule rule = noClasses()
                .that().resideInAnyPackage("..modules..infrastructure..")
                .should().dependOnClassesThat().resideInAnyPackage("..controller..");

        rule.check(classes);
    }
}
