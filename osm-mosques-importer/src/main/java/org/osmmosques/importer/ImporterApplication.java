package org.osmmosques.importer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Command line job: fetch, classify, load, exit. */
@SpringBootApplication
public class ImporterApplication {

    public static void main(String[] args) {
        System.exit(SpringApplication.exit(SpringApplication.run(ImporterApplication.class, args)));
    }
}
