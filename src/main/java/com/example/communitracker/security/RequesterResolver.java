package com.example.communitracker.security;

import com.example.communitracker.core.Requester;
import org.springframework.security.core.Authentication;

/** Traduz o Authentication do Spring Security para o {@link Requester} neutro do núcleo. */
public final class RequesterResolver {

    private RequesterResolver() {}

    public static Requester from(Authentication authentication) {
        boolean privileged = authentication.getAuthorities().stream()
            .map(a -> a.getAuthority())
            .anyMatch(a -> a.equals("ROLE_MANAGER") || a.equals("ROLE_ADMIN"));
        return new Requester(authentication.getName(), privileged);
    }
}
