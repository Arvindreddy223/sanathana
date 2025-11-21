package swadharmasetu.sanathana.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeTokenRequest;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleTokenResponse;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import swadharmasetu.sanathana.dto.*;
import swadharmasetu.sanathana.entity.User;
import swadharmasetu.sanathana.repository.UserRepository;
import swadharmasetu.sanathana.security.ERole;
import swadharmasetu.sanathana.security.JwtUtils;
import swadharmasetu.sanathana.security.UserDetailsImpl;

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

    @Value("${google.client-id}")
    private String clientId;

    @Value("${google.client-secret}")
    private String clientSecret;

    @Value("${google.redirect-uri}")
    private String redirectUri;


    // ===================== GOOGLE LOGIN =====================
    public JwtResponse googleLogin(String token) throws Exception {

        GoogleIdToken.Payload payload = googleAuthService.verify(token);

        String email = payload.getEmail();
        String name = (String) payload.get("name");

        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            user = new User();
            user.setUsername(email);
            user.setEmail(email);
            user.setPassword(encoder.encode("google-" + UUID.randomUUID()));
            user.setRole(ERole.ROLE_USER);

            userRepository.save(user);
        }

        String jwt = jwtUtils.generateTokenFromUsername(email);

        return new JwtResponse(
                jwt,
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole().name()
        );
    }

    // ===================== NORMAL LOGIN =====================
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
                userDetails.getAuthorities().iterator().next().getAuthority()
        );
    }

    // ===================== REGISTER =====================
    public MessageResponse register(SignupRequest req) {

        if (userRepository.existsByUsername(req.getUsername())) {
            return new MessageResponse("Error: Username already taken!");
        }

        if (userRepository.existsByEmail(req.getEmail())) {
            return new MessageResponse("Error: Email already in use!");
        }

        User user = new User(
                req.getUsername(),
                req.getEmail(),
                encoder.encode(req.getPassword()),
                ERole.ROLE_USER
        );

        userRepository.save(user);

        return new MessageResponse("User registered successfully!");
    }

    public JwtResponse googleOAuthLogin(String idTokenString) throws Exception {

        GoogleIdToken.Payload payload = googleAuthService.verify(idTokenString);

        String email = payload.getEmail();
        String name = (String) payload.get("name");

        // user creation if not exists
        User user = userRepository.findByEmail(email).orElse(null);

        if(user == null){
            user = new User();
            user.setEmail(email);
            user.setUsername(email);
            user.setName(name);
            user.setRole(ERole.ROLE_USER);
            userRepository.save(user);
        }

        String jwt = jwtUtils.generateTokenFromUsername(user.getUsername());

        return new JwtResponse(jwt, user.getId(), user.getUsername(), user.getEmail(), user.getRole().name());
    }


}
