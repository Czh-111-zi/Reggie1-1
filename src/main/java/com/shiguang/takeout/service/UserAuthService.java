package com.shiguang.takeout.service;

import com.shiguang.takeout.common.BusinessException;
import com.shiguang.takeout.common.JwtUtil;
import com.shiguang.takeout.dto.UserLoginDTO;
import com.shiguang.takeout.entity.User;
import com.shiguang.takeout.mapper.UserMapper;
import com.shiguang.takeout.vo.UserLoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class UserAuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    // 模拟缓存：存储手机号对应的验证码（真实项目请替换为 Redis）
    private static final Map<String, String> CODE_CACHE = new ConcurrentHashMap<>();

    /**
     * 练习1：发送真随机验证码
     */
    public void sendCode(String phone) {
        if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) {
            throw new BusinessException("手机号格式不正确");
        }

        // 1. 生成 6 位随机验证码
        String randomCode = String.format("%06d", new Random().nextInt(1000000));

        // 2. 模拟发送短信，打印到控制台
        System.out.println("\n==========================================");
        System.out.println("【模拟短信】发送给 " + phone + " 的验证码是: " + randomCode);
        System.out.println("==========================================\n");

        // 3. 存入缓存（有效期在实际项目中应设为5分钟）
        CODE_CACHE.put(phone, randomCode);
    }

    /**
     * 登录 / 注册
     */
    public UserLoginVO login(UserLoginDTO dto) {
        // 1. 校验验证码
        String cachedCode = CODE_CACHE.get(dto.getPhone());
        if (cachedCode == null || !cachedCode.equals(dto.getCode())) {
            throw new BusinessException("验证码不正确或已过期");
        }

        // 验证成功后，立刻移除验证码防止重复使用
        CODE_CACHE.remove(dto.getPhone());

        // 2. 查用户
        User user = userMapper.getByPhone(dto.getPhone());
        boolean isNew = false;

        if (user == null) {
            user = new User();
            user.setPhone(dto.getPhone());
            user.setName("食光用户" + dto.getPhone().substring(7));
            userMapper.insert(user);
            isNew = true;
        }

        String token = jwtUtil.createUserToken(user.getId());
        return new UserLoginVO(token, user.getId(), user.getPhone(), user.getName(), isNew);
    }

    public User getById(Long id) {
        return userMapper.getById(id);
    }
}