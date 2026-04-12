package com.ecommerce.ops.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.ops.common.Result;
import com.ecommerce.ops.config.JwtUtil;
import com.ecommerce.ops.entity.SysUser;
import com.ecommerce.ops.mapper.SysUserMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    public Result<?> login(@RequestBody LoginRequest req) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, req.getUsername()));
        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            return Result.fail(401, "用户名或密码错误");
        }
        if (user.getStatus() != 1) return Result.fail(403, "账号已被禁用");
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
        return Result.ok(Map.of(
            "token", token,
            "username", user.getUsername(),
            "nickname", user.getNickname(),
            "role", user.getRole()
        ));
    }

    @Data
    static class LoginRequest {
        private String username;
        private String password;
    }
}