package com.suman.ecommerce.user;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse signup(@Valid @RequestBody SignupRequest request) {
        return service.signup(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return service.login(request);
    }

    @PostMapping("/verify")
    public void verify(@Valid @RequestBody VerifyRequest request) {
        service.verify(request);
    }

    @PostMapping("/resend-otp")
    public void resend(@Valid @RequestBody ResendRequest request) {
        service.resend(request);
    }

    @GetMapping("/me")
    public UserResponse view(@AuthenticationPrincipal Jwt jwt) {
        return service.view(Long.valueOf(jwt.getSubject()));
    }

    @PutMapping("/me")
    public UserResponse update(@AuthenticationPrincipal Jwt jwt,
                               @Valid @RequestBody UpdateRequest request) {
        return service.update(Long.valueOf(jwt.getSubject()), request);
    }

    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt) {
        service.delete(Long.valueOf(jwt.getSubject()));
    }
}