package org.osmmosques.importer.overpass;

import java.io.InputStream;
import java.net.http.HttpClient;
import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.function.Consumer;
import java.util.zip.GZIPInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

@Component
class HttpOverpassClient {

    private static final Logger LOG = LoggerFactory.getLogger(HttpOverpassClient.class);

    /** The server is busy or asks to slow down. */
    private static final Set<Integer> TRY_LATER = Set.of(429, 502, 503, 504);

    private final int retries;
    private final Duration firstWait;
    private final RestClient http;
    private final String url;

    HttpOverpassClient(@Value("${importer.overpass-url}") String url,
            @Value("${importer.user-agent}") String userAgent,
            @Value("${importer.retries}") int retries,
            @Value("${importer.retry-wait}") Duration firstWait) {
        var requests = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(30)).build());
        // Longer than the query's own time limit.
        requests.setReadTimeout(Duration.ofMinutes(20));
        this.http = RestClient.builder().requestFactory(requests).defaultHeader("User-Agent", userAgent).build();
        this.url = url;
        this.retries = retries;
        this.firstWait = firstWait;
    }

    /*
     * The limits in the query are what the server has to set aside, and a busy server turns large
     * requests away first. The whole world returned 150 MB, in under a minute on a quiet server and not
     * within five on a busy one (2026-12).
     */
    static String query(BoundingBox area) {
        String bbox = area == null ? "" : "[bbox:" + area + "]";
        return """
                [out:json][timeout:900][maxsize:536870912]%s;
                (
                  nwr["amenity"="place_of_worship"]["religion"="muslim"];
                  nwr["building"="mosque"];
                );
                out meta center qt;
                """.formatted(bbox);
    }

    /** See {@link OverpassClient#fetch}; callers go through {@link KeptDownloads}. */
    Instant fetch(BoundingBox area, Consumer<OsmElement> consumer) {
        var form = new LinkedMultiValueMap<String, String>();
        form.add("data", query(area));
        Duration wait = firstWait;
        for (int retry = 0; ; retry++) {
            try {
                return attempt(form, consumer);
            } catch (Busy busy) {
                if (retry == retries) {
                    throw new OverpassException(busy.getMessage() + " after " + (retry + 1) + " attempts");
                }
                LOG.warn("{}, trying again in {} s", busy.getMessage(), wait.toSeconds());
                pause(wait);
                wait = wait.multipliedBy(2);
            }
        }
    }

    /** Only thrown before any element was read, so that trying again cannot deliver one twice. */
    private static class Busy extends OverpassException {

        Busy(String message) {
            super(message);
        }
    }

    private Instant attempt(MultiValueMap<String, String> form, Consumer<OsmElement> consumer) {
        return http.post().uri(url).contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header(HttpHeaders.ACCEPT_ENCODING, "gzip").body(form)
                .exchange((request, response) -> {
                    int status = response.getStatusCode().value();
                    if (TRY_LATER.contains(status)) {
                        throw new Busy("Overpass answered " + response.getStatusCode());
                    }
                    if (!response.getStatusCode().is2xxSuccessful()) {
                        throw new OverpassException("Overpass answered " + response.getStatusCode());
                    }
                    boolean compressed = "gzip".equalsIgnoreCase(
                            response.getHeaders().getFirst(HttpHeaders.CONTENT_ENCODING));
                    InputStream body = compressed ? new GZIPInputStream(response.getBody()) : response.getBody();
                    return new OverpassResponseReader().read(body, consumer);
                });
    }

    private static void pause(Duration wait) {
        try {
            Thread.sleep(wait);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new OverpassException("Interrupted while waiting for Overpass");
        }
    }
}
