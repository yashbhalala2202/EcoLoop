package com.ecoloop.backend;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class AuthApiIntegrationTest {

    private static final Pattern REFRESH_COOKIE_PATTERN = Pattern.compile("ecoloop_refresh=([^;]+)");
    private static final AtomicLong NEXT_PHONE = new AtomicLong(1_000_000_000L);

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void registrationHashesPasswordAndIssuesSecureRefreshCookie() {
        String email = uniqueEmail();
        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/v1/auth/register",
                registrationRequest(email),
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).containsKeys("accessToken", "tokenType", "user");
        assertThat(response.getBody().toString()).doesNotContain("passwordHash", "password");
        assertThat(response.getHeaders().getFirst(HttpHeaders.SET_COOKIE))
                .contains("HttpOnly", "SameSite=Strict", "Path=/api/v1/auth", "Max-Age=604800");

        Map user = (Map) response.getBody().get("user");
        assertThat(user.get("role")).isEqualTo("CITIZEN");
        assertThat(user).doesNotContainKey("password");
    }

    @Test
    void collectorCanRegisterAndExistingAccountCanLogIn() {
        String email = uniqueEmail();
        Map<String, Object> registrationRequest = registrationRequest(email);
        registrationRequest.put("role", "COLLECTOR");
        ResponseEntity<Map> registered = restTemplate.postForEntity(
                "/api/v1/auth/register",
                registrationRequest,
                Map.class
        );
        assertThat(registered.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(((Map) registered.getBody().get("user")).get("role")).isEqualTo("COLLECTOR");

        ResponseEntity<Map> login = restTemplate.postForEntity(
                "/api/v1/auth/login",
                Map.of("email", email, "password", "StrongPass123!"),
                Map.class
        );
        assertThat(login.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(login.getBody()).containsKeys("accessToken", "user");
        assertThat(login.getHeaders().getFirst(HttpHeaders.SET_COOKIE)).contains("HttpOnly");
    }

    @Test
    void refreshRotatesCookieAndLogoutRevokesTheNewRefreshToken() {
        ResponseEntity<Map> registration = restTemplate.postForEntity(
                "/api/v1/auth/register",
                registrationRequest(uniqueEmail()),
                Map.class
        );
        String firstCookie = cookieValue(registration);

        ResponseEntity<Map> refreshed = restTemplate.exchange(
                "/api/v1/auth/refresh",
                HttpMethod.POST,
                new HttpEntity<>(cookieHeaders(firstCookie)),
                Map.class
        );
        assertThat(refreshed.getStatusCode()).isEqualTo(HttpStatus.OK);
        String secondCookie = cookieValue(refreshed);
        assertThat(secondCookie).isNotEqualTo(firstCookie);

        ResponseEntity<Map> reused = restTemplate.exchange(
                "/api/v1/auth/refresh",
                HttpMethod.POST,
                new HttpEntity<>(cookieHeaders(firstCookie)),
                Map.class
        );
        assertThat(reused.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);

        ResponseEntity<Void> logout = restTemplate.exchange(
                "/api/v1/auth/logout",
                HttpMethod.POST,
                new HttpEntity<>(cookieHeaders(secondCookie)),
                Void.class
        );
        assertThat(logout.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        ResponseEntity<Map> afterLogout = restTemplate.exchange(
                "/api/v1/auth/refresh",
                HttpMethod.POST,
                new HttpEntity<>(cookieHeaders(secondCookie)),
                Map.class
        );
        assertThat(afterLogout.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void loginRejectsInvalidCredentialsAndRegistrationValidatesStrongPassword() {
        ResponseEntity<Map> invalidLogin = restTemplate.postForEntity(
                "/api/v1/auth/login",
                Map.of("email", uniqueEmail(), "password", "incorrect"),
                Map.class
        );
        assertThat(invalidLogin.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(invalidLogin.getBody().get("message")).isEqualTo("Email or password is incorrect.");

        Map<String, Object> request = registrationRequest(uniqueEmail());
        request.put("password", "weak");
        ResponseEntity<Map> invalidRegistration = restTemplate.postForEntity(
                "/api/v1/auth/register",
                request,
                Map.class
        );
        assertThat(invalidRegistration.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void accessTokenAuthenticatesExistingProfileEndpoint() {
        String email = uniqueEmail();
        restTemplate.postForEntity(
                "/api/v1/auth/register",
                registrationRequest(email),
                Map.class
        );
        ResponseEntity<Map> loggedIn = restTemplate.postForEntity(
                "/api/v1/auth/login",
                Map.of("email", email, "password", "StrongPass123!"),
                Map.class
        );
        String accessToken = (String) loggedIn.getBody().get("accessToken");

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        ResponseEntity<Map> profile = restTemplate.exchange(
                "/api/v1/users/me",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                Map.class
        );

        assertThat(profile.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(profile.getBody()).containsKeys("id", "fullName", "email");
        assertThat(profile.getBody().toString()).doesNotContain("password");
    }

    private Map<String, Object> registrationRequest(String email) {
        return new java.util.HashMap<>(Map.of(
                "fullName", "EcoLoop Test User",
                "email", email,
                "phone", Long.toString(NEXT_PHONE.incrementAndGet()),
                "password", "StrongPass123!",
                "role", "CITIZEN"
        ));
    }

    private String uniqueEmail() {
        return "auth-" + UUID.randomUUID() + "@example.test";
    }

    private HttpHeaders cookieHeaders(String cookieValue) {
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.COOKIE, "ecoloop_refresh=" + cookieValue);
        return headers;
    }

    private String cookieValue(ResponseEntity<?> response) {
        String setCookie = response.getHeaders().getFirst(HttpHeaders.SET_COOKIE);
        Matcher matcher = REFRESH_COOKIE_PATTERN.matcher(setCookie);
        assertThat(matcher.find()).isTrue();
        return matcher.group(1);
    }
}
