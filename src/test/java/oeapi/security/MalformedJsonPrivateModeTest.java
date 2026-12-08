package oeapi.security;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

/**
 * Error statuses must survive the container's ERROR dispatch when security is on.
 *
 * These need a real server (RANDOM_PORT): MockMvc never performs the dispatch to
 * /error, so it cannot see a 400 or 401 being replaced by a 403 there.
 */
@AutoConfigureWebTestClient
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
    "ooapi.security.enabled=true",
    "ooapi.security.mode=private",
    "app.static.token.allow=true"
})
class MalformedJsonPrivateModeTest {

    private static final String MALFORMED_JSON = "{ \"givenName\": \"Ada\", ";

    @Autowired
    private WebTestClient webTestClient;

    @Value("${app.static.token.value}")
    private String staticTokenValue;

    @Test
    void malformedJsonWithValidTokenIsBadRequest() {
        webTestClient.post()
                .uri("/persons")
                .header("Authorization", "Bearer " + staticTokenValue)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(MALFORMED_JSON)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.title").isNotEmpty()
                .jsonPath("$.details").isNotEmpty();
    }

    @Test
    void malformedJsonWithoutTokenIsStillRejected() {
        webTestClient.post()
                .uri("/persons")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(MALFORMED_JSON)
                .exchange()
                .expectStatus().isForbidden();
    }

    @Test
    void badTokenIsUnauthorizedNotForbidden() {
        webTestClient.get()
                .uri("/persons")
                .header("Authorization", "Bearer not-a-valid-token")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void errorPageIsNotOpenedToAnonymousClients() {
        webTestClient.get()
                .uri("/error")
                .exchange()
                .expectStatus().isForbidden();
    }
}
