package hu.mik.pte.prog5.finalstracker.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import hu.mik.pte.prog5.finalstracker.model.EquipmentType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;

@Component
public class ArenyzeClient {
    private final RestClient client;
    private final String apiKey;

    public ArenyzeClient(@Value("${ARENYZE_API_KEY:}") String apiKey,
                         @Value("${arenyze.base-url:https://public-api.arenyze.com/thefinals/api}") String baseUrl) {
        this.apiKey = apiKey.strip();
        var http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        var factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(10));
        client = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    List<Item> items(EquipmentType type) {
        if (apiKey.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Set ARENYZE_API_KEY on the backend to import.");
        }
        String section = switch (type) {
            case WEAPON -> "weapons";
            case GADGET -> "gadgets";
            case SPECIALIZATION -> "specializations";
        };
        try {
            Catalog result = client.get().uri("/items/{section}", section).header("api-key", apiKey)
                    .retrieve().body(Catalog.class);
            if (result == null || !section.equals(result.section()) || result.items() == null || result.items().isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Arenyze returned an unexpected catalog.");
            }
            return result.items();
        } catch (RestClientResponseException exception) {
            String message = switch (exception.getStatusCode().value()) {
                case 401, 403 -> "Arenyze rejected the API key or its access to the catalog.";
                case 429 -> "The Arenyze request limit was reached. Try again later.";
                default -> "Arenyze could not return the " + section + " catalog.";
            };
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, message);
        } catch (RestClientException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The Arenyze catalog could not be read.");
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Catalog(String section, List<Item> items) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Item(String kind, String slug, String name, String category, String build, List<String> builds, Stats stats) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Stats(BigDecimal bodyDamage, BigDecimal headshotDamage, BigDecimal rpm, BigDecimal magSize,
                 BigDecimal reloadFull, BigDecimal falloffMin, BigDecimal falloffMax, BigDecimal falloffMultiplier,
                 BigDecimal cooldown, BigDecimal uses, BigDecimal duration, BigDecimal ammo,
                 BigDecimal damage, BigDecimal health) {}
}
