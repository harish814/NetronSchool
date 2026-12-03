package com.school.backoffice.security;

import com.school.backoffice.model.User;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    // Disabled - JWT service removed for now
    public String generateToken(String username) {
        return "dummy-token";
    }
    
    public boolean validateToken(String token) {
        return true;
    }
    
    public String extractUsername(String token) {
        return "anonymous";
    }
    
    // Added missing method for AuthenticationService
    public boolean isTokenValid(String token, User user) {
        return true;
    }
}
