package com.campus.grievance.controller;

import com.campus.grievance.dto.*;
import com.campus.grievance.entity.User;
import com.campus.grievance.security.CustomUserDetails;
import com.campus.grievance.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<OtpResponseDto>> register(@Valid @RequestBody RegisterRequest request,
                                                               HttpServletRequest servletRequest) {
        String clientIp = getClientIp(servletRequest);
        OtpResponseDto response = authService.register(request, clientIp);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Registration initiated. Verification OTP sent to your email.", response));
    }

    @PostMapping("/verify-registration-otp")
    public ResponseEntity<ApiResponse<Void>> verifyRegistrationOtp(@Valid @RequestBody VerifyOtpRequest request) {
        authService.verifyRegistrationOtp(request);
        return ResponseEntity.ok(ApiResponse.success("Email verified successfully. You can now log in.", null));
    }

    @PostMapping("/resend-registration-otp")
    public ResponseEntity<ApiResponse<OtpResponseDto>> resendRegistrationOtp(@Valid @RequestBody ResendOtpRequest request,
                                                                            HttpServletRequest servletRequest) {
        String clientIp = getClientIp(servletRequest);
        OtpResponseDto response = authService.resendRegistrationOtp(request, clientIp);
        return ResponseEntity.ok(ApiResponse.success("Verification code has been resent to your email.", response));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<OtpResponseDto>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request,
                                                                     HttpServletRequest servletRequest) {
        String clientIp = getClientIp(servletRequest);
        OtpResponseDto response = authService.forgotPassword(request, clientIp);
        return ResponseEntity.ok(ApiResponse.success(response.getMessage(), response));
    }

    @PostMapping("/verify-reset-otp")
    public ResponseEntity<ApiResponse<ResetTokenResponseDto>> verifyResetOtp(@Valid @RequestBody VerifyOtpRequest request) {
        ResetTokenResponseDto response = authService.verifyResetOtp(request);
        return ResponseEntity.ok(ApiResponse.success("Verification code verified successfully.", response));
    }

    @PostMapping("/resend-reset-otp")
    public ResponseEntity<ApiResponse<OtpResponseDto>> resendResetOtp(@Valid @RequestBody ResendOtpRequest request,
                                                                      HttpServletRequest servletRequest) {
        String clientIp = getClientIp(servletRequest);
        OtpResponseDto response = authService.resendResetOtp(request, clientIp);
        return ResponseEntity.ok(ApiResponse.success(response.getMessage(), response));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok(ApiResponse.success("Password has been reset successfully. Please log in with your new password.", null));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDto>> getCurrentUser(@AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("Unauthenticated"));
        }
        User user = userDetails.getUser();
        return ResponseEntity.ok(ApiResponse.success("User profile fetched successfully", authService.mapToUserDto(user)));
    }

    private String getClientIp(HttpServletRequest request) {
        if (request == null) return null;
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
