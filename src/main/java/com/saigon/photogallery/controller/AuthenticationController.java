package com.saigon.photogallery.controller;

import com.saigon.photogallery.dto.response.JwtResponse;
import com.saigon.photogallery.dto.request.LoginRequest;
import com.saigon.photogallery.repository.UserRepository;
import com.saigon.photogallery.utils.JwtHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtHelper jwtHelper;

    @PostMapping("/sign-in")
    public ResponseEntity<JwtResponse> signIn(@RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        var user = userRepository.findByEmail(request.getEmail()).orElseThrow();
        String role = user.getRole().getName().name();
        String token = jwtHelper.generateToken(user.getEmail(), role);
        return ResponseEntity.ok(new JwtResponse(token, "Bearer", user.getEmail(), role));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return ResponseEntity.ok(auth != null ? auth.getPrincipal() : null);
    }
}