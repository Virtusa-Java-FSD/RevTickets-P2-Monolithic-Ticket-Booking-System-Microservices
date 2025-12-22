package com.revtickets.auth.service;

import com.revtickets.auth.dto.AuthRequest;
import com.revtickets.auth.dto.AuthResponse;
import com.revtickets.auth.dto.UserDto;
import com.revtickets.auth.model.User;
import com.revtickets.auth.repository.UserRepository;
import com.revtickets.auth.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class UserService implements UserDetailsService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Value("${google.oauth.client-id:}")
    private String googleClientId;
    
    @Autowired
    private EmailService emailService;

    private static final java.util.Map<String, String> resetTokens = new java.util.concurrent.ConcurrentHashMap<>();

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
        
        List<GrantedAuthority> authorities = new ArrayList<>();
        if (user.getRole() != null) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
        } else {
            authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        }
        
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword() != null ? user.getPassword() : "",
                authorities
        );
    }
    
    public AuthResponse register(AuthRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }
        
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        if (request.getEmail().toLowerCase().contains("admin")) {
            user.setRole(User.UserRole.ADMIN);
        }
        userRepository.save(user);
        
        String token = jwtUtil.generateToken(request.getEmail());
        UserDto userDto = new UserDto(user.getId(), user.getName(), user.getEmail(), 
                                      user.getRole() != null ? user.getRole().name() : "USER");
        
        return new AuthResponse(token, userDto);
    }
    
    public AuthResponse login(AuthRequest request) {
        Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
        if (userOpt.isEmpty() || !passwordEncoder.matches(request.getPassword(), userOpt.get().getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }
        
        User user = userOpt.get();
        String token = jwtUtil.generateToken(request.getEmail());
        UserDto userDto = new UserDto(user.getId(), user.getName(), user.getEmail(),
                                      user.getRole() != null ? user.getRole().name() : "USER");
        
        return new AuthResponse(token, userDto);
    }
    
    public AuthResponse googleSignIn(String token) {
        try {
            String email = null;
            String name = "Google User";
            
            if (token.split("\\.").length == 3) {
                try {
                    String[] parts = token.split("\\.");
                    String payloadJson = new String(java.util.Base64.getUrlDecoder().decode(parts[1]));
                    com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                    com.fasterxml.jackson.databind.JsonNode node = mapper.readTree(payloadJson);
                    if (node.has("email")) {
                        email = node.get("email").asText();
                        if (node.has("name")) name = node.get("name").asText();
                    }
                } catch (Exception e) {
                }
            }
            
            if (email == null) {
                try {
                    org.springframework.web.client.RestTemplate restTemplate = new org.springframework.web.client.RestTemplate();
                    String userInfoUrl = "https://www.googleapis.com/oauth2/v3/userinfo";
                    org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
                    headers.setBearerAuth(token);
                    org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>("", headers);
                    
                    org.springframework.http.ResponseEntity<String> response = restTemplate.exchange(
                        userInfoUrl, org.springframework.http.HttpMethod.GET, entity, String.class);
                        
                    if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                        com.fasterxml.jackson.databind.JsonNode node = mapper.readTree(response.getBody());
                        if (node.has("email")) {
                            email = node.get("email").asText();
                            if (node.has("name")) name = node.get("name").asText();
                        }
                    }
                } catch (Exception e) {
                   throw new RuntimeException("Failed to validate token with Google: " + e.getMessage());
                }
            }
            
            if (email == null) {
                throw new RuntimeException("Could not extract email from token");
            }
            
            Optional<User> userOpt = userRepository.findByEmail(email);
            User user;
            if (userOpt.isPresent()) {
                user = userOpt.get();
            } else {
                user = new User();
                user.setEmail(email);
                user.setName(name);
                user.setRole(User.UserRole.USER);
                user.setPassword(passwordEncoder.encode("GOOGLE_AUTH_USER_" + java.util.UUID.randomUUID().toString()));
                userRepository.save(user);
            }
            
            String jwt = jwtUtil.generateToken(email);
            UserDto userDto = new UserDto(user.getId(), user.getName(), user.getEmail(), 
                                          user.getRole() != null ? user.getRole().name() : "USER");
            
            return new AuthResponse(jwt, userDto);
            
        } catch (Exception e) {
            throw new RuntimeException("Google Sign-In processing failed: " + e.getMessage());
        }
    }

    public void forgotPassword(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        String token = java.util.UUID.randomUUID().toString();
        resetTokens.put(token, email);

        String resetLink = "http://localhost:5173/reset-password?token=" + token;
        
        emailService.sendEmail(email, "RevTickets - Password Reset", 
                "Click the link to reset your password: " + resetLink + "\n\n(Note: If the reset page is not implemented in frontend, you can use the token manually via API)");
    }

    public void resetPassword(String token, String newPassword) {
        String email = resetTokens.get(token);
        if (email == null) {
            throw new RuntimeException("Invalid or expired reset token");
        }
        
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
                
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        resetTokens.remove(token);
    }
    
    public boolean validateResetToken(String token) {
        return resetTokens.containsKey(token);
    }
}
