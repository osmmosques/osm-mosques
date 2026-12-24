package org.osmmosques.importer;

import org.osmmosques.importer.load.ImportRuns;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.stereotype.Component;

/** Starts the job with the application; a run that did not succeed fails the process. */
@Component
@ConditionalOnBooleanProperty(name = "importer.run-on-start", matchIfMissing = true)
class ImportRunner implements ApplicationRunner {

    private final ImportJob job;

    ImportRunner(ImportJob job) {
        this.job = job;
    }

    @Override
    public void run(ApplicationArguments args) {
        ImportRuns.Status status = job.run();
        if (status != ImportRuns.Status.SUCCEEDED) {
            throw new IllegalStateException("Import " + status);
        }
    }
}
