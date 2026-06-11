package com.ringivo.security;

import com.ringivo.entity.Role;
import com.ringivo.entity.UserAccount;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public record UserPrincipal(
        UUID id,
        UUID clinicId,
        String name,
        String email,
        String password,
        Role role,
        boolean active
) implements UserDetails {

    public static UserPrincipal from(UserAccount account) {
        return new UserPrincipal(
                account.getId(),
                account.getClinic() == null ? null : account.getClinic().getId(),
                account.getName(),
                account.getEmail(),
                account.getPasswordHash(),
                account.getRole(),
                account.isActive()
        );
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }
}
