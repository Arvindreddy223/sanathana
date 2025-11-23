package swadharmasetu.sanathana.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import swadharmasetu.sanathana.dto.*;
import swadharmasetu.sanathana.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    // ---------- LOGIN ----------
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        return ResponseEntity.ok(authService.login(loginRequest));
    }

    // ---------- REGISTER ----------
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody SignupRequest signupRequest) {
        MessageResponse resp = authService.register(signupRequest);
        if (resp.getMessage().startsWith("Error:")) {
            return ResponseEntity.badRequest().body(resp);
        }
        return ResponseEntity.ok(resp);
    }

    // ---------- GOOGLE LOGIN ----------
    @PostMapping("/google-login")
    public ResponseEntity<?> googleLogin(@RequestBody GoogleLoginRequest req) {
        try {
            return ResponseEntity.ok(authService.googleOAuthLogin(req.getIdToken()));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Google login failed: " + e.getMessage()));
        }
    }

    // ---------- COMPLETE PROFILE ----------
    @PostMapping("/complete-profile")
    public ResponseEntity<?> completeProfile(Authentication auth, @RequestBody ProfileRequest req) {
        if (auth == null) {
            return ResponseEntity.status(401).body(new MessageResponse("Unauthorized"));
        }
        return ResponseEntity.ok(authService.completeProfile(auth.getName(), req));
    }

    // ---------- SEND REGISTER OTP ----------
    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@RequestBody SignupRequest req) {
        return ResponseEntity.ok(authService.sendOtp(req));
    }

    // ---------- VERIFY REGISTER OTP ----------
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestParam String otp, @RequestBody SignupRequest req) {
        return ResponseEntity.ok(authService.verifyAndCreate(req, otp));
    }

    // ---------- FORGOT PASSWORD → SEND OTP ----------
    @PostMapping("/forgot-password/send-otp")
    public ResponseEntity<?> forgotSendOtp(@RequestBody ForgotPasswordRequest req) {
        return ResponseEntity.ok(new MessageResponse(authService.sendPasswordResetOtp(req.getEmail())));
    }

    // ---------- FORGOT PASSWORD → VERIFY OTP ----------
    @PostMapping("/forgot-password/verify-otp")
    public ResponseEntity<?> verifyForgotOtp(@RequestBody ForgotPasswordVerifyRequest req) {
        authService.verifyPasswordResetOtp(req.getEmail(), req.getOtp());
        return ResponseEntity.ok(new MessageResponse("OTP verified!"));
    }

    // ---------- RESET PASSWORD ----------
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest req) {
        authService.resetPassword(req.getEmail(), req.getNewPassword());
        return ResponseEntity.ok(new MessageResponse("Password reset successful!"));
    }
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody VerifyOtpRequest req) {
        return ResponseEntity.ok(
                authService.verifyAndCreate(req, req.getOtp())
        );
    }


}
