package com.shiguang.takeout.controller;

import com.shiguang.takeout.common.BaseContext;
import com.shiguang.takeout.common.Result;
import com.shiguang.takeout.dto.UserLoginDTO;
import com.shiguang.takeout.entity.User;
import com.shiguang.takeout.service.UserAuthService;
import com.shiguang.takeout.vo.UserLoginVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserAuthController {

    private final UserAuthService userAuthService;

    /**
     * 发送验证码（不再返回验证码给前端，提示用户去控制台看）
     */
    @PostMapping("/sendCode")
    public Result<Void> sendCode(@RequestParam String phone) {
        userAuthService.sendCode(phone);
        return Result.success("验证码已发送，请查看后台控制台", null);
    }

    @PostMapping("/login")
    public Result<UserLoginVO> login(@RequestBody @Valid UserLoginDTO dto) {
        UserLoginVO vo = userAuthService.login(dto);
        return Result.success(vo.getIsNewUser() ? "欢迎新用户，已自动注册" : "登录成功", vo);
    }

    @GetMapping("/info")
    public Result<User> info() {
        return Result.success(userAuthService.getById(BaseContext.getCurrentId()));
    }
}