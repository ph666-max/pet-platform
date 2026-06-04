package com.pet.module.user.controller;
import com.pet.common.annotation.OperationLog;
import com.pet.common.annotation.RateLimit;
import com.pet.common.vo.Result;
import com.pet.module.user.dto.AuthDTO;
import com.pet.module.user.dto.RegisterDTO;
import com.pet.module.user.service.AuthService;
import com.pet.module.user.vo.AuthVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "认证接口")
@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "用户注册")
    @RateLimit(maxRequests = 10, timeWindowSeconds = 60, message = "注册过于频繁，请稍后再试")
    @OperationLog("用户注册")
    @PostMapping("/register")
    public Result<AuthVO> register(@Valid @RequestBody RegisterDTO dto) {
        return Result.ok(authService.register(dto));
    }

    @Operation(summary = "用户登录")
    @RateLimit(maxRequests = 10, timeWindowSeconds = 60, message = "登录过于频繁，请稍后再试")
    @OperationLog("用户登录")
    @PostMapping("/login")
    public Result<AuthVO> login(@Valid @RequestBody AuthDTO dto) {
        return Result.ok(authService.login(dto));
    }
}
