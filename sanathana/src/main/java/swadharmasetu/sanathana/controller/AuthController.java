package swadharmasetu.sanathana.controller;

import swadharmasetu.sanathana.dto.*;
import swadharmasetu.sanathana.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        JwtResponse jwt = authService.login(loginRequest);
        return ResponseEntity.ok(jwt);
    }

    // REGISTER
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody SignupRequest signupRequest) {

        MessageResponse resp = authService.register(signupRequest);

        if (resp.getMessage().startsWith("Error:")) {
            return ResponseEntity.badRequest().body(resp);
        }

        return ResponseEntity.ok(resp);
    }

    // GOOGLE LOGIN
    @PostMapping("/google-login")
    public ResponseEntity<?> googleLogin(@RequestBody GoogleLoginRequest request) {
        try {
            return ResponseEntity.ok(authService.googleOAuthLogin(request.getIdToken()));
        } catch (Exception e) {
            return ResponseEntity.status(400).body("Google login failed: " + e.getMessage());
        }
    }

}
