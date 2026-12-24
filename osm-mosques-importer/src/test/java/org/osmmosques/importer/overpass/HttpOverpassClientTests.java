package org.osmmosques.importer.overpass;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpServer;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.GZIPOutputStream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Against a local server that answers with the given status codes, one per request. */
class HttpOverpassClientTests {

    private static final String ANSWER = """
            {"osm3s": {"timestamp_osm_base": "2026-01-02T03:04:05Z"},
             "elements": [{"type": "node", "id": 1, "lat": 1, "lon": 2,
                           "timestamp": "2025-01-01T00:00:00Z", "version": 1}]}
            """;

    private final ArrayDeque<Integer> statuses = new ArrayDeque<>();
    private int requests;
    private HttpServer server;

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", exchange -> {
            requests++;
            exchange.getRequestBody().readAllBytes();
            int status = statuses.isEmpty() ? 200 : statuses.remove();
            var bytes = new ByteArrayOutputStream();
            try (var gzip = new GZIPOutputStream(bytes)) {
                gzip.write(ANSWER.getBytes(StandardCharsets.UTF_8));
            }
            exchange.getResponseHeaders().add("Content-Encoding", "gzip");
            exchange.sendResponseHeaders(status, bytes.size());
            exchange.getResponseBody().write(bytes.toByteArray());
            exchange.close();
        });
        server.start();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private Instant fetch(List<OsmElement> into) {
        String url = "http://" + server.getAddress().getHostString() + ":" + server.getAddress().getPort() + "/";
        return new HttpOverpassClient(url, "test", 2, Duration.ZERO).fetch(null, into::add);
    }

    @Test
    void asksABusyServerAgainAndReadsACompressedAnswer() {
        statuses.addAll(List.of(504, 429));
        var elements = new ArrayList<OsmElement>();

        assertThat(fetch(elements)).isEqualTo(Instant.parse("2026-01-02T03:04:05Z"));
        assertThat(elements).hasSize(1);
        assertThat(requests).isEqualTo(3);
    }

    @Test
    void givesUpEventually() {
        statuses.addAll(List.of(504, 504, 504));

        assertThatThrownBy(() -> fetch(new ArrayList<>()))
                .isInstanceOf(OverpassException.class).hasMessageContaining("after 3 attempts");
    }

    @Test
    void doesNotRepeatARejectedQuery() {
        statuses.add(400);

        assertThatThrownBy(() -> fetch(new ArrayList<>())).isInstanceOf(OverpassException.class);
        assertThat(requests).isEqualTo(1);
    }
}
