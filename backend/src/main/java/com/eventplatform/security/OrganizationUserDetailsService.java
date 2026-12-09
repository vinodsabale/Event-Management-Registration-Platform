package com.eventplatform.security;

import com.eventplatform.organization.Organization;
import com.eventplatform.organization.OrganizationRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import java.util.Locale;

@Service
public class OrganizationUserDetailsService implements UserDetailsService {
    private final OrganizationRepository repository;

    public OrganizationUserDetailsService(OrganizationRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Organization organization = repository.findByEmailIgnoreCase(email.trim().toLowerCase(Locale.ROOT))
            .orElseThrow(() -> new UsernameNotFoundException("Organization not found"));
        return User.withUsername(organization.getEmail())
            .password(organization.getPasswordHash())
            .authorities("ROLE_" + organization.getRole().name())
            .disabled(!organization.isActive() || !organization.isEmailVerified())
            .build();
    }
}
