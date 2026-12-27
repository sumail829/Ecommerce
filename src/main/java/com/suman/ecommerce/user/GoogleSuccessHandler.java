package com.suman.ecommerce.user;

import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Component
public class GoogleSuccessHandler implements AuthenticationSuccessHandler {
    private final UserService service;

    public GoogleSuccessHandler(UserService service) {
        this.service = service;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
            HttpServletResponse response, Authentication authentication) throws IOException {
        OidcUser google = (OidcUser) authentication.getPrincipal();
        if (!Boolean.TRUE.equals(google.getEmailVerified())) {
            response.sendError(401, "Google email not verified");
            return;
        }
        String name = google.getFullName() != null ? google.getFullName() : google.getEmail();
        String token = service.googleLogin(google.getEmail(), name);
        response.setContentType("application/json");
        response.getWriter().write("{\"token\":\"" + token + "\"}");
    }
}