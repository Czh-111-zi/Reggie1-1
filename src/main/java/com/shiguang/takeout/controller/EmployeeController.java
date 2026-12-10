package com.shiguang.takeout.controller;

import com.shiguang.takeout.common.Result;
import com.shiguang.takeout.dto.AdminLoginDTO;
import com.shiguang.takeout.entity.Employee;
import com.shiguang.takeout.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端账号创建与查询接口
 */
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    /**
     * 原版接口：新增员工账号
     */
    @PostMapping("/employee")
    public Result<Void> save(@RequestBody Employee employee) {
        employeeService.save(employee);
        return Result.success("账号创建成功", null);
    }

    /**
     * 新增接口：根据 ID 查员工（老师要求的四注解大满贯 + 真实查数据库）
     * 请求地址示例：POST /admin/employee/1?query=测试查询
     */
    @PostMapping("/employee/{id}")
    public Result<Employee> getEmployeeInfo(
            @PathVariable("id") Long id,                                   // 1. 路径变量（从 /1 拿）
            @RequestParam(value = "query", required = false) String query, // 2. 查询参数（从 ?query=xx 拿）
            @RequestHeader(value = "token", required = false) String token,// 3. 请求头（从 Header 拿 token）
            @RequestBody(required = false) AdminLoginDTO bodyData          // 4. 请求体（从 JSON 拿数据）
    ) {
        // 打印四个注解接收到的值，方便你在控制台截图
        System.out.println("========== 四注解接收测试 ==========");
        System.out.println("1. @PathVariable 路径变量 id: " + id);
        System.out.println("2. @RequestParam  查询参数 query: " + query);
        System.out.println("3. @RequestHeader 请求头 token: " + token);
        System.out.println("4. @RequestBody   请求体 数据: " + bodyData);
        System.out.println("===================================");

        // ★ 核心：根据路径传进来的 id，去数据库里真实查询
        Employee employee = employeeService.getById(id);

        // 如果数据库里没有这个 id
        if (employee == null) {
            return Result.error(404, "数据库中没有 id 为 " + id + " 的员工");
        }

        // 如果查到了，返回真实数据（Result 类会自动把密码抹除）
        return Result.success(employee);
    }
}