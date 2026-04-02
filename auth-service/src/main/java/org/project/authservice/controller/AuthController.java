package org.project.authservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.project.authservice.dto.LoginRequestDTO;
import org.project.authservice.dto.LoginResponseDTO;
import org.project.authservice.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
@RestController
@RequestMapping("/auth")
public class AuthController
{
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary= "generate token on user login")

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO loginRequestDTO)
    {
        Optional<String> tokenOptional = authService.authenticate(loginRequestDTO);
        if(tokenOptional.isEmpty()) {
            System.out.println("nai hua");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
            String token = tokenOptional.get();
            return ResponseEntity.ok(new LoginResponseDTO(token));

    }
    @Operation(summary="validate token")
    @GetMapping("/validate")
    public ResponseEntity<Void> validateToken(
            @RequestHeader("Authorization")String authHeader)
    {

        if(authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return authService.validateToken(authHeader.substring(7))
                ? ResponseEntity.ok().build()
                : ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }



