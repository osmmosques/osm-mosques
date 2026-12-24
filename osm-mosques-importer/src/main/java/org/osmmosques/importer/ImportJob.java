package org.osmmosques.importer;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.osmmosques.importer.classify.Classifier;
import org.osmmosques.importer.load.ImportRuns;
import org.osmmosques.importer.load.PlaceLoader;
import org.osmmosques.importer.overpass.BoundingBox;
import org.osmmosques.importer.overpass.OverpassClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** One import from start to end. */
@Component
class ImportJob {

    private static final Logger LOG = LoggerFactory.getLogger(ImportJob.class);
    private static final int BATCH = 1000;

    private final OverpassClient overpass;
    private final Classifier classifier;
    private final PlaceLoader loader;
    private final ImportRuns runs;
    private final BoundingBox area;
    private final double maxShrink;

    ImportJob(OverpassClient overpass, Classifier classifier, PlaceLoader loader, ImportRuns runs,
            @Value("${importer.area}") String area, @Value("${importer.max-shrink}") double maxShrink) {
        this.overpass = overpass;
        this.classifier = classifier;
        this.loader = loader;
        this.runs = runs;
        this.area = area.isBlank() ? null : BoundingBox.parse(area);
        this.maxShrink = maxShrink;
    }

    ImportRuns.Status run() {
        long runId = runs.start(area);
        LOG.info("Run {} for {}", runId, area == null ? "the world" : area);
        try {
            var batch = new ArrayList<PlaceLoader.Entry>(BATCH);
            var counts = new int[3]; // stored, not matching, without a position
            Instant dataTime = overpass.fetch(area, element -> {
                var classification = classifier.classify(element);
                if (classification.isEmpty()) {
                    counts[1]++;
                } else if (element.lat() == null || element.lon() == null) {
                    counts[2]++;
                } else {
                    batch.add(new PlaceLoader.Entry(element, classification.get()));
                    counts[0]++;
                    if (batch.size() == BATCH) {
                        flush(runId, batch);
                    }
                }
            });
            flush(runId, batch);
            String message = counts[1] + " not matching the definition, " + counts[2] + " without a position";

            var previous = runs.lastSucceededPlaces(area);
            if (previous.isPresent() && counts[0] < previous.getAsInt() * (1 - maxShrink)) {
                message = "Only " + counts[0] + " places after " + previous.getAsInt() + "; nothing deleted. " + message;
                runs.finish(runId, ImportRuns.Status.REJECTED, dataTime, counts[0], message);
                LOG.warn("Run {} rejected: {}", runId, message);
                return ImportRuns.Status.REJECTED;
            }
            loader.complete(runId, area);
            runs.finish(runId, ImportRuns.Status.SUCCEEDED, dataTime, counts[0], message);
            LOG.info("Run {}: {} places, data of {}; {}", runId, counts[0], dataTime, message);
            return ImportRuns.Status.SUCCEEDED;
        } catch (RuntimeException e) {
            runs.finish(runId, ImportRuns.Status.FAILED, null, null, e.toString());
            throw e;
        }
    }

    private void flush(long runId, List<PlaceLoader.Entry> batch) {
        if (!batch.isEmpty()) {
            loader.upsert(runId, List.copyOf(batch));
            batch.clear();
        }
    }
}
