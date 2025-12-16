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
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final Logger log = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String fromAddress;

    // =====================================================
    //  SEND EMAIL VERIFICATION OTP  (ASYNC)
    // =====================================================
    @Async("emailExecutor")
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

    // =====================================================
    //  SEND PASSWORD RESET OTP  (ASYNC)
    // =====================================================
    @Async("emailExecutor")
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

    // =====================================================
    //  INTERNAL METHOD TO SEND HTML EMAIL  (ASYNC)
    // =====================================================
    @Async("emailExecutor")
    protected void sendHtmlEmail(String toEmail, String subject, String htmlBody) {

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            if (fromAddress != null && !fromAddress.isBlank()) {
                helper.setFrom(fromAddress);
            }

            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(htmlBody, true); // HTML enabled

            log.info("Sending email to {}", toEmail);
            mailSender.send(mimeMessage);
            log.info("Mail sent successfully to {}", toEmail);

        } catch (Exception ex) {
            log.error("Failed to send email to {}: {}", toEmail, ex.getMessage(), ex);
            throw new MailSendException(
                    "Failed to send email to " + toEmail + ": " + ex.getMessage(), ex
            );
        }
    }

    // =====================================================
    //  BUILD HTML TEMPLATE  (NO ASYNC!)
    // =====================================================
    private String buildHtmlBody(String heading, String intro, String otp, String footer) {

        return "<div style=\"font-family: Arial, Helvetica, sans-serif; color: #333;\">"
                + "<h2 style=\"color:#8a3f00;\">" + heading + "</h2>"
                + "<p>" + intro + "</p>"

                + "<div style=\"margin:18px 0; padding:12px; "
                + "background:#fff7ea; border-radius:8px; display:inline-block;\">"
                + "<div style=\"font-size:20px; color:#d35400; font-weight:700;\">OTP: "
                + otp + "</div>"
                + "<small style=\"color:#6b4a2b;\">(Valid for 5 minutes)</small>"
                + "</div>"

                + "<p style=\"margin-top:14px; color:#666;\">" + footer + "</p>"
                + "<hr/>"
                + "<p style=\"font-size:12px; color:#999;\">Regards,<br/>Swadharma Setu Team</p>"
                + "</div>";
    }
}
