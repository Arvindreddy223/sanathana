package swadharmasetu.sanathana.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ForgotPasswordVerifyRequest {
    private String email;
    private String otp;
}
