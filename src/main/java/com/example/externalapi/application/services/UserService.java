package com.example.externalapi.application.services;

import com.example.externalapi.application.usecases.UserUseCase;
import com.example.externalapi.domain.model.User;
import com.example.externalapi.domain.ports.UserExternalPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService implements UserUseCase {

    private final UserExternalPort userExternalPort;

    /**
     * Orchestrates fetching user from external source and setting the source attribute.
     * <p>
     * Reactive Flow:
     * 1. Call port to fetch user (External call).
     * 2. map: Set the 'source' field on the user object.
     * 3. doOnNext: Log.
     * </p>
     */
    @Override
    public Mono<User> getUser(Long id, String source) {
        return userExternalPort.fetchUserById(id)
                .map(user -> {
                    user.setSource(source);
                    return user;
                })
                .doOnNext(u -> log.info("User retrieved and enriched: {}", u));
    }
}
