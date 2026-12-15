package com.shiguang.takeout.controller;

import com.shiguang.takeout.common.Result;
import com.shiguang.takeout.entity.Employee;
import com.shiguang.takeout.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    // 原有：新增账号
    @PostMapping("/employee")
    public Result<Void> save(@RequestBody Employee employee) {
        employeeService.save(employee);
        return Result.success("账号创建成功", null);
    }

    // 1. 按编号查账号：id 不存在时 data=null
    @GetMapping("/employee/{id}")
    public Result<Employee> getEmployeeInfo(@PathVariable("id") Long id) {
        Employee employee = employeeService.getById(id);
        return Result.success(employee); // employee 为 null 时，data 就是 null
    }

    // 2. 带可选条件的列表
    @GetMapping("/employees")
    public Result<List<Employee>> list(
            @RequestParam(value = "name", required = false, defaultValue = "") String name,
            @RequestParam(value = "status", required = false, defaultValue = "") String status
    ) {
        Integer statusValue = null;
        if (status != null && !status.trim().isEmpty()) {
            statusValue = Integer.valueOf(status.trim());
        }
        return Result.success(employeeService.list(name.trim(), statusValue));
    }

    // 3. 批量停用
    @PutMapping("/employees/disable")
    public Result<Void> disableBatch(@RequestBody List<Long> ids) {
        employeeService.disableBatch(ids);
        return Result.success("批量停用成功", null);
    }
}