package com.shiguang.waimai.mapper;

import com.shiguang.waimai.entity.Employee;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 员工账号数据访问
 *
 * MyBatis 的写法：接口只声明方法，SQL 写在 resources/mapper/EmployeeMapper.xml 里。
 * 两者的对应关系靠「namespace = 接口全限定名」+「id = 方法名」。
 */
public interface EmployeeMapper {

    /** 按登录账号查（登录的第一步） */
    Employee getByUsername(@Param("username") String username);

    /** 按 id 查（拿到令牌后查当前登录人信息） */
    Employee getById(@Param("id") Long id);

    /** 新增账号，注册时把 BCrypt 哈希写进去 */
    int insert(Employee employee);

    /** 动态更新，只更新传了值的字段（改密码时只传 id + password） */
    int update(Employee employee);

    /** 统计同名账号数量，用于注册时的账号查重 */
    int countByUsername(@Param("username") String username, @Param("excludeId") Long excludeId);

    /** 员工列表查询：name 模糊 + status 等值，两个条件均可选 */
    List<Employee> list(@Param("name") String name, @Param("status") Integer status);

    /** 批量更新账号状态：停用（status=0）/ 启用（status=1） */
    int updateStatusBatch(@Param("ids") List<Long> ids, @Param("status") Integer status);
}
