package org.qalambit.urlshortner.service;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.qalambit.urlshortner.dto.AuthResponse;
import org.qalambit.urlshortner.dto.LoginRequest;
import org.qalambit.urlshortner.dto.RegisterRequest;
import org.qalambit.urlshortner.dto.UserResponse;
import org.qalambit.urlshortner.entity.User;
import org.qalambit.urlshortner.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@RequiredArgsConstructor
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public UserResponse register(@Valid RegisterRequest request) {
        if(request.username().equalsIgnoreCase("me")){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username already used");
        }
        if (userRepository.existsByUsername(request.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already taken");
        }

        User user = new User();
        user.setUsername(request.username());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        User saved = userRepository.save(user);
        return new UserResponse(saved.getId(), saved.getUsername());
    }

    public AuthResponse login(@Valid LoginRequest request) {

    User user = userRepository.findByUsername(request.username())
            .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
            .orElseThrow(()-> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password"));

    return new AuthResponse(jwtService.generateToken(user), toResponse(user));

    }

    public UserResponse whoami(@AuthenticationPrincipal Jwt jwt){
        User user = userRepository.findById(Long.valueOf(jwt.getSubject()))
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login First"));

        return new UserResponse(user.getId(), user.getUsername());

    }


    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getUsername());
    }
}
