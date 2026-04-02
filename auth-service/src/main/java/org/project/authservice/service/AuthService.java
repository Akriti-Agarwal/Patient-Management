package org.project.authservice.service;

import io.jsonwebtoken.JwtException;
import org.project.authservice.dto.LoginRequestDTO;
import org.project.authservice.model.User;
import org.project.authservice.util.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SignatureException;
import java.util.Optional;

@Service
public class AuthService
{
    private final UserService userService;
    private PasswordEncoder passwordEncoder ;
    private JwtUtil jwtUtil;
    public AuthService(UserService userService, PasswordEncoder passwordEncoder, JwtUtil jwtUtil)
    {

        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }
    public Optional<String> authenticate(LoginRequestDTO loginRequestDTO) {
        System.out.println("Attempting login for: " + loginRequestDTO.getEmail());

        return userService.findByEmail(loginRequestDTO.getEmail())
                .map(user -> {
                    System.out.println("User found in DB: " + user.getEmail());
                    boolean isMatch = passwordEncoder.matches(loginRequestDTO.getPassword(), user.getPassword());
                    System.out.println("Password match status: " + isMatch);

                    if (isMatch) {
                        return jwtUtil.generateToken(user.getEmail(), user.getRole());
                    }
                    return null;
                });

    }
    public boolean validateToken(String token)
    {
        try {
            jwtUtil.validateToken(token);
            return true;
        }
        catch(JwtException | SignatureException jwtException)
        {
            return false;
        }

    }
    }

