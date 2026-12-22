package com.ecoloop.backend.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

class SecurityConfigTest {

    private final SecurityConfig securityConfig = new SecurityConfig();

    @Test
    void allowsOnlyConfiguredExactOrigins() {
        CorsConfigurationSource source = securityConfig.corsConfigurationSource(List.of(
                "http://localhost:5173",
                "https://192.168.1.10:5173"
        ));
        CorsConfiguration configuration = source.getCorsConfiguration(
                new MockHttpServletRequest("GET", "/api/v1/health")
        );

        assertThat(configuration.getAllowedOrigins())
                .containsExactly("http://localhost:5173", "https://192.168.1.10:5173");
        assertThat(configuration.checkOrigin("https://192.168.1.10:5173"))
                .isEqualTo("https://192.168.1.10:5173");
        assertThat(configuration.checkOrigin("https://attacker.example"))
                .isNull();
        assertThat(configuration.getAllowCredentials()).isTrue();
    }

    @Test
    void rejectsWildcardAndEmptyOriginLists() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> securityConfig.corsConfigurationSource(List.of("*")));
        assertThatIllegalArgumentException()
                .isThrownBy(() -> securityConfig.corsConfigurationSource(List.of()));
    }
}
