package com.campus.grievance.service;

public interface EmailService {

    void sendRegistrationOtp(String toEmail, String fullName, String otp);

    void sendPasswordResetOtp(String toEmail, String fullName, String otp);
}
