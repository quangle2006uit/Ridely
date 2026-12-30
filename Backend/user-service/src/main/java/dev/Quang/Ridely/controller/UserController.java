package dev.Quang.Ridely.controller;

import dev.Quang.Ridely.dto.request.LoginRequest;
import dev.Quang.Ridely.dto.request.RegisterRequest;
import dev.Quang.Ridely.dto.response.ApiResponse;
import dev.Quang.Ridely.dto.response.UserResponse;
import dev.Quang.Ridely.service.JwtService;
import dev.Quang.Ridely.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class UserController {
    private final JwtService jwtService;
    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@RequestBody @Valid RegisterRequest registerRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(userService.register(registerRequest)));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<String>> login(@RequestBody @Valid LoginRequest loginRequest) {
        return ResponseEntity.ok(ApiResponse.success(jwtService.login(loginRequest)));
    }


}
