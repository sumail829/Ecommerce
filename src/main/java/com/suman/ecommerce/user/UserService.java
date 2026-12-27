package com.suman.ecommerce.user;

import java.time.Instant;
import java.time.Duration;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {
    private final UserRepository repository;
    private final TokenService tokens;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final OtpService otpService;

    public UserService(UserRepository repository, TokenService tokens,OtpService otpService) {
        this.repository = repository;
        this.tokens = tokens;
        this.otpService=otpService;
    }

    public UserResponse signup(SignupRequest request) {
    String email = request.email().toLowerCase();
    if (repository.existsByEmail(email)) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
    }
    User user = repository.save(
        new User(request.name(), email, encoder.encode(request.password())));
    otpService.send(user);
    return toResponse(user);
}

public LoginResponse login(LoginRequest request) {
    User user = repository.findByEmail(request.email().toLowerCase())
        .filter(u -> u.getPasswordHash() != null
            && encoder.matches(request.password(), u.getPasswordHash()))
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.UNAUTHORIZED, "Wrong email or password"));
    if (!user.isVerified()) {
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Verify your email first");
    }
    return new LoginResponse(tokens.createToken(user));
}

//google login
public String googleLogin(String email, String name) {
    User user = repository.findByEmail(email.toLowerCase())
        .orElseGet(() -> new User(name, email.toLowerCase(), null));
    if (!user.isVerified()) {
        user.removePassword(); // someone else may have signed up with this email
        user.verify();
    }
    return tokens.createToken(repository.save(user));
}



public void verify(VerifyRequest request) {
    otpService.verify(findUnverified(request.email()), request.otp());
}

public void resend(ResendRequest request) {
    User user = findUnverified(request.email());
    // a new code is valid for 10 minutes, so more than 9 left means it was just sent
    if (user.getOtpExpiresAt() != null
            && user.getOtpExpiresAt().isAfter(Instant.now().plus(Duration.ofMinutes(9)))) {
        throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Wait a minute");
    }
    otpService.send(user);
}

private User findUnverified(String email) {
    return repository.findByEmail(email.toLowerCase())
        .filter(u -> !u.isVerified())
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.BAD_REQUEST, "Nothing to verify for this email"));
}

    public UserResponse view(Long id) {
        return toResponse(findUser(id));
    }

    public UserResponse update(Long id, UpdateRequest request) {
        User user = findUser(id);
        user.changeName(request.name());
        return toResponse(repository.save(user));
    }

    public void delete(Long id) {
        repository.delete(findUser(id));
    }

    private User findUser(Long id) {
        return repository.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail());
    }
}