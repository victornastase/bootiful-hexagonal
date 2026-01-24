package com.victornastase.bootiful_hexagonal.hexagonal;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import com.victornastase.bootiful_hexagonal.hexagonal.domain.port.out.BookRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.base.DescribedPredicate.describe;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/**
 * ArchUnit tests enforcing Hexagonal Architecture rules.
 * These tests ensure the architecture remains clean and dependencies flow correctly.
 */
class HexagonalArchitectureTest {

    private static final String HEXAGONAL_PACKAGE = "com.victornastase.bootiful_hexagonal.hexagonal";
    private static final String DOMAIN_PACKAGE = HEXAGONAL_PACKAGE + ".domain..";
    private static final String DOMAIN_MODEL_PACKAGE = HEXAGONAL_PACKAGE + ".domain.model..";
    private static final String DOMAIN_PORT_IN_PACKAGE = HEXAGONAL_PACKAGE + ".domain.port.in..";
    private static final String DOMAIN_PORT_OUT_PACKAGE = HEXAGONAL_PACKAGE + ".domain.port.out..";
    private static final String ADAPTER_PACKAGE = HEXAGONAL_PACKAGE + ".adapter..";
    private static final String ADAPTER_IN_WEB_PACKAGE = HEXAGONAL_PACKAGE + ".adapter.in.web..";
    private static final String ADAPTER_OUT_PERSISTENCE_PACKAGE = HEXAGONAL_PACKAGE + ".adapter.out.persistence..";

    private static JavaClasses hexagonalClasses;

    @BeforeAll
    static void setUp() {
        hexagonalClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(HEXAGONAL_PACKAGE);
    }

    @Nested
    @DisplayName("Domain Layer Rules")
    class DomainLayerRules {

        @Test
        @DisplayName("Domain should not depend on adapters")
        void domainShouldNotDependOnAdapters() {
            ArchRule rule = noClasses()
                    .that().resideInAPackage(DOMAIN_PACKAGE)
                    .should().dependOnClassesThat().resideInAPackage(ADAPTER_PACKAGE)
                    .because("Domain must be independent of infrastructure adapters");

            rule.check(hexagonalClasses);
        }

        @Test
        @DisplayName("Domain should not depend on Spring Framework")
        void domainShouldNotDependOnSpring() {
            ArchRule rule = noClasses()
                    .that().resideInAPackage(DOMAIN_PACKAGE)
                    .should().dependOnClassesThat().resideInAPackage("org.springframework..")
                    .because("Domain must be framework-agnostic");

            rule.check(hexagonalClasses);
        }

        @Test
        @DisplayName("Domain should not depend on JPA/Hibernate")
        void domainShouldNotDependOnJpa() {
            ArchRule rule = noClasses()
                    .that().resideInAPackage(DOMAIN_PACKAGE)
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "jakarta.persistence..",
                            "javax.persistence..",
                            "org.hibernate.."
                    )
                    .because("Domain must not be coupled to persistence frameworks");

            rule.check(hexagonalClasses);
        }

        @Test
        @DisplayName("Domain model classes should not have framework annotations")
        void domainModelShouldBePurePojo() {
            ArchRule rule = classes()
                    .that().resideInAPackage(DOMAIN_MODEL_PACKAGE)
                    .should().notBeAnnotatedWith("org.springframework.stereotype.Component")
                    .andShould().notBeAnnotatedWith("org.springframework.stereotype.Service")
                    .andShould().notBeAnnotatedWith("jakarta.persistence.Entity")
                    .because("Domain model should be pure POJOs without framework annotations");

            rule.check(hexagonalClasses);
        }
    }

    @Nested
    @DisplayName("Port Rules")
    class PortRules {

        @Test
        @DisplayName("Inbound ports (use cases) should be interfaces")
        void inboundPortsShouldBeInterfaces() {
            ArchRule rule = classes()
                    .that().resideInAPackage(DOMAIN_PORT_IN_PACKAGE)
                    .and().areTopLevelClasses()
                    .should().beInterfaces()
                    .because("Use cases (inbound ports) must be interfaces to allow multiple implementations");

            rule.check(hexagonalClasses);
        }

        @Test
        @DisplayName("Outbound ports should be interfaces")
        void outboundPortsShouldBeInterfaces() {
            ArchRule rule = classes()
                    .that().resideInAPackage(DOMAIN_PORT_OUT_PACKAGE)
                    .should().beInterfaces()
                    .because("Outbound ports must be interfaces to allow infrastructure swapping");

            rule.check(hexagonalClasses);
        }

        @Test
        @DisplayName("Ports should not depend on adapters")
        void portsShouldNotDependOnAdapters() {
            ArchRule rule = noClasses()
                    .that().resideInAnyPackage(DOMAIN_PORT_IN_PACKAGE, DOMAIN_PORT_OUT_PACKAGE)
                    .should().dependOnClassesThat().resideInAPackage(ADAPTER_PACKAGE)
                    .because("Ports define contracts and must not know about their implementations");

            rule.check(hexagonalClasses);
        }
    }

    @Nested
    @DisplayName("Adapter Rules")
    class AdapterRules {

        @Test
        @DisplayName("Web adapters should not directly depend on domain service implementations")
        void webAdaptersShouldNotDependOnDomainServices() {
            ArchRule rule = noClasses()
                    .that().resideInAPackage(ADAPTER_IN_WEB_PACKAGE)
                    .should().dependOnClassesThat()
                    .haveSimpleNameEndingWith("Service")
                    .andShould().resideInAPackage(HEXAGONAL_PACKAGE + ".domain")
                    .because("Web adapters should depend on use case interfaces, not service implementations");

            rule.check(hexagonalClasses);
        }

        @Test
        @DisplayName("Persistence adapters should implement outbound ports")
        void persistenceAdaptersShouldImplementOutboundPorts() {
            ArchRule rule = classes()
                    .that().resideInAPackage(ADAPTER_OUT_PERSISTENCE_PACKAGE)
                    .and().haveSimpleNameEndingWith("Adapter")
                    .should().implement(BookRepository.class)
                    .because("Persistence adapters must implement outbound port interfaces");

            rule.check(hexagonalClasses);
        }

        @Test
        @DisplayName("Adapters should not depend on each other")
        void adaptersShouldNotDependOnEachOther() {
            ArchRule rule = noClasses()
                    .that().resideInAPackage(ADAPTER_IN_WEB_PACKAGE)
                    .should().dependOnClassesThat().resideInAPackage(ADAPTER_OUT_PERSISTENCE_PACKAGE)
                    .because("Adapters must be independent and communicate only through the domain");

            rule.check(hexagonalClasses);
        }

        @Test
        @DisplayName("Persistence adapters should not access web adapters")
        void persistenceAdaptersShouldNotAccessWebAdapters() {
            ArchRule rule = noClasses()
                    .that().resideInAPackage(ADAPTER_OUT_PERSISTENCE_PACKAGE)
                    .should().dependOnClassesThat().resideInAPackage(ADAPTER_IN_WEB_PACKAGE)
                    .because("Outbound adapters must not depend on inbound adapters");

            rule.check(hexagonalClasses);
        }
    }

    @Nested
    @DisplayName("Dependency Flow Rules")
    class DependencyFlowRules {

        @Test
        @DisplayName("No cyclic dependencies between slices")
        void noCyclicDependencies() {
            ArchRule rule = slices()
                    .matching(HEXAGONAL_PACKAGE + ".(*)..")
                    .should().beFreeOfCycles()
                    .because("Cyclic dependencies make the codebase hard to maintain and test");

            rule.check(hexagonalClasses);
        }

        @Test
        @DisplayName("Adapters should only depend on domain, not vice versa")
        void adaptersShouldDependOnDomainNotViceVersa() {
            ArchRule rule = noClasses()
                    .that().resideInAPackage(DOMAIN_PACKAGE)
                    .should().dependOnClassesThat().resideInAPackage(ADAPTER_PACKAGE)
                    .because("Domain must not depend on adapters - dependencies flow inward");

            rule.check(hexagonalClasses);
        }

        @Test
        @DisplayName("Domain model should not depend on domain services")
        void domainModelShouldNotDependOnDomainServices() {
            ArchRule rule = noClasses()
                    .that().resideInAPackage(DOMAIN_MODEL_PACKAGE)
                    .should().dependOnClassesThat()
                    .resideInAPackage(HEXAGONAL_PACKAGE + ".domain")
                    .andShould().haveSimpleNameEndingWith("Service")
                    .because("Domain model should be independent of services");

            rule.check(hexagonalClasses);
        }
    }

    @Nested
    @DisplayName("Naming Convention Rules")
    class NamingConventionRules {

        @Test
        @DisplayName("Use case interfaces should have 'UseCase' suffix")
        void useCasesShouldHaveProperSuffix() {
            ArchRule rule = classes()
                    .that().resideInAPackage(DOMAIN_PORT_IN_PACKAGE)
                    .and().areTopLevelClasses()
                    .should().haveSimpleNameEndingWith("UseCase")
                    .because("Use case interfaces should be clearly identifiable by naming convention");

            rule.check(hexagonalClasses);
        }

        @Test
        @DisplayName("Use case command records should have 'Command' suffix")
        void useCaseCommandsShouldHaveProperSuffix() {
            ArchRule rule = classes()
                    .that().resideInAPackage(DOMAIN_PORT_IN_PACKAGE)
                    .and().areRecords()
                    .should().haveSimpleNameEndingWith("Command")
                    .because("Command records should be clearly identifiable by naming convention");

            rule.check(hexagonalClasses);
        }

        @Test
        @DisplayName("Outbound port interfaces should have 'Repository' suffix")
        void outboundPortsShouldHaveProperSuffix() {
            ArchRule rule = classes()
                    .that().resideInAPackage(DOMAIN_PORT_OUT_PACKAGE)
                    .should().haveSimpleNameEndingWith("Repository")
                    .because("Repository interfaces should be clearly identifiable by naming convention");

            rule.check(hexagonalClasses);
        }

        @Test
        @DisplayName("Persistence adapters implementing ports should have 'Adapter' suffix")
        void persistenceAdaptersShouldHaveProperSuffix() {
            ArchRule rule = classes()
                    .that().resideInAPackage(ADAPTER_OUT_PERSISTENCE_PACKAGE)
                    .and().areAssignableTo(BookRepository.class)
                    .should().haveSimpleNameEndingWith("Adapter")
                    .because("Adapter implementations should be clearly identifiable by naming convention");

            rule.check(hexagonalClasses);
        }

        @Test
        @DisplayName("JPA entities should have 'JpaEntity' suffix")
        void jpaEntitiesShouldHaveProperSuffix() {
            ArchRule rule = classes()
                    .that().resideInAPackage(ADAPTER_OUT_PERSISTENCE_PACKAGE)
                    .and().areAnnotatedWith("jakarta.persistence.Entity")
                    .should().haveSimpleNameEndingWith("JpaEntity")
                    .because("JPA entities in adapters should be clearly distinguished from domain models");

            rule.check(hexagonalClasses);
        }

        @Test
        @DisplayName("JPA repositories should have 'JpaRepository' suffix")
        void jpaRepositoriesShouldHaveProperSuffix() {
            ArchRule rule = classes()
                    .that().resideInAPackage(ADAPTER_OUT_PERSISTENCE_PACKAGE)
                    .and().areInterfaces()
                    .and().haveSimpleNameContaining("Repository")
                    .should().haveSimpleNameEndingWith("JpaRepository")
                    .because("JPA repositories should be clearly distinguished from domain port interfaces");

            rule.check(hexagonalClasses);
        }

        @Test
        @DisplayName("Web controllers should have 'Controller' suffix")
        void controllersShouldHaveProperSuffix() {
            ArchRule rule = classes()
                    .that().resideInAPackage(ADAPTER_IN_WEB_PACKAGE)
                    .and().areAnnotatedWith("org.springframework.web.bind.annotation.RestController")
                    .should().haveSimpleNameEndingWith("Controller")
                    .because("Controllers should be clearly identifiable by naming convention");

            rule.check(hexagonalClasses);
        }

        @Test
        @DisplayName("Request DTOs should have 'Request' suffix")
        void requestDtosShouldHaveProperSuffix() {
            ArchRule rule = classes()
                    .that().resideInAPackage(ADAPTER_IN_WEB_PACKAGE)
                    .and().areRecords()
                    .and().haveSimpleNameNotEndingWith("Response")
                    .should().haveSimpleNameEndingWith("Request")
                    .because("Request DTOs should be clearly identifiable by naming convention");

            rule.check(hexagonalClasses);
        }

        @Test
        @DisplayName("Response DTOs should have 'Response' suffix")
        void responseDtosShouldHaveProperSuffix() {
            ArchRule rule = classes()
                    .that().resideInAPackage(ADAPTER_IN_WEB_PACKAGE)
                    .and().areRecords()
                    .and().haveSimpleNameNotEndingWith("Request")
                    .should().haveSimpleNameEndingWith("Response")
                    .because("Response DTOs should be clearly identifiable by naming convention");

            rule.check(hexagonalClasses);
        }
    }

    @Nested
    @DisplayName("Configuration Rules")
    class ConfigurationRules {

        @Test
        @DisplayName("Only configuration classes should use @Bean annotation")
        void onlyConfigurationClassesShouldUseBeanAnnotation() {
            ArchRule rule = classes()
                    .that().containAnyMethodsThat(describe(
                            "are annotated with @Bean",
                            method -> method.isAnnotatedWith("org.springframework.context.annotation.Bean")
                    ))
                    .should().beAnnotatedWith("org.springframework.context.annotation.Configuration")
                    .because("@Bean methods should only exist in @Configuration classes");

            rule.check(hexagonalClasses);
        }

        @Test
        @DisplayName("Configuration classes should reside outside domain")
        void configurationClassesShouldResideOutsideDomain() {
            ArchRule rule = noClasses()
                    .that().resideInAPackage(DOMAIN_PACKAGE)
                    .should().beAnnotatedWith("org.springframework.context.annotation.Configuration")
                    .because("Domain layer must not contain Spring configuration");

            rule.check(hexagonalClasses);
        }
    }
}
