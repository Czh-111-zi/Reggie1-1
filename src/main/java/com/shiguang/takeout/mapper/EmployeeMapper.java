package com.shiguang.takeout.mapper;

import com.shiguang.takeout.entity.Employee;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface EmployeeMapper {

    Employee getByUsername(@Param("username") String username);

    Employee getById(@Param("id") Long id);

    int insert(Employee employee);

    int update(Employee employee);

    int countByUsername(@Param("username") String username, @Param("excludeId") Long excludeId);

    // 条件列表查询
    List<Employee> list(@Param("name") String name, @Param("status") Integer status);

    // 批量停用
    int disableBatch(@Param("ids") List<Long> ids);
}