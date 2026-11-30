package com.rentease.security;

import com.rentease.entity.User;
import com.rentease.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("No account found for email: " + email));

        // .disabled() is intentionally set: this does two things across the codebase -
        // (1) DaoAuthenticationProvider rejects login for a disabled account (handled by
        //     GlobalExceptionHandler's DisabledException mapping -> clean 401), and
        // (2) JwtAuthenticationFilter checks userDetails.isEnabled() on every request, so an
        //     already-issued token for a since-disabled user stops working immediately
        //     rather than remaining valid until it expires.
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .disabled(!user.isEnabled())
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())))
                .build();
    }
}
