package com.suman.ecommerce.user;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

    private final UserRepository repository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserService(UserRepository repository) {
        this.repository = repository; // Spring passes this in for you
    }

    public UserResponse signup(SignupRequest request) {
        String email = request.email().toLowerCase();

        if (repository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }

        User user = repository.save(
                new User(request.name(), email, encoder.encode(request.password())));

        return new UserResponse(user.getId(), user.getName(), user.getEmail());
    }
    
    public UserResponse login(LoginRequest request) {
    User user = repository.findByEmail(request.email().toLowerCase())
        .filter(u -> encoder.matches(request.password(), u.getPasswordHash()))
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.UNAUTHORIZED, "Wrong email or password"));

    return new UserResponse(user.getId(), user.getName(), user.getEmail());
}
}