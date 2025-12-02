package com.research.service.service;

import com.research.service.dto.JwtResponse;
import com.research.service.dto.LoginRequest;
import com.research.service.model.User;
import com.research.service.repository.UserRepository;
import com.research.service.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    
    public JwtResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = tokenProvider.generateToken(authentication);
        
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        log.info("User {} logged in successfully", request.getUsername());
        return new JwtResponse(jwt, user.getUsername(), user.getRoles());
    }
    
    @Transactional
    public void createDefaultUsers() {
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .email("admin@example.com")
                    .roles(new HashSet<>(Set.of("ROLE_ADMIN", "ROLE_USER")))
                    .enabled(true)
                    .build();
            userRepository.save(admin);
            log.info("Default admin user created");
        }
        
        if (!userRepository.existsByUsername("user")) {
            User user = User.builder()
                    .username("user")
                    .password(passwordEncoder.encode("user123"))
                    .email("user@example.com")
                    .roles(new HashSet<>(Set.of("ROLE_USER")))
                    .enabled(true)
                    .build();
            userRepository.save(user);
            log.info("Default user created");
        }
    }
}

