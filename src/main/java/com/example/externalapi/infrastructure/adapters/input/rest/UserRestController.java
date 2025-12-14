package com.example.externalapi.infrastructure.adapters.input.rest;

import com.example.externalapi.application.usecases.UserUseCase;
import com.example.externalapi.domain.model.User;
import com.example.externalapi.infrastructure.adapters.input.rest.api.UsersApi;
import com.example.externalapi.infrastructure.adapters.input.rest.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequiredArgsConstructor
public class UserRestController implements UsersApi {

    private final UserUseCase userUseCase;

    /**
     * GET /users/{id}
     * Handles the X-Request-Source header via the generated interface signature.
     * <p>
     * Flow:
     * 1. Receives ID and Header.
     * 2. Calls UseCase.
     * 3. Maps Domain User to API Response DTO.
     * </p>
     */
    @Override
    public Mono<ResponseEntity<UserResponse>> getUserById(Long id, String xRequestSource, ServerWebExchange exchange) {
        log.info("Incoming request for user {} from source {}", id, xRequestSource);
        return userUseCase.getUser(id, xRequestSource)
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .switchIfEmpty(Mono.just(ResponseEntity.notFound().build()));
    }

    private UserResponse toResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setSource(user.getSource());
        return response;
    }
}
