package com.example.externalapi.application.usecases;

import com.example.externalapi.domain.model.User;
import reactor.core.publisher.Mono;

/**
 * Use Case for User operations.
 */
public interface UserUseCase {
    /**
     * Gets a user by ID and enriches it with the source header.
     * @param id The ID.
     * @param source The source header value.
     * @return Mono of User.
     */
    Mono<User> getUser(Long id, String source);
}
