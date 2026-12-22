package com.ecoloop.backend.service;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.ecoloop.backend.dto.LocationSearchResult;
import com.ecoloop.backend.exception.GeocodingUnavailableException;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class ReverseGeocodingService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReverseGeocodingService.class);
    private static final Duration CACHE_TTL = Duration.ofHours(24);
    private static final long MIN_REQUEST_INTERVAL_NANOS = Duration.ofSeconds(1).toNanos();
    private static final int MAX_CACHE_ENTRIES = 1000;
    private static final String DEFAULT_SEARCH_ENDPOINT = "https://nominatim.openstreetmap.org/search";

    private final RestClient restClient;
    private final String reverseEndpoint;
    private final String searchEndpoint;
    private final Map<CoordinateKey, CacheEntry> reverseCache = new LinkedHashMap<>();
    private final Map<String, SearchCacheEntry> searchCache = new LinkedHashMap<>();
    private long nextRequestNanos;

    @Autowired
    public ReverseGeocodingService(
            RestClient.Builder restClientBuilder,
            @Value("${app.geocoding.endpoint:https://nominatim.openstreetmap.org/reverse}") String reverseEndpoint,
            @Value("${app.geocoding.search-endpoint:https://nominatim.openstreetmap.org/search}")
            String searchEndpoint,
            @Value("${app.geocoding.user-agent:EcoLoop/1.0}") String userAgent
    ) {
        this.restClient = restClientBuilder
                .defaultHeader(HttpHeaders.USER_AGENT, userAgent)
                .defaultHeader(HttpHeaders.ACCEPT, "application/json")
                .build();
        this.reverseEndpoint = reverseEndpoint;
        this.searchEndpoint = searchEndpoint;
    }

    public ReverseGeocodingService(
            RestClient.Builder restClientBuilder,
            String reverseEndpoint,
            String userAgent
    ) {
        this(restClientBuilder, reverseEndpoint, DEFAULT_SEARCH_ENDPOINT, userAgent);
    }

    public synchronized String reverseGeocode(double latitude, double longitude) {
        CoordinateKey key = new CoordinateKey(roundCoordinate(latitude), roundCoordinate(longitude));
        CacheEntry cached = reverseCache.get(key);
        Instant now = Instant.now();
        if (cached != null && cached.expiresAt().isAfter(now)) {
            return cached.address();
        }
        if (cached != null) {
            reverseCache.remove(key);
        }

        waitForRequestSlot();
        URI uri = UriComponentsBuilder.fromUriString(reverseEndpoint)
                .queryParam("format", "jsonv2")
                .queryParam("lat", key.latitude())
                .queryParam("lon", key.longitude())
                .build()
                .encode()
                .toUri();
        NominatimResponse result;
        try {
            result = restClient.get().uri(uri).retrieve().body(NominatimResponse.class);
        } catch (RestClientException exception) {
            LOGGER.warn("Nominatim reverse geocoding failed for rounded coordinates {},{}", key.latitude(),
                    key.longitude(), exception);
            throw new GeocodingUnavailableException(
                    "Address lookup is temporarily unavailable. You can enter the address manually.",
                    exception
            );
        }
        if (result == null || result.displayName() == null || result.displayName().isBlank()) {
            throw new GeocodingUnavailableException(
                    "No address was found for this location. You can enter the address manually."
            );
        }

        evictExpiredReverseEntries(now);
        reverseCache.put(key, new CacheEntry(result.displayName(), now.plus(CACHE_TTL)));
        return result.displayName();
    }

    public synchronized List<LocationSearchResult> searchLocations(String query) {
        String normalizedQuery = query.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
        SearchCacheEntry cached = searchCache.get(normalizedQuery);
        Instant now = Instant.now();
        if (cached != null && cached.expiresAt().isAfter(now)) {
            return cached.results();
        }
        if (cached != null) {
            searchCache.remove(normalizedQuery);
        }

        waitForRequestSlot();
        URI uri = UriComponentsBuilder.fromUriString(searchEndpoint)
                .queryParam("format", "jsonv2")
                .queryParam("limit", 5)
                .queryParam("q", query.trim())
                .build()
                .encode()
                .toUri();
        NominatimSearchResult[] response;
        try {
            response = restClient.get().uri(uri).retrieve().body(NominatimSearchResult[].class);
        } catch (RestClientException exception) {
            LOGGER.warn("Nominatim location search failed.", exception);
            throw new GeocodingUnavailableException(
                    "Location search is temporarily unavailable. Please try again.",
                    exception
            );
        }
        if (response == null) {
            throw new GeocodingUnavailableException("Location search returned an invalid response.");
        }

        List<LocationSearchResult> results = Arrays.stream(response)
                .map(this::toLocationSearchResult)
                .toList();
        Instant cachedAt = Instant.now();
        evictExpiredSearchEntries(cachedAt);
        searchCache.put(normalizedQuery, new SearchCacheEntry(results, cachedAt.plus(CACHE_TTL)));
        return results;
    }

    private void waitForRequestSlot() {
        long waitNanos = nextRequestNanos - System.nanoTime();
        if (waitNanos > 0) {
            try {
                long millis = waitNanos / 1_000_000;
                int nanos = (int) (waitNanos % 1_000_000);
                Thread.sleep(millis, nanos);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new GeocodingUnavailableException("Location lookup was interrupted. Please try again.",
                        exception);
            }
        }
        nextRequestNanos = System.nanoTime() + MIN_REQUEST_INTERVAL_NANOS;
    }

    private void evictExpiredReverseEntries(Instant now) {
        Iterator<Map.Entry<CoordinateKey, CacheEntry>> iterator = reverseCache.entrySet().iterator();
        while (iterator.hasNext()) {
            if (!iterator.next().getValue().expiresAt().isAfter(now)) {
                iterator.remove();
            }
        }
        while (reverseCache.size() >= MAX_CACHE_ENTRIES) {
            iterator = reverseCache.entrySet().iterator();
            if (iterator.hasNext()) {
                iterator.next();
                iterator.remove();
            }
        }
    }

    private void evictExpiredSearchEntries(Instant now) {
        Iterator<Map.Entry<String, SearchCacheEntry>> iterator = searchCache.entrySet().iterator();
        while (iterator.hasNext()) {
            if (!iterator.next().getValue().expiresAt().isAfter(now)) {
                iterator.remove();
            }
        }
        while (searchCache.size() >= MAX_CACHE_ENTRIES) {
            iterator = searchCache.entrySet().iterator();
            if (iterator.hasNext()) {
                iterator.next();
                iterator.remove();
            }
        }
    }

    private LocationSearchResult toLocationSearchResult(NominatimSearchResult result) {
        if (result.displayName() == null || result.displayName().isBlank()
                || result.latitude() == null || result.longitude() == null
                || result.latitude().compareTo(BigDecimal.valueOf(-90)) < 0
                || result.latitude().compareTo(BigDecimal.valueOf(90)) > 0
                || result.longitude().compareTo(BigDecimal.valueOf(-180)) < 0
                || result.longitude().compareTo(BigDecimal.valueOf(180)) > 0) {
            throw new GeocodingUnavailableException("Location search returned an invalid result.");
        }
        return new LocationSearchResult(result.displayName(), result.latitude(), result.longitude());
    }

    private double roundCoordinate(double coordinate) {
        return Math.round(coordinate * 100_000.0) / 100_000.0;
    }

    private record CoordinateKey(double latitude, double longitude) {
    }

    private record CacheEntry(String address, Instant expiresAt) {
    }

    private record SearchCacheEntry(List<LocationSearchResult> results, Instant expiresAt) {
    }

    private record NominatimResponse(@JsonProperty("display_name") String displayName) {
    }

    private record NominatimSearchResult(
            @JsonProperty("display_name") String displayName,
            @JsonProperty("lat") BigDecimal latitude,
            @JsonProperty("lon") BigDecimal longitude
    ) {
    }
}
