package com.ecoloop.backend;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.math.BigDecimal;

import com.ecoloop.backend.dto.LocationSearchResult;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.ecoloop.backend.service.ReverseGeocodingService;

class ReverseGeocodingServiceTest {

    @Test
    void usesIdentifyingUserAgentAndCachesRoundedCoordinates() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo(org.hamcrest.Matchers.allOf(
                        org.hamcrest.Matchers.containsString("lat=23.0225"),
                        org.hamcrest.Matchers.containsString("lon=72.5714")
                )))
                .andExpect(header(HttpHeaders.USER_AGENT, "EcoLoop test"))
                .andRespond(withSuccess(
                        "{\"display_name\":\"Ahmedabad, Gujarat, India\"}",
                        MediaType.APPLICATION_JSON
                ));
        ReverseGeocodingService service = new ReverseGeocodingService(
                builder,
                "https://nominatim.example.test/reverse",
                "EcoLoop test"
        );

        assertThat(service.reverseGeocode(23.0225001, 72.5714001))
                .isEqualTo("Ahmedabad, Gujarat, India");
        assertThat(service.reverseGeocode(23.0225002, 72.5714002))
                .isEqualTo("Ahmedabad, Gujarat, India");

        server.verify();
    }

    @Test
    void searchesLocationsWithIdentifyingUserAgentAndCachesNormalizedQuery() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo(org.hamcrest.Matchers.allOf(
                        org.hamcrest.Matchers.containsString("q=Ahmedabad%20India"),
                        org.hamcrest.Matchers.containsString("limit=5")
                )))
                .andExpect(header(HttpHeaders.USER_AGENT, "EcoLoop test"))
                .andRespond(withSuccess(
                        """
                                [{"display_name":"Ahmedabad, Gujarat, India","lat":"23.0225","lon":"72.5714"}]
                                """,
                        MediaType.APPLICATION_JSON
                ));
        ReverseGeocodingService service = new ReverseGeocodingService(
                builder,
                "https://nominatim.example.test/reverse",
                "https://nominatim.example.test/search",
                "EcoLoop test"
        );

        var results = service.searchLocations("Ahmedabad India");

        assertThat(results).containsExactly(new LocationSearchResult(
                "Ahmedabad, Gujarat, India",
                new BigDecimal("23.0225"),
                new BigDecimal("72.5714")
        ));
        assertThat(service.searchLocations("  ahmedabad   india ")).isEqualTo(results);

        server.verify();
    }
}
