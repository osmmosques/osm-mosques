package org.osmmosques.importer;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

class ModularityTests {

    private final ApplicationModules modules = ApplicationModules.of(ImporterApplication.class);

    @Test
    void moduleBoundariesHold() {
        modules.verify();
    }

    /** Module diagrams and descriptions, in {@code target/spring-modulith-docs}. */
    @Test
    void writeModuleDocumentation() {
        new Documenter(modules).writeDocumentation();
    }
}
