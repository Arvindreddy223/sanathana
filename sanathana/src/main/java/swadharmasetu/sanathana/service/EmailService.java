package swadharmasetu.sanathana.service;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {


    private final Logger log = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    // This should be set in application.properties (spring.mail.username)
    @Value("${spring.mail.username:}")
    private String fromAddress;

    /**
     * Send OTP used for account verification (registration).
     */
    public void sendVerificationOtp(String toEmail, String otp) {
        String subject = "Swadharma Setu — Verify your email";
        String html = buildHtmlBody(
                "Email Verification",
                "Thank you for creating an account with <b>Swadharma Setu</b>.",
                otp,
                "This OTP is valid for 5 minutes. If you didn't request this, please ignore this email."
        );
        sendHtmlEmail(toEmail, subject, html);
    }

    /**
     * Send OTP used for password reset (forgot password).
     */
    public void sendPasswordResetOtp(String toEmail, String otp) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(toEmail);
        msg.setSubject("Swadharma Setu — Password Reset OTP");

        msg.setText(
                "Namaste 🙏,\n\n" +
                        "Your OTP for resetting password is:\n\n" +
                        "🔐 OTP: " + otp + "\n\n" +
                        "Valid for 5 minutes.\n\n" +
                        "If you did not request this, please ignore this email.\n\n" +
                        "Swadharma Setu Team"
        );

        mailSender.send(msg);
    }



    /**
     * Optional: notify user the password was changed successfully
     */
    public void sendPasswordChangedConfirmation(String toEmail) {
        String subject = "Swadharma Setu — Password Changed";
        String html = "<p>Namaste,</p>"
                + "<p>Your password at <b>Swadharma Setu</b> was successfully changed. If this wasn't you, contact support immediately.</p>"
                + "<p>Regards,<br/>Swadharma Setu Team</p>";
        sendHtmlEmail(toEmail, subject, html);
    }

    private String buildHtmlBody(String heading, String intro, String otp, String footer) {
        return "<div style=\"font-family: Arial, Helvetica, sans-serif; color: #333;\">"
                + "<h2 style=\"color:#8a3f00;\">" + heading + "</h2>"
                + "<p>" + intro + "</p>"
                + "<div style=\"margin:18px 0; padding:12px; background:#fff7ea; border-radius:8px; display:inline-block;\">"
                + "<div style=\"font-size:20px; color:#d35400; font-weight:700;\">OTP: " + otp + "</div>"
                + "<small style=\"color:#6b4a2b;\">(Valid for 5 minutes)</small>"
                + "</div>"
                + "<p style=\"margin-top:14px; color:#666;\">" + footer + "</p>"
                + "<hr/>"
                + "<p style=\"font-size:12px; color:#999;\">Regards,<br/>Swadharma Setu Team</p>"
                + "</div>";
    }

    private void sendHtmlEmail(String toEmail, String subject, String htmlBody) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            // second parameter = true -> multipart
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            if (fromAddress != null && !fromAddress.isBlank()) {
                helper.setFrom(fromAddress);
            }
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(htmlBody, true); // true = HTML

            log.info("Sending email to {}", toEmail);
            mailSender.send(mimeMessage);
            log.info("Mail sent successfully to {}", toEmail);
        } catch (Exception ex) {
            log.error("Failed to send email to {}: {}", toEmail, ex.getMessage(), ex);
            // Wrap and rethrow so calling service can decide what to do
            throw new MailSendException("Failed to send email to " + toEmail + ": " + ex.getMessage(), ex);
        }
    }
}
