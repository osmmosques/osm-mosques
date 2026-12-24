package org.osmmosques.importer.overpass;

import java.net.http.HttpClient;
import java.time.Duration;
import java.time.Instant;
import java.util.function.Consumer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;

@Component
class HttpOverpassClient implements OverpassClient {

    private final RestClient http;
    private final String url;

    HttpOverpassClient(@Value("${importer.overpass-url}") String url,
            @Value("${importer.user-agent}") String userAgent) {
        var requests = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(30)).build());
        // Longer than the query's own time limit.
        requests.setReadTimeout(Duration.ofMinutes(20));
        this.http = RestClient.builder().requestFactory(requests).defaultHeader("User-Agent", userAgent).build();
        this.url = url;
    }

    static String query(BoundingBox area) {
        String bbox = area == null ? "" : "[bbox:" + area + "]";
        return """
                [out:json][timeout:900][maxsize:1073741824]%s;
                (
                  nwr["amenity"="place_of_worship"]["religion"="muslim"];
                  nwr["building"="mosque"];
                );
                out meta center qt;
                """.formatted(bbox);
    }

    @Override
    public Instant fetch(BoundingBox area, Consumer<OsmElement> consumer) {
        var form = new LinkedMultiValueMap<String, String>();
        form.add("data", query(area));
        return http.post().uri(url).contentType(MediaType.APPLICATION_FORM_URLENCODED).body(form)
                .exchange((request, response) -> {
                    if (!response.getStatusCode().is2xxSuccessful()) {
                        throw new OverpassException("Overpass answered " + response.getStatusCode());
                    }
                    return new OverpassResponseReader().read(response.getBody(), consumer);
                });
    }
}
