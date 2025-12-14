package com.example.externalapi.infrastructure.adapters.output.external;

import com.example.externalapi.domain.model.User;
import com.example.externalapi.domain.ports.UserExternalPort;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * Adapter that implements the UserExternalPort using WebClient.
 * Consumes the JSONPlaceholder API.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ExternalUserAdapter implements UserExternalPort {

    private final WebClient webClient;

    /**
     * DTO to map the external JSON response.
     * JSONPlaceholder User structure: { "id": 1, "name": "...", "email": "...", ... }
     */
    @Data
    static class ExternalUserDto {
        private Long id;
        private String name;
        private String email;
    }

    /**
     * Fetches user from https://jsonplaceholder.typicode.com/users/{id}
     * <p>
     * Reactive Flow:
     * 1. webClient.get().uri(...) prepares the request.
     * 2. retrieve(): executes the request.
     * 3. bodyToMono(ExternalUserDto.class): decodes JSON to local DTO.
     * 4. map(this::toDomain): converts DTO to Domain User.
     * </p>
     */
    @Override
    public Mono<User> fetchUserById(Long id) {
        return webClient.get()
                .uri("/users/{id}", id)
                .retrieve()
                .bodyToMono(ExternalUserDto.class)
                .map(this::toDomain)
                .doOnError(e -> log.error("Error fetching user from external API", e));
    }

    private User toDomain(ExternalUserDto dto) {
        return User.builder()
                .id(dto.getId())
                .name(dto.getName())
                .email(dto.getEmail())
                .build();
    }
}
