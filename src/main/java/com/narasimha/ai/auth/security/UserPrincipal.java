package com.narasimha.ai.auth.security;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class UserPrincipal {
    private final UUID id;
    private final String email;
    private final UUID organizationId;
    private final Set<String> roles;
    private final String subscription;
    private final Collection<? extends GrantedAuthority> authorities;
}
