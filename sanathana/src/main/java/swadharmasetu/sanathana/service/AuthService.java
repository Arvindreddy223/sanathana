package swadharmasetu.sanathana.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import swadharmasetu.sanathana.dto.*;
import swadharmasetu.sanathana.entity.OtpVerification;
import swadharmasetu.sanathana.entity.User;
import swadharmasetu.sanathana.repository.OtpVerificationRepository;
import swadharmasetu.sanathana.repository.UserRepository;
import swadharmasetu.sanathana.security.ERole;
import swadharmasetu.sanathana.security.JwtUtils;
import swadharmasetu.sanathana.security.UserDetailsImpl;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private GoogleAuthService googleAuthService;

    @Autowired
    private OtpVerificationRepository otpRepo;

    @Autowired
    private EmailService emailService;

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    // ---------- LOGIN ----------
    public JwtResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        String jwt = jwtUtils.generateJwtToken(authentication);

        return new JwtResponse(
                jwt,
                userDetails.getId(),
                userDetails.getUsername(),
                userDetails.getEmail(),
                userDetails.getAuthorities().iterator().next().getAuthority(),
                true
        );
    }

    // ---------- REGISTER ----------
    public MessageResponse register(SignupRequest req) {

        if (userRepository.existsByEmail(req.getEmail())) {
            return new MessageResponse("Error: Email already in use!");
        }

        User user = new User();
        user.setUsername(req.getEmail());
        user.setEmail(req.getEmail());
        user.setPassword(encoder.encode(req.getPassword()));
        user.setRole(ERole.ROLE_USER);

        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        user.setAge(req.getAge());
        user.setProfession(req.getProfession());
        user.setLocation(req.getLocation()); // <--- new

        userRepository.save(user);

        return new MessageResponse("User registered successfully!");
    }


    // ---------- GOOGLE LOGIN ----------
    public JwtResponse googleOAuthLogin(String idTokenString) throws Exception {

        GoogleIdToken.Payload payload = googleAuthService.verify(idTokenString);

        String email = payload.getEmail();
        String name = (String) payload.get("name");

        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            user = new User();
            user.setEmail(email);
            user.setUsername(email);
            user.setName(name);
            user.setPassword(encoder.encode("google-" + UUID.randomUUID()));
            user.setRole(ERole.ROLE_USER);
            userRepository.save(user);
        }

        String jwt = jwtUtils.generateTokenFromUsername(user.getUsername());

        return new JwtResponse(
                jwt,
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole().name(),
                user.getName(),
                true
        );
    }

    // ---------- COMPLETE PROFILE ----------
    public JwtResponse completeProfile(String username, ProfileRequest req) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String fullName = (req.getFirstName() == null ? "" : req.getFirstName()) +
                " " +
                (req.getLastName() == null ? "" : req.getLastName());

        user.setName(fullName.trim());
        userRepository.save(user);

        String jwt = jwtUtils.generateTokenFromUsername(user.getUsername());

        return new JwtResponse(
                jwt, user.getId(), user.getUsername(),
                user.getEmail(), user.getRole().name(),
                user.getName(), true
        );
    }

    // ---------- REGISTER OTP SEND ----------
    @Transactional
    public MessageResponse sendOtp(SignupRequest req) {

        if (userRepository.existsByEmail(req.getEmail())) {
            return new MessageResponse("Error: Email already in use!");
        }

        String otp = generateOtp();

        otpRepo.deleteByEmail(req.getEmail());

        OtpVerification entity = new OtpVerification();
        entity.setEmail(req.getEmail());
        entity.setOtp(otp);
        entity.setExpiryTime(System.currentTimeMillis() + 5 * 60 * 1000);


        otpRepo.save(entity);

        emailService.sendVerificationOtp(req.getEmail(), otp);

        return new MessageResponse("OTP sent to email!");
    }

    // ---------- REGISTER OTP VERIFY ----------
    public MessageResponse verifyAndCreate(SignupRequest req, String otpInput) {

        OtpVerification otp = otpRepo.findByEmail(req.getEmail())
                .orElse(null);

        if (otp == null) return new MessageResponse("Error: OTP not found!");
        if (!otp.getOtp().equals(otpInput))
            return new MessageResponse("Error: Invalid OTP!");

        User user = new User();
        user.setUsername(req.getEmail());
        user.setEmail(req.getEmail());
        user.setPassword(encoder.encode(req.getPassword()));
        user.setRole(ERole.ROLE_USER);

        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        user.setAge(req.getAge());
        user.setProfession(req.getProfession());
        user.setLocation(req.getLocation()); // <--- new

        userRepository.save(user);

        otpRepo.deleteByEmail(req.getEmail());

        return new MessageResponse("Account created successfully!");
    }

    // ---------- FORGOT PASSWORD → SEND OTP ----------
    @Transactional
    public String sendPasswordResetOtp(String email) {

        Optional<User> user = userRepository.findByEmail(email);
        if (user.isEmpty()) {
            throw new RuntimeException("No account found with this email");
        }

        String otp = generateOtp();

        otpRepo.deleteByEmail(email);

        OtpVerification entity = new OtpVerification();
        entity.setEmail(email);
        entity.setOtp(otp);
        entity.setExpiryTime(System.currentTimeMillis() + (5 * 60 * 1000));  // 5 mins

        otpRepo.save(entity);

        emailService.sendPasswordResetOtp(email, otp);

        return "OTP sent to email";
    }

    // ---------- VERIFY PASSWORD RESET OTP ----------
    public void verifyPasswordResetOtp(String email, String otpInput) {

        OtpVerification entity = otpRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("OTP not found!"));

        if (entity.getExpiryTime() < System.currentTimeMillis()) {
            throw new RuntimeException("OTP expired!");
        }

        if (!entity.getOtp().equals(otpInput)) {
            throw new RuntimeException("Invalid OTP!");
        }
    }


    // ---------- RESET PASSWORD ----------
    @Transactional
    public void resetPassword(String email, String newPassword) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPassword(encoder.encode(newPassword));
        userRepository.save(user);

        otpRepo.deleteByEmail(email);
    }

    // ---------- OTP GENERATOR ----------
    private String generateOtp() {
        return String.valueOf((int) (Math.random() * 900000) + 100000);
    }

    public String resendOtp(String email) {

        // Check if OTP already generated (register or forgot)
        Optional<OtpVerification> existingOtp = otpRepo.findByEmail(email);

        // If user exists → forgot password scenario
        Optional<User> user = userRepository.findByEmail(email);

        if (user.isEmpty() && existingOtp.isEmpty()) {
            throw new RuntimeException("Email not found");
        }

        // Generate new OTP
        String otp = generateOtp();

        // Delete previous OTP
        otpRepo.deleteByEmail(email);

        // Save new OTP
        OtpVerification entity = new OtpVerification();
        entity.setEmail(email);
        entity.setOtp(otp);
        entity.setExpiryTime(System.currentTimeMillis() + 5 * 60 * 1000);

        otpRepo.save(entity);

        // If user exists → forgot password email template
        if (user.isPresent()) {
            emailService.sendPasswordResetOtp(email, otp);
        } else {
            // User does NOT exist → register/verification OTP
            emailService.sendVerificationOtp(email, otp);
        }

        return "OTP resent successfully";
    }


}
