package com.shiguang.waimai;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 食光外卖 - 启动类
 *
 * @MapperScan 扫描 Mapper 接口所在包，使 MyBatis 为其生成代理对象
 */
@SpringBootApplication
@MapperScan("com.shiguang.waimai.mapper")
public class ShiguangWaimaiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShiguangWaimaiApplication.class, args);
        System.out.println("""

                ============================================================
                  食光外卖 - 注册登录模块 started successfully
                  Base URL : http://localhost:8080

                  管理端登录 : POST /admin/login
                              {"username":"admin","password":"123456"}
                  用户端登录 : POST /user/sendCode?phone=13800001111
                              （验证码打印在控制台）→ POST /user/login
                  前端页面   : http://localhost:8080/login.html
                ============================================================
                """);
    }
}
