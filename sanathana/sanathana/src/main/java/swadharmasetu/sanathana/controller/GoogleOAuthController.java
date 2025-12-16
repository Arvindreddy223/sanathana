package swadharmasetu.sanathana.controller;

import com.google.api.client.util.Value;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import swadharmasetu.sanathana.service.AuthService;

import java.io.IOException;

@RestController
@RequestMapping("/api/auth/google")
public class GoogleOAuthController {

    @Value("${google.client-id}")
    private String clientId;

    @Value("${google.client-secret}")
    private String clientSecret;

    @Value("${google.redirect-uri}")
    private String redirectUri;

    @Autowired
    private AuthService authService;

    @GetMapping("/login")
    public void login(HttpServletResponse response) throws IOException {

        String url =
                "https://accounts.google.com/o/oauth2/v2/auth?" +
                        "client_id=" + clientId +
                        "&redirect_uri=" + redirectUri +
                        "&response_type=code&" +
                        "scope=openid%20email%20profile&" +
                        "access_type=offline&" +
                        "prompt=consent%20select_account";

        response.sendRedirect(url);
    }

    @GetMapping("/callback")
    public ResponseEntity<?> callback(@RequestParam("code") String code) throws Exception {
        return ResponseEntity.ok(authService.googleOAuthLogin(code));
    }
}
