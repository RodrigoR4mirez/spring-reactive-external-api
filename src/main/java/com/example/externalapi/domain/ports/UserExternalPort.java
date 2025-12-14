package com.example.externalapi.domain.ports;

import com.example.externalapi.domain.model.User;
import reactor.core.publisher.Mono;

/**
 * Port to access external user data.
 * The infrastructure layer will implement this using WebClient.
 */
public interface UserExternalPort {
    /**
     * Fetches user data from an external provider.
     * @param id The user ID.
     * @return Mono of User.
     */
    Mono<User> fetchUserById(Long id);
}
