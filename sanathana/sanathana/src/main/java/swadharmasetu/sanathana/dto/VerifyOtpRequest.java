package swadharmasetu.sanathana.dto;

import lombok.Data;

@Data
public class VerifyOtpRequest {
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    private Integer age;
    private String profession;
    private String otp;
}
