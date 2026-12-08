package com.campus.grievance.service;

import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailServiceImpl.class);

    private final JavaMailSender mailSender;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${app.mail.from:no-reply@campus.edu}")
    private String mailFrom;

    @Value("${app.mail.sender-name:Campus Grievance Redressal System}")
    private String senderName;

    // In-memory test store for automated testing/local simulation verification
    private final ConcurrentHashMap<String, String> lastSentOtpByEmail = new ConcurrentHashMap<>();

    public EmailServiceImpl(@Autowired(required = false) JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendRegistrationOtp(String toEmail, String fullName, String otp) {
        String recipientName = (fullName != null && !fullName.isBlank()) ? fullName.trim() : "Student";
        String subject = "Verify Your Email - Campus Grievance Redressal System";
        String htmlContent = buildHtmlEmail(
                recipientName,
                "Email Verification Code",
                "Thank you for registering with the Campus Complaint & Grievance Redressal System. Please use the verification code below to complete your registration:",
                otp,
                "5 minutes"
        );

        dispatchEmail(toEmail, subject, htmlContent, otp, "REGISTRATION");
    }

    @Override
    public void sendPasswordResetOtp(String toEmail, String fullName, String otp) {
        String recipientName = (fullName != null && !fullName.isBlank()) ? fullName.trim() : "User";
        String subject = "Password Reset Code - Campus Grievance Redressal System";
        String htmlContent = buildHtmlEmail(
                recipientName,
                "Password Reset Code",
                "A password reset request was initiated for your Campus Complaint & Grievance Redressal System account. Use the verification code below to proceed:",
                otp,
                "5 minutes"
        );

        dispatchEmail(toEmail, subject, htmlContent, otp, "PASSWORD_RESET");
    }

    private void dispatchEmail(String toEmail, String subject, String htmlContent, String otp, String purpose) {
        // Record in test store for verification in tests without logging the sensitive code
        lastSentOtpByEmail.put(toEmail.toLowerCase().trim() + ":" + purpose, otp);

        if (!mailEnabled || mailSender == null) {
            logger.info("Email dispatch simulated (mailEnabled={}) for purpose={} to={}",
                    mailEnabled, purpose, maskEmail(toEmail));
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(new InternetAddress(mailFrom, senderName));
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            logger.info("Successfully delivered {} email to {}", purpose, maskEmail(toEmail));
        } catch (Exception ex) {
            logger.error("Failed to send {} email to {}: {}", purpose, maskEmail(toEmail), ex.getMessage());
            // Do not expose internal SMTP details or crash unnecessarily, but bubble up if strictly needed
            throw new RuntimeException("Unable to send verification email. Please try again later.");
        }
    }

    private String buildHtmlEmail(String name, String headerTitle, String messageBody, String otp, String expiry) {
        return "<!DOCTYPE html>"
                + "<html>"
                + "<head><meta charset='UTF-8'></head>"
                + "<body style='font-family: -apple-system, BlinkMacSystemFont, Segoe UI, Roboto, Helvetica, Arial, sans-serif; background-color: #f3f4f6; margin: 0; padding: 24px; color: #1f2937;'>"
                + "<div style='max-width: 520px; margin: 0 auto; background: #ffffff; border-radius: 8px; border: 1px solid #e5e7eb; overflow: hidden; box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05);'>"
                + "  <div style='background: #2563eb; padding: 24px; text-align: center; color: #ffffff;'>"
                + "    <h2 style='margin: 0; font-size: 20px; font-weight: 700; letter-spacing: -0.02em;'>Campus Complaint & Grievance Portal</h2>"
                + "    <p style='margin: 6px 0 0; font-size: 14px; opacity: 0.9;'>" + headerTitle + "</p>"
                + "  </div>"
                + "  <div style='padding: 28px 24px;'>"
                + "    <p style='font-size: 16px; margin-top: 0;'>Hello <strong>" + escapeHtml(name) + "</strong>,</p>"
                + "    <p style='font-size: 14px; line-height: 1.5; color: #4b5563;'>" + messageBody + "</p>"
                + "    <div style='background: #f8fafc; border: 1px dashed #cbd5e1; border-radius: 6px; padding: 18px; text-align: center; margin: 24px 0;'>"
                + "      <span style='font-size: 32px; font-weight: 800; letter-spacing: 6px; color: #1e293b; font-family: monospace; display: inline-block;'>" + otp + "</span>"
                + "      <div style='font-size: 12px; color: #64748b; margin-top: 8px;'>This code is valid for " + expiry + ". Single use only.</div>"
                + "    </div>"
                + "    <p style='font-size: 13px; color: #6b7280; line-height: 1.5;'>"
                + "      <strong>Security Notice:</strong> Never share this code with anyone. Campus administration will never ask for your verification code or password."
                + "    </p>"
                + "    <p style='font-size: 13px; color: #9ca3af; margin-bottom: 0; border-top: 1px solid #f3f4f6; padding-top: 16px;'>"
                + "      If you did not request this verification code, please ignore this email or contact the campus grievance administrator immediately."
                + "    </p>"
                + "  </div>"
                + "</div>"
                + "</body></html>";
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    public static String maskEmail(String email) {
        if (email == null || !email.contains("@")) return "***";
        int atIndex = email.indexOf("@");
        String prefix = email.substring(0, atIndex);
        String domain = email.substring(atIndex);
        if (prefix.length() <= 2) {
            return prefix.charAt(0) + "***" + domain;
        }
        return prefix.charAt(0) + "***" + prefix.charAt(prefix.length() - 1) + domain;
    }

    // Helper for testing
    public String getLastSentOtp(String email, String purpose) {
        return lastSentOtpByEmail.get(email.toLowerCase().trim() + ":" + purpose);
    }

    public void clearSentOtps() {
        lastSentOtpByEmail.clear();
    }
}
