package com.ecoloop.backend.service;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import com.ecoloop.backend.exception.GeocodingUnavailableException;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private final RestClient restClient;
    private final String endpoint;
    private final Map<CoordinateKey, CacheEntry> cache = new LinkedHashMap<>();
    private long nextRequestNanos;

    public ReverseGeocodingService(
            RestClient.Builder restClientBuilder,
            @Value("${app.geocoding.endpoint:https://nominatim.openstreetmap.org/reverse}") String endpoint,
            @Value("${app.geocoding.user-agent:EcoLoop/1.0}") String userAgent
    ) {
        this.restClient = restClientBuilder
                .defaultHeader(HttpHeaders.USER_AGENT, userAgent)
                .defaultHeader(HttpHeaders.ACCEPT, "application/json")
                .build();
        this.endpoint = endpoint;
    }

    public synchronized String reverseGeocode(double latitude, double longitude) {
        CoordinateKey key = new CoordinateKey(roundCoordinate(latitude), roundCoordinate(longitude));
        CacheEntry cached = cache.get(key);
        Instant now = Instant.now();
        if (cached != null && cached.expiresAt().isAfter(now)) {
            return cached.address();
        }
        if (cached != null) {
            cache.remove(key);
        }

        waitForRequestSlot();
        URI uri = UriComponentsBuilder.fromUriString(endpoint)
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

        evictExpiredEntries(now);
        cache.put(key, new CacheEntry(result.displayName(), now.plus(CACHE_TTL)));
        return result.displayName();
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
                throw new GeocodingUnavailableException("Address lookup was interrupted. Please try again.",
                        exception);
            }
        }
        nextRequestNanos = System.nanoTime() + MIN_REQUEST_INTERVAL_NANOS;
    }

    private void evictExpiredEntries(Instant now) {
        Iterator<Map.Entry<CoordinateKey, CacheEntry>> iterator = cache.entrySet().iterator();
        while (iterator.hasNext()) {
            if (!iterator.next().getValue().expiresAt().isAfter(now)) {
                iterator.remove();
            }
        }
        while (cache.size() >= MAX_CACHE_ENTRIES) {
            iterator = cache.entrySet().iterator();
            if (iterator.hasNext()) {
                iterator.next();
                iterator.remove();
            }
        }
    }

    private double roundCoordinate(double coordinate) {
        return Math.round(coordinate * 100_000.0) / 100_000.0;
    }

    private record CoordinateKey(double latitude, double longitude) {
    }

    private record CacheEntry(String address, Instant expiresAt) {
    }

    private record NominatimResponse(@JsonProperty("display_name") String displayName) {
    }
}
