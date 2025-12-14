package com.example.externalapi;

import com.example.externalapi.domain.model.User;
import com.example.externalapi.domain.ports.UserExternalPort;
import com.example.externalapi.infrastructure.adapters.input.rest.dto.UserResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@SpringBootTest
@AutoConfigureWebTestClient
class IntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private UserExternalPort userExternalPort;

    @Test
    void testGetUserById_Success() {
        // Mocking the external port behavior
        // We simulate that the external service returns a valid user
        User mockUser = User.builder()
                .id(1L)
                .name("Leanne Graham")
                .email("sincere@april.biz")
                .build();

        given(userExternalPort.fetchUserById(1L))
                .willReturn(Mono.just(mockUser));

        // Perform the request
        webTestClient.get().uri("/users/1")
                .header("X-Request-Source", "IntegrationTest")
                .exchange()
                .expectStatus().isOk()
                .expectBody(UserResponse.class)
                .value(response -> {
                    assertThat(response.getId()).isEqualTo(1L);
                    assertThat(response.getName()).isEqualTo("Leanne Graham");
                    // Verify enrichment logic
                    assertThat(response.getSource()).isEqualTo("IntegrationTest");
                });
    }

    @Test
    void testGetUserById_NotFound() {
        // Mocking external service returning empty (user not found)
        given(userExternalPort.fetchUserById(999L))
                .willReturn(Mono.empty());

        webTestClient.get().uri("/users/999")
                .header("X-Request-Source", "Test")
                .exchange()
                .expectStatus().isNotFound();
    }
}
