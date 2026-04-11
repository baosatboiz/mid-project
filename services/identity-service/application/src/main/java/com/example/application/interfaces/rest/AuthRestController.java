package com.example.application.interfaces.rest;

import com.example.application.application.dto.ApiResponse;
import com.example.application.application.dto.AuthResult;
import com.example.application.application.dto.LoginRequest;
import com.example.application.application.dto.RegisterRequest;
import com.example.application.application.dto.UserResult;
import com.example.application.application.exception.AppException;
import com.example.application.application.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class AuthRestController {

    private final AuthService authService;

    public AuthRestController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Đăng ký người dùng mới (Trạng thái ACTIVE)")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Created (Code 1000)"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflict (Code 4001 - Trùng username/email)")
    })
    @PostMapping("/auth/register")
    public ResponseEntity<ApiResponse<UserResult>> register(@Valid @RequestBody RegisterRequest request) {
        UserResult result = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(
            ApiResponse.<UserResult>builder()
                .code(1000)
                .message("Operation successful")
                .result(result)
                .build()
        );
    }

    @Operation(summary = "Xác thực tài khoản và cấp Token")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Login success (Code 1000)"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized (Code 4002 - Sai pass/user)"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden (Code 4031 - Không đủ quyền truy cập)")
    })
    @PostMapping("/auth/login")
    public ResponseEntity<ApiResponse<AuthResult>> login(@Valid @RequestBody LoginRequest request) {
        AuthResult result = authService.login(request);
        return ResponseEntity.ok(
            ApiResponse.<AuthResult>builder()
                .code(1000)
                .message("Operation successful")
                .result(result)
                .build()
        );
    }

    @Operation(summary = "Vô hiệu hóa Token hiện tại (Blacklisting)")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Logout success (Code 1000)")
    })
    @PostMapping("/auth/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestHeader(value = "Authorization", required = true) String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new AppException(4004, "Token invalid or missing");
        }
        String token = authHeader.substring("Bearer ".length());
        authService.logout(token);
        return ResponseEntity.ok(
            ApiResponse.<Void>builder()
                .code(1000)
                .message("Operation successful")
                .result(null)
                .build()
        );
    }

    @Operation(summary = "Lấy thông tin user từ Token (Resource Server test)")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Success (Code 1000)"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized (Code 4004 - Token die)")
    })
    @GetMapping("/users/my-info")
    public ResponseEntity<ApiResponse<UserResult>> myInfo() {
        UserResult result = authService.myInfo();
        return ResponseEntity.ok(
            ApiResponse.<UserResult>builder()
                .code(1000)
                .message("Operation successful")
                .result(result)
                .build()
        );
    }
}
