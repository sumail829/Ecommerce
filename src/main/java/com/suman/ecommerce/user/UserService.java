package com.suman.ecommerce.user;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {
    private final UserRepository repository;
    private final TokenService tokens;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserService(UserRepository repository, TokenService tokens) {
        this.repository = repository;
        this.tokens = tokens;
    }

    public UserResponse signup(SignupRequest request) {
        String email = request.email().toLowerCase();
        if (repository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        User user = repository.save(
            new User(request.name(), email, encoder.encode(request.password())));
        return toResponse(user);
    }

    public LoginResponse login(LoginRequest request) {
        User user = repository.findByEmail(request.email().toLowerCase())
            .filter(u -> encoder.matches(request.password(), u.getPasswordHash()))
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Wrong email or password"));
        return new LoginResponse(tokens.createToken(user));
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