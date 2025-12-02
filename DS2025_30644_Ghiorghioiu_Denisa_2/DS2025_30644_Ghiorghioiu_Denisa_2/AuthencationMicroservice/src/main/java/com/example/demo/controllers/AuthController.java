package com.example.demo.controllers;

import com.example.demo.configs.LoginResponse;
import com.example.demo.dtos.LoginDTO;
import com.example.demo.dtos.RegisterDTO;
import com.example.demo.entities.Role;
import com.example.demo.entities.UserCredentials;
import com.example.demo.services.AuthService;
import com.example.demo.services.JwtService;
import io.jsonwebtoken.ExpiredJwtException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
@RestController
@RequestMapping("/auth")
@Tag(name = "Autentificare & Administrare", description = "Endpoint-uri pentru Login, Înregistrare și Funcționalități Admin.")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;


    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    @Operation(summary = "Autentificare utilizator", description = "Generează un JWT (JSON Web Token) după validarea credențialelor.")
    public ResponseEntity<LoginResponse> authenticate(@RequestBody LoginDTO loginUserDto) {
        UserCredentials authenticatedUser = authService.authenticate(loginUserDto);

        String jwtToken = jwtService.generateToken(authenticatedUser);
        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setToken(jwtToken);
        loginResponse.setExpiresIn(jwtService.getExpirationTime());

        return ResponseEntity.ok(loginResponse);
    }

    @PostMapping("/register")
    @Operation(summary = "Înregistrare utilizator standard", description = "Creează un nou cont de utilizator cu rol implicit.")
    public ResponseEntity<UserCredentials> register(@RequestBody RegisterDTO registerUserDto) {
        UserCredentials registeredUser = authService.register(registerUserDto);
        return ResponseEntity.ok(registeredUser);
    }


    @GetMapping("/admin-only")
    //@PreAuthorize("hasRole('ADMIN')")
    @ResponseBody
    public String adminEndpoint() {
        return "Salut, admin!";
    }



    @PostMapping("/admin/register")
    @Operation(summary = "Înregistrare cu rol specific", description = "Permite unui administrator să înregistreze un utilizator cu un Rol specific (ADMIN sau USER).")
    public ResponseEntity<?> registerAdmin(@RequestBody RegisterDTO registerUserDto,
                                                         @RequestParam Role role,
                                                         @RequestHeader(value = "X-User-Role", required = false) String userRole,
                                                         @RequestHeader(value = "X-User-ID", required = false) String userId,
                                                         @RequestHeader(value = "Authorization", required = false) String authHeader,
                                                         jakarta.servlet.http.HttpServletRequest request) {
        System.out.println("ACCES PERMIS");
        System.out.println("   X-User-Role header: " + userRole);
        System.out.println("   X-User-ID header: " + userId);
        
        if (userRole == null && authHeader != null && authHeader.startsWith("Bearer ")) {
            System.out.println("   Traefik headers lipsesc - validez tokenul direct");
            try {
                final String jwt = authHeader.substring(7);
                final String extractedUserId = jwtService.extractUsername(jwt);
                final String extractedRole = jwtService.extractClaim(jwt, claims -> claims.get("role", String.class));
                
                if (jwtService.isTokenValid(jwt)) {
                    userRole = extractedRole;
                    userId = extractedUserId;
                    System.out.println("Token validat direct: userId=" + userId + ", role=" + userRole);
                }
            } catch (Exception e) {
                System.err.println("Eroare la validarea tokenului: " + e.getMessage());
            }
        }
        
        if (userRole == null || !userRole.equals("ADMIN")) {
            System.err.println("EROARE: Acces interzis - nu estiADMIN");
            return ResponseEntity.status(403).body("Acces interzis - necesită rol ADMIN");
        }
        
        if (role == null) {
            return ResponseEntity.badRequest().build();
        }

        UserCredentials registeredUser = authService.registerByAdmin(registerUserDto, role);
        return ResponseEntity.ok(registeredUser);    }

    @DeleteMapping("/internal/user/{userId}")
    @Operation(summary = "Șterge UserCredentials (Internal)", 
            description = "Endpoint intern pentru ștergerea credențialelor utilizatorului când se șterge din UserMicroservice.")
    public ResponseEntity<Void> deleteUserCredentials(@PathVariable String userId) {
        System.out.println("🗑Ștergere UserCredentials pentru userId: " + userId);
        authService.deleteUserCredentials(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/validate-token")
    @Operation(summary = "Validare Token (Internal Traefik)",
            description = "Verifică validitatea JWT-ului și returnează headere de autorizare către Traefik. NU este un endpoint public.")
    public ResponseEntity<Void> validateToken(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        System.out.println("/validate-token apelat de Traefik");
        System.out.println("   Authorization header: " + (authHeader != null ? authHeader.substring(0, Math.min(30, authHeader.length())) + "..." : "null"));
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.err.println("EROARE: Token lipsă sau format incorect.");
            return ResponseEntity.status(401).build(); // Unauthorized
        }

        final String jwt = authHeader.substring(7);

        try {
            final String userId = jwtService.extractUsername(jwt);

            final String userRole = jwtService.extractClaim(jwt, claims -> claims.get("role", String.class));

            if (jwtService.isTokenValid(jwt)) {

                System.out.println("Token valid - returnez headere: X-User-ID=" + userId + ", X-User-Role=" + userRole);
                return ResponseEntity.ok()
                        .header("X-User-ID", userId)
                        .header("X-User-Role", userRole)
                        .build();
            } else {
                System.err.println("EROARE: Token invalid (validare esuata).");
                return ResponseEntity.status(401).build(); // Invalid token
            }
        } catch (ExpiredJwtException e) {
            System.err.println("EROARE: Token expirat.");
            return ResponseEntity.status(401).build(); // Token expirat
        } catch (Exception e) {
            System.err.println("EROARE: Eroare la parsarea tokenului: " + e.getMessage());
            return ResponseEntity.status(401).build(); // Eroare la parsare (invalid signature, etc.)
        }
    }
}
