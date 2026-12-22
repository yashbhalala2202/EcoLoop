package com.ecoloop.backend;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import com.ecoloop.backend.dto.LocationSearchResult;
import com.ecoloop.backend.service.ReverseGeocodingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class GeoApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReverseGeocodingService reverseGeocodingService;

    @Test
    @org.springframework.security.test.context.support.WithMockUser(
            username = "citizen@example.com",
            roles = "CITIZEN"
    )
    void searchReturnsLocationCoordinatesForMapSelection() throws Exception {
        when(reverseGeocodingService.searchLocations("Ahmedabad"))
                .thenReturn(List.of(new LocationSearchResult(
                        "Ahmedabad, Gujarat, India",
                        new BigDecimal("23.0225"),
                        new BigDecimal("72.5714")
                )));

        mockMvc.perform(get("/api/v1/geo/search")
                        .param("q", "Ahmedabad")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].displayName").value("Ahmedabad, Gujarat, India"))
                .andExpect(jsonPath("$[0].latitude").value(23.0225))
                .andExpect(jsonPath("$[0].longitude").value(72.5714));
    }

    @Test
    @org.springframework.security.test.context.support.WithMockUser(
            username = "citizen@example.com",
            roles = "CITIZEN"
    )
    void reverseLookupAcceptsTheGeoCoordinateParameterNames() throws Exception {
        when(reverseGeocodingService.reverseGeocode(23.0225, 72.5714))
                .thenReturn("Ahmedabad, Gujarat, India");

        mockMvc.perform(get("/api/v1/geo/reverse")
                        .param("lat", "23.0225")
                        .param("lng", "72.5714"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.address").value("Ahmedabad, Gujarat, India"));
    }

    @Test
    @org.springframework.security.test.context.support.WithMockUser(
            username = "citizen@example.com",
            roles = "CITIZEN"
    )
    void rejectsInvalidSearchQueriesAndCoordinates() throws Exception {
        mockMvc.perform(get("/api/v1/geo/search").param("q", " "))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/geo/reverse")
                        .param("lat", "91")
                        .param("lng", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void locationSearchRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/geo/search").param("q", "Ahmedabad"))
                .andExpect(status().isUnauthorized());
    }
}
