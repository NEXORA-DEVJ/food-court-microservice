package com.pragma.foodcourt.infrastructure.output.security.adapter;

import com.pragma.foodcourt.domain.spi.IAuthenticatedUserPort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class AuthenticatedUserAdapter implements IAuthenticatedUserPort {

    @Override
    public Long getAuthenticatedUserId() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        return (Long) Objects.requireNonNull(authentication).getPrincipal();
    }
}