package com.itpc.server.controllers;

import com.itpc.server.payload.request.LoginRequest;
import com.itpc.server.payload.request.PasswordRecoveryRequest;
import com.itpc.server.payload.request.ResetPasswordRequest;
import com.itpc.server.payload.response.JwtResponse;
import com.itpc.server.payload.response.ApiResponse;
import com.itpc.server.security.JwtTokenProvider;
import com.itpc.server.services.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            JwtResponse response = authService.authenticateUser(loginRequest);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/recovery")
    public ResponseEntity<?> recoverPassword(@Valid @RequestBody PasswordRecoveryRequest request) {
        try {
            authService.initiatePasswordRecovery(request.getEmail());
            return ResponseEntity.ok(new ApiResponse(true, "Recovery email sent successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        try {
            authService.resetPassword(request.getToken(), request.getNewPassword());
            return ResponseEntity.ok(new ApiResponse(true, "Password reset successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
}