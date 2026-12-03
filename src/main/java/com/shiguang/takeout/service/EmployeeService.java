package com.shiguang.takeout.service;

import com.shiguang.takeout.common.BusinessException;
import com.shiguang.takeout.common.JwtUtil;
import com.shiguang.takeout.dto.AdminLoginDTO;
import com.shiguang.takeout.dto.PasswordDTO;
import com.shiguang.takeout.entity.Employee;
import com.shiguang.takeout.mapper.EmployeeMapper;
import com.shiguang.takeout.vo.AdminLoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private static final String DEFAULT_PASSWORD = "123456";

    // 密码正则：至少8位，包含大小写字母、数字、特殊字符
    private static final String PASSWORD_REGEX = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,}$";

    private final EmployeeMapper employeeMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    // 失败次数记录缓存
    private static final Map<String, LoginAttempt> LOGIN_ATTEMPTS = new ConcurrentHashMap<>();
    // 最大失败次数与锁定时间（5分钟）
    private static final int MAX_FAIL_COUNT = 5;
    private static final long LOCK_TIME_MS = 5 * 60 * 1000;

    // 内部类：记录失败数据
    static class LoginAttempt {
        int count;
        long lastFailTime;
        LoginAttempt(int count, long lastFailTime) {
            this.count = count;
            this.lastFailTime = lastFailTime;
        }
    }

    public AdminLoginVO login(AdminLoginDTO dto) {
        String username = dto.getUsername().trim();

        // 1. 校验是否已被锁定
        LoginAttempt attempt = LOGIN_ATTEMPTS.get(username);
        if (attempt != null && attempt.count >= MAX_FAIL_COUNT) {
            long timePassed = System.currentTimeMillis() - attempt.lastFailTime;
            if (timePassed < LOCK_TIME_MS) {
                long remainSeconds = (LOCK_TIME_MS - timePassed) / 1000;
                throw new BusinessException("密码错误次数过多，账号已锁定，请 " + remainSeconds + " 秒后再试");
            } else {
                // 超过5分钟，自动解锁（清零）
                LOGIN_ATTEMPTS.remove(username);
            }
        }

        Employee employee = employeeMapper.getByUsername(username);
        if (employee == null) {
            recordFail(username);
            throw new BusinessException("账号或密码错误");
        }

        // 2. 校验密码
        if (!passwordEncoder.matches(dto.getPassword(), employee.getPassword())) {
            recordFail(username);
            throw new BusinessException("账号或密码错误");
        }

        // 3. 校验状态
        if (employee.getStatus() != null && employee.getStatus() == 0) {
            throw new BusinessException("该账号已被禁用，请联系管理员");
        }

        // 4. 登录成功，清除失败记录
        LOGIN_ATTEMPTS.remove(username);

        String token = jwtUtil.createAdminToken(employee.getId(), employee.getUsername(), employee.getName());
        return new AdminLoginVO(token, employee.getId(), employee.getUsername(), employee.getName(), employee.getRole());
    }

    /**
     * 记录一次失败
     */
    private void recordFail(String username) {
        LoginAttempt attempt = LOGIN_ATTEMPTS.getOrDefault(username, new LoginAttempt(0, 0));
        attempt.count++;
        attempt.lastFailTime = System.currentTimeMillis();
        LOGIN_ATTEMPTS.put(username, attempt);
    }

    public Employee getById(Long id) {
        Employee e = employeeMapper.getById(id);
        if (e != null) {
            e.setPassword(null);
        }
        return e;
    }

    /**
     * 新增账号
     */
    public void save(Employee employee) {
        if (!StringUtils.hasText(employee.getUsername())) {
            throw new BusinessException("请输入登录账号");
        }
        if (!StringUtils.hasText(employee.getName())) {
            throw new BusinessException("请输入姓名");
        }
        if (employeeMapper.countByUsername(employee.getUsername().trim(), null) > 0) {
            throw new BusinessException("账号已存在，请更换");
        }

        String raw = StringUtils.hasText(employee.getPassword()) ? employee.getPassword() : DEFAULT_PASSWORD;

        // 校验密码复杂度
        if (!raw.matches(PASSWORD_REGEX)) {
            throw new BusinessException("密码必须包含大小写字母、数字和特殊字符，且长度不小于 8 位");
        }

        employee.setUsername(employee.getUsername().trim());
        employee.setPassword(passwordEncoder.encode(raw));
        employee.setRole(StringUtils.hasText(employee.getRole()) ? employee.getRole() : "EMPLOYEE");
        employee.setStatus(employee.getStatus() == null ? 1 : employee.getStatus());

        employeeMapper.insert(employee);
    }

    /**
     * 修改密码
     */
    public void changePassword(Long id, PasswordDTO dto) {
        Employee employee = employeeMapper.getById(id);
        if (employee == null) {
            throw new BusinessException("账号不存在");
        }
        if (!passwordEncoder.matches(dto.getOldPassword(), employee.getPassword())) {
            throw new BusinessException("原密码不正确");
        }

        // 校验新密码复杂度
        if (!dto.getNewPassword().matches(PASSWORD_REGEX)) {
            throw new BusinessException("新密码必须包含大小写字母、数字和特殊字符，且长度不小于 8 位");
        }

        Employee update = new Employee();
        update.setId(id);
        update.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        employeeMapper.update(update);
    }
}